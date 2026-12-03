package alsistemas.uaicortes.music

import alsistemas.uaicortes.BuildConfig

import android.content.Context
import android.os.SystemClock
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

class OnlineThrottle(message: String) : java.io.IOException(message)

/** Public search only. No audio, URI, user ID or credentials are uploaded. */
object OnlineMusic {
    private val USER_AGENT = "UaiCortes/${BuildConfig.VERSION_NAME} (https://github.com/drilemoz/UAI-Cortes)"
    private var lastRequest = 0L
    private var blockedUntil = 0L
    private val gate = Any()
    private fun cache(context: Context) = File(context.cacheDir, "musicbrainz").apply { mkdirs() }
    private fun hash(s: String) = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    private fun write(file: File, bytes: ByteArray) {
        val a = AtomicFile(file); val out = a.startWrite()
        try { out.write(bytes); a.finishWrite(out) } catch (e: Exception) { a.failWrite(out); throw e }
    }
    private fun fetch(address: String, limit: Int, image: Boolean = false, check: () -> Unit = {}): ByteArray? {
        var url = URL(address)
        repeat(5) {
            check()
            val host = url.host.lowercase(java.util.Locale.ROOT)
            require(url.protocol == "https" && url.userInfo == null && (if (image) host == "coverartarchive.org" || host == "archive.org" || host.endsWith(".archive.org") else host == "musicbrainz.org")) { "Redirecionamento não permitido" }
            val conn = url.openConnection() as HttpURLConnection
            try {
                conn.instanceFollowRedirects = false; conn.connectTimeout = 12000; conn.readTimeout = 15000
                conn.setRequestProperty("User-Agent", USER_AGENT)
                conn.setRequestProperty("Accept", if (image) "image/jpeg,image/png" else "application/json")
                when (val code = conn.responseCode) {
                    301,302,303,307,308 -> {
                        val next = URL(url, requireNotNull(conn.getHeaderField("Location")))
                        url = if (next.protocol == "http" && image) URL("https", next.host, next.file) else next
                    }
                    404 -> return null
                    429,503 -> {
                        if (!image) blockedUntil = SystemClock.elapsedRealtime() + (conn.getHeaderField("Retry-After")?.toLongOrNull()?.coerceIn(2,3600) ?: 60L) * 1000
                        throw OnlineThrottle("Serviço temporariamente limitado (HTTP $code). Retome mais tarde.")
                    }
                    200 -> {
                        require(conn.contentLengthLong <= limit) { "Resposta muito grande" }
                        return conn.inputStream.use { input ->
                            val out = ByteArrayOutputStream(); val buffer = ByteArray(16384)
                            while (true) { check(); val n = input.read(buffer); if (n < 0) break; require(out.size() + n <= limit) { "Resposta muito grande" }; out.write(buffer, 0, n) }
                            out.toByteArray()
                        }
                    }
                    else -> throw java.io.IOException("Serviço indisponível (HTTP $code)")
                }
            } finally { conn.disconnect() }
        }
        error("Muitos redirecionamentos")
    }
    fun search(context: Context, song: Song, check: () -> Unit): List<OnlineCandidate> {
        val query = OnlineRules.query(song.original, song.title, song.artist, song.titleMissing, song.artistMissing)
        return searchQuery(context,query,check,song.onlineTags(),song.duration)
    }
    fun searchRecording(context: Context, id: String, check: () -> Unit, song: Song): List<OnlineCandidate> {
        require(OnlineRules.validId(id))
        return searchQuery(context,"rid:$id",check,song.onlineTags(),song.duration).filter { it.recordingId.equals(id,ignoreCase=true) }
    }
    private fun searchQuery(context: Context, query: String, check: () -> Unit, old: TagPatch, duration: Long): List<OnlineCandidate> {
        val file = File(cache(context), "${hash(query)}.json")
        val bytes = synchronized(gate) {
            check()
            val cached = if (file.length() in 1..(2L*1024*1024)) runCatching {
                val data = AtomicFile(file).readFully()
                val records = JSONObject(String(data, Charsets.UTF_8)).getJSONArray("recordings")
                val ttl = if(records.length()==0) 3600000L else 604800000L
                data.takeIf { System.currentTimeMillis()-file.lastModified() in 0..ttl }
            }.getOrNull() else null
            if (cached != null) cached else {
                if (SystemClock.elapsedRealtime() < blockedUntil) throw OnlineThrottle("Aguarde o limite do MusicBrainz antes de retomar.")
                val wait = 1100 - (SystemClock.elapsedRealtime() - lastRequest)
                if (wait > 0) Thread.sleep(wait)
                check()
                lastRequest = SystemClock.elapsedRealtime()
                val data = requireNotNull(fetch("https://musicbrainz.org/ws/2/recording/?fmt=json&limit=8&query=${URLEncoder.encode(query,"UTF-8")}", 2*1024*1024, check = check)) { "Consulta indisponível" }
                // Cache only valid JSON responses.
                try { JSONObject(String(data, Charsets.UTF_8)).getJSONArray("recordings") } catch (e: org.json.JSONException) { throw java.io.IOException("Resposta inválida do MusicBrainz", e) }
                runCatching { write(file, data); trimCache(cache(context), 1200, 48L*1024*1024) }
                data
            }
        }
        return parse(JSONObject(String(bytes, Charsets.UTF_8)),old,duration)
    }
    private fun trimCache(folder: File, count: Int, maxBytes: Long) {
        val files = folder.listFiles()?.filter { it.isFile && (it.extension == "json" || it.extension == "img") }?.sortedByDescending { it.lastModified() }.orEmpty()
        var bytes = 0L
        files.forEachIndexed { i, f -> bytes += f.length(); if (i >= count || bytes > maxBytes) f.delete() }
    }
    private fun text(j: JSONObject, key: String) = j.optString(key).takeUnless { j.isNull(key) }.orEmpty().trim().take(1000)
    private fun artists(j: JSONObject): String {
        val a = j.optJSONArray("artist-credit") ?: return ""
        return (0 until a.length()).joinToString("") { i -> a.optJSONObject(i)?.let { c -> text(c,"name").ifBlank { c.optJSONObject("artist")?.let { text(it,"name") }.orEmpty() } + textJoin(c) }.orEmpty() }.trim().take(1000)
    }
    private fun textJoin(j: JSONObject) = if (j.isNull("joinphrase")) "" else j.optString("joinphrase").take(100)
    fun parse(root: JSONObject, old: TagPatch = TagPatch(), localDuration: Long = 0): List<OnlineCandidate> {
        val records = root.optJSONArray("recordings") ?: return emptyList()
        val result = mutableListOf<OnlineCandidate>()
        for (i in 0 until records.length()) {
            val r = records.optJSONObject(i) ?: continue
            val id = text(r,"id"); val title = text(r,"title"); if (!OnlineRules.validId(id) || title.isBlank()) continue
            val artist = artists(r); val score = r.optInt("score",0).coerceIn(0,100); val duration = r.optLong("length",0L).coerceAtLeast(0)
            val releases = r.optJSONArray("releases") ?: JSONArray()
            val candidates = mutableListOf<OnlineCandidate>()
            for (k in 0 until releases.length()) {
                val release = releases.optJSONObject(k) ?: continue
                val rid = text(release,"id"); if (!OnlineRules.validId(rid)) continue
                val media = release.optJSONArray("media") ?: JSONArray(); val linkedTracks = mutableSetOf<String>()
                // Only trust a track explicitly linked to this recording (or the search response's matching-track list).
                for (m in 0 until media.length()) {
                    val tracks = media.optJSONObject(m)?.optJSONArray("track") ?: media.optJSONObject(m)?.optJSONArray("tracks") ?: continue
                    for (t in 0 until tracks.length()) {
                        val item = tracks.optJSONObject(t) ?: continue
                        if (item.optJSONObject("recording")?.optString("id") == id || (media.optJSONObject(m)?.optJSONArray("track") != null && OnlineRules.normalize(text(item,"title")) == OnlineRules.normalize(title))) {
                            OnlineRules.track(text(item,"number")).takeIf { it.isNotBlank() }?.let { linkedTracks.add(it) }
                        }
                    }
                }
                val group = release.optJSONObject("release-group")
                val secondary = group?.optJSONArray("secondary-types")
                val types = if (secondary == null) emptyList() else List(secondary.length()) { secondary.optString(it) }
                val type = listOf("Live", "Compilation", "Remix").firstOrNull { it in types }
                    ?: group?.optString("primary-type").orEmpty().takeIf { it in listOf("Album", "Single", "EP") }.orEmpty()
                candidates += OnlineCandidate(id,rid,title,artist,text(release,"title"),OnlineRules.year(text(release,"date")),linkedTracks.singleOrNull().orEmpty(),score,duration,releaseType=type)
            }
            if (candidates.isEmpty()) result += OnlineCandidate(id,"",title,artist,"","","",score,duration)
            else result += OnlineReviewRules.ranked(candidates,old,localDuration).take(6)
        }
        return OnlineReviewRules.ranked(result,old,localDuration).take(24)
    }
    fun cover(context: Context, release: String, check: () -> Unit = {}): ByteArray? {
        require(OnlineRules.validId(release)) { "Edição sem identificador de capa" }
        val folder = File(context.cacheDir,"online-covers").apply { mkdirs() }
        val f = File(folder,"${release.lowercase(java.util.Locale.ROOT)}.img")
        if (f.length() in 12L..CoverFormat.MAX_BYTES.toLong()) {
            runCatching { f.readBytes().also { CoverFormat.mime(it) } }.getOrNull()?.let { return it }; f.delete()
        }
        val bytes = fetch("https://coverartarchive.org/release/$release/front-500",CoverFormat.MAX_BYTES,true,check) ?: return null
        CoverFormat.mime(bytes)
        runCatching { write(f,bytes); trimCache(folder,100,32L*1024*1024) }
        return bytes
    }
    private fun results(context: Context, batch: String): File {
        require(OnlineRules.validId(batch)); return File(context.filesDir,"online-results/$batch").apply { mkdirs() }
    }
    fun save(context: Context, batch: String, index: Int, candidates: List<OnlineCandidate>) {
        val a = JSONArray(); candidates.forEach { c -> a.put(JSONObject().put("id",c.recordingId).put("release",c.releaseId).put("title",c.title).put("artist",c.artist).put("album",c.album).put("year",c.year).put("track",c.track).put("score",c.score).put("duration",c.duration).put("source",c.source).put("releaseType",c.releaseType)) }
        write(File(results(context,batch),"$index.json"),a.toString().toByteArray(Charsets.UTF_8))
    }
    fun read(context: Context, batch: String, index: Int): List<OnlineCandidate> {
        val f = File(results(context,batch),"$index.json"); if (!f.exists()) return emptyList()
        val a = JSONArray(String(AtomicFile(f).readFully(),Charsets.UTF_8))
        return List(a.length()) { i -> val j = a.getJSONObject(i); OnlineCandidate(j.getString("id"),j.getString("release"),j.getString("title"),j.getString("artist"),j.getString("album"),j.getString("year"),j.getString("track"),j.getInt("score"),j.getLong("duration"),AcousticRules.mode(j.optString("source")),j.optString("releaseType")) }
    }
    fun prune(context: Context, keep: String) {
        File(context.filesDir,"online-results").listFiles()?.filter { it.name != keep && OnlineRules.validId(it.name) }?.forEach { it.deleteRecursively() }
    }
}

internal fun Song.onlineTags() = TagPatch(if(titleMissing) "" else title, if(artistMissing) "" else artist, album, year, genre, track)
