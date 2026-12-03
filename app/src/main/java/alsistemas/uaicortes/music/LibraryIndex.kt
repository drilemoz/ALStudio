package alsistemas.uaicortes.music

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.time.LocalDate

/** Persistent per-root library snapshots. A dirty marker survives interrupted file writes. */
internal class LibraryIndex(private val context: Context) {
    private val folder = File(context.filesDir, "library-index-v2").apply { mkdirs() }
    companion object {
        private val lock = Any()
        private var generation = 0L
        private const val LIMIT = 16 * 1024 * 1024
        private const val MAX_ROWS = 20000
    }
    data class Snapshot(val generation: Long, val songs: Map<String, Song>, val known: Map<String, Long>, val hasBaseline: Boolean)
    data class Saved(val root: Uri, val songs: List<Song>, val reusable: Set<String>, val day: String, val dirty: Boolean)
    private fun key(root: Uri) = MessageDigest.getInstance("SHA-256").digest(root.toString().toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    private fun file(root: Uri) = AtomicFile(File(folder, "${key(root)}.json"))
    private fun dirtyFile(root: Uri) = AtomicFile(File(folder, "${key(root)}.dirty"))
    private fun dirty(root: Uri) = dirtyFile(root).baseFile.exists() || File(folder, "${key(root)}.dirty.bak").exists()
    private fun permitted(root: Uri) = context.contentResolver.persistedUriPermissions.any { it.uri == root && it.isReadPermission }
    private fun read(f: AtomicFile): JSONObject = f.openRead().use { input ->
        require(f.baseFile.length() <= LIMIT)
        val bytes = input.readBytes(); require(bytes.size <= LIMIT)
        JSONObject(String(bytes, Charsets.UTF_8))
    }
    private fun decodeSaved(f: AtomicFile): Saved {
        val j = read(f); require(j.getInt("schema") == 2)
        val root = Uri.parse(j.getString("root")); require(f.baseFile.name == file(root).baseFile.name)
        val rows = j.getJSONArray("songs"); require(rows.length() <= MAX_ROWS)
        val songs = (0 until rows.length()).map { decode(rows.getJSONObject(it)) }
        val reusable = (0 until rows.length()).filter { rows.getJSONObject(it).optBoolean("reusable") }.map { songs[it].uri.toString() }.toSet()
        return Saved(root, songs, reusable, j.getString("day"), dirty(root))
    }
    fun saved(root: Uri): Saved? = synchronized(lock) {
        require(permitted(root)) { "Permissão da biblioteca perdida. Selecione a pasta novamente." }
        runCatching { decodeSaved(file(root)) }.getOrNull()
    }
    fun load(root: Uri, force: Boolean): Snapshot = synchronized(lock) {
        val saved = saved(root)
        val entries = if (force) emptyMap() else if (saved != null) {
            if (saved.dirty) emptyMap() else saved.songs.filter { it.uri.toString() in saved.reusable }.associateBy { it.uri.toString() }
        } else runCatching {
            // v1 contained only cacheable rows: never present it as a complete library.
            val j = read(AtomicFile(File(context.cacheDir, "library-index-v1.json")))
            require(j.getInt("schema") == 1 && j.getString("root") == root.toString())
            val rows = j.getJSONArray("songs"); require(rows.length() <= MAX_ROWS)
            (0 until rows.length()).map { decode(rows.getJSONObject(it)) }.associateBy { it.uri.toString() }
        }.getOrDefault(emptyMap())
        Snapshot(generation, entries, saved?.songs.orEmpty().associate { it.uri.toString() to it.firstSeen }, saved != null)
    }
    private fun write(saved: Saved): Boolean {
        if (saved.songs.size > MAX_ROWS) return false
        val rows = JSONArray(); saved.songs.forEach { rows.put(encode(it).put("reusable", it.uri.toString() in saved.reusable)) }
        val bytes = JSONObject().put("schema",2).put("root",saved.root.toString()).put("day",saved.day).put("songs",rows).toString().toByteArray(Charsets.UTF_8)
        if (bytes.size > LIMIT) return false
        val f = file(saved.root); var out: java.io.FileOutputStream? = null
        return try { out=f.startWrite(); out.write(bytes); f.finishWrite(out); if (!saved.dirty) dirtyFile(saved.root).delete(); true }
        catch(e: Exception) { out?.let { f.failWrite(it) }; false }
    }
    fun save(root: Uri, snapshot: Snapshot, songs: List<Song>, cacheable: List<Song>): Boolean = synchronized(lock) {
        if (snapshot.generation != generation) return@synchronized false
        val ok = write(Saved(root,songs,cacheable.map { it.uri.toString() }.toSet(),LocalDate.now().toString(),false))
        if (!ok) markDirty(root)
        ok
    }
    private fun all() = folder.listFiles().orEmpty().map { it.name.removeSuffix(".bak").removeSuffix(".new") }.filter { it.endsWith(".json") }.distinct().mapNotNull { name -> runCatching { decodeSaved(AtomicFile(File(folder,name))) }.getOrNull() }
    private fun markDirty(root: Uri) {
        val f=dirtyFile(root); val out=f.startWrite()
        try { out.write(1); f.finishWrite(out) } catch(e:Exception) { f.failWrite(out); throw e }
    }
    // Mark before mutations; an abrupt termination leaves the old list available, explicitly stale.
    fun beginChanges(): List<Saved> = synchronized(lock) {
        generation++
        AtomicFile(File(context.cacheDir,"library-index-v1.json")).delete()
        all().also { indexes -> indexes.forEach { markDirty(it.root) } }.filterNot { it.dirty }
    }
    /** Only known successful local changes are reconciled; uncertain batches stay marked for manual refresh. */
    fun reconcile(indexes: List<Saved>, documents: Map<Uri, Boolean>, library: Library) = synchronized(lock) {
        for (saved in indexes) {
            if (!permitted(saved.root) || saved.root.authority != UndoRules.LOCAL || documents.keys.any { it.authority != UndoRules.LOCAL }) continue
            runCatching {
                val rootId=DocumentsContract.getTreeDocumentId(saved.root)
                val rows=saved.songs.associateBy { it.uri.toString() }.toMutableMap()
                val reusable=saved.reusable.toMutableSet()
                for ((doc, exists) in documents) {
                    val id=DocumentsContract.getDocumentId(doc)
                    if (!documentWithinRoot(rootId,id)) continue
                    val uri=DocumentsContract.buildDocumentUriUsingTree(saved.root,id)
                    val previous = rows.remove(uri.toString()); reusable.remove(uri.toString())
                    if (exists) {
                        val (rawSong, complete)=library.readIndexedDocument(uri)
                        val song=rawSong.copy(firstSeen=SmartPlaylistRules.firstSeen(previous?.firstSeen,true,System.currentTimeMillis()))
                        rows[uri.toString()]=song; if(complete && song.hasCover!=null && song.stamp().reusable(true)) reusable.add(uri.toString())
                    }
                }
                check(write(saved.copy(songs=rows.values.toList(),reusable=reusable,dirty=false)))
            }.onFailure { library.log("Índice precisa de atualização manual: ${it.message}") }
        }
    }
    private fun encode(s: Song) = JSONObject().put("uri", s.uri.toString()).put("name", s.original)
        .put("title", s.title).put("artist", s.artist).put("album", s.album).put("year", s.year)
        .put("track", s.track).put("duration", s.duration).put("size", s.size).put("mime", s.mime)
        .put("modified", s.modified).put("genre", s.genre).put("titleMissing", s.titleMissing)
        .put("artistMissing", s.artistMissing).put("hasCover", s.hasCover ?: JSONObject.NULL).put("firstSeen", s.firstSeen)
    private fun decode(j: JSONObject) = Song(Uri.parse(j.getString("uri")), j.getString("name"), j.getString("title"),
        j.getString("artist"), j.getString("album"), j.getString("year"), j.getString("track"),
        j.getLong("duration"), j.getLong("size"), j.getString("mime"), j.getLong("modified"),
        j.getString("genre"), j.getBoolean("titleMissing"), j.getBoolean("artistMissing"),
        if (j.isNull("hasCover")) null else j.getBoolean("hasCover"), j.optLong("firstSeen",0L))
}
internal fun Song.stamp() = LibraryStamp(uri.toString(), original, mime, size, modified)
