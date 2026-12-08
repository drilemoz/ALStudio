package alsistemas.alstudio

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Local-only cache. No image bytes or credentials stored here. */
internal class YouTubeVideosStore(context: Context) {
    private val dir = File(context.applicationContext.noBackupFilesDir, "youtube_video_rounds_v1")
    companion object { private val lock = Any() }
    private fun file(brand: String): File {
        require(brand.matches(Regex("[A-Za-z0-9_-]{1,80}")))
        return File(dir, "$brand.json")
    }
    private fun write(file: File, rows: List<YouTubeVideoRound>) {
        if (rows.isEmpty()) { AtomicFile(file).delete(); return }
        check(dir.isDirectory || dir.mkdirs()) { "Não foi possível criar cache de vídeos." }
        val array = JSONArray()
        rows.forEach { r ->
            val items = JSONArray()
            r.videos.forEach { v -> items.put(JSONObject().put("id", v.id).put("title", v.title).put("publishedAt", v.publishedAt)
                .put("thumbnail", v.thumbnail ?: JSONObject.NULL).put("thumbnailFallback", v.thumbnailFallback ?: JSONObject.NULL).put("views", v.views ?: JSONObject.NULL)
                .put("likes", v.likes ?: JSONObject.NULL).put("comments", v.comments ?: JSONObject.NULL)
                .put("description", v.description).put("durationSeconds", v.durationSeconds ?: JSONObject.NULL)) }
            array.put(JSONObject().put("channelId", r.channelId).put("time", r.time).put("scanned", r.scanned).put("hasMore", r.hasMore).put("videos", items))
        }
        val atomic = AtomicFile(file)
        val stream = atomic.startWrite()
        try { stream.write(array.toString().toByteArray(Charsets.UTF_8)); atomic.finishWrite(stream) }
        catch (e: Exception) { atomic.failWrite(stream); throw e }
    }
    private fun read(file: File, now: Long): List<YouTubeVideoRound> {
        val atomic = AtomicFile(file)
        if (!file.exists() && !File(file.path + ".bak").exists()) return emptyList()
        val array = JSONArray(String(atomic.readFully(), Charsets.UTF_8))
        val fresh = (0 until array.length()).mapNotNull { i ->
            val r = array.getJSONObject(i); val time = r.getLong("time")
            if (!YouTubeHistoryRules.fresh(time, now)) null else {
                val list = r.getJSONArray("videos")
                YouTubeVideoRound(r.getString("channelId"), time, List(list.length()) { j ->
                    val v = list.getJSONObject(j)
                    fun number(name: String) = YouTubeHistoryRules.count(v.optString(name, ""))
                    YouTubeVideo(v.getString("id"), v.getString("title"), v.getString("publishedAt"),
                        YouTubeVideoRules.thumbnail(v.optString("thumbnail", "")), number("views"), number("likes"), number("comments"),
                        v.optString("description", "").take(YouTubeVideoRules.MAX_DESCRIPTION_CHARS), number("durationSeconds"),
                        YouTubeVideoRules.thumbnail(v.optString("thumbnailFallback", "")))
                }, r.getInt("scanned"), r.getBoolean("hasMore"))
            }
        }
        if (fresh.size != array.length()) write(file, fresh)
        return fresh
    }
    fun load(brand: String, channel: String): List<YouTubeVideoRound> = synchronized(lock) {
        read(file(brand), System.currentTimeMillis()).filter { it.channelId == channel }.sortedBy { it.time }
    }
    fun append(brand: String, channel: String, round: YouTubeVideoRound): List<YouTubeVideoRound> = synchronized(lock) {
        require(round.channelId == channel && YouTubeVideoRules.validChannel(channel) &&
            round.videos.size <= YouTubeVideoRules.MAX_VIDEOS && YouTubeHistoryRules.fresh(round.time, System.currentTimeMillis()))
        val f = file(brand)
        val rows = (read(f, System.currentTimeMillis()).filter { it.channelId == channel } + round)
            .distinctBy { it.time }.sortedBy { it.time }.takeLast(YouTubeVideoRules.MAX_ROUNDS)
        write(f, rows); rows
    }
    fun clear(brand: String) = synchronized(lock) { AtomicFile(file(brand)).delete() }
    fun pruneExpired() = synchronized(lock) {
        dir.listFiles()?.filter { it.name.endsWith(".json") || it.name.endsWith(".json.bak") }?.map { File(dir, it.name.removeSuffix(".bak")) }
            ?.distinct()?.forEach { f -> runCatching { read(f, System.currentTimeMillis()) } }
        Unit
    }
}
