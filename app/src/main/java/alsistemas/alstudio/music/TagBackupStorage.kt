package alsistemas.alstudio.music

import android.content.Context
import android.provider.DocumentsContract
import android.util.AtomicFile
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.security.DigestInputStream
import java.security.MessageDigest

/** First verified snapshot per document path and unchanged post-ID3 stream. Never overwritten. */
internal class TagBackupStorage(private val context: Context) {
    private val folder = File(context.filesDir, "tag_backups").apply { mkdirs() }
    private val resolver = context.contentResolver
    data class Capture(val snapshot: TagBackup.Snapshot, val originalHash: String, val created: Boolean)
    private fun file(song: Song, s: TagBackup.Snapshot): AtomicFile = AtomicFile(File(folder, TagBackup.key((if (song.isFlac()) "flac:" else if (song.isM4a()) "m4a:" else "") + DocumentsContract.getDocumentId(song.uri), s.bodyHash) + ".alstudio"))
    private fun scan(song: Song, check: () -> Unit, progress: (String, Long) -> Unit): Capture {
        require(song.supportsTagEditing()) { "Backup disponível para MP3, M4A ou FLAC local compatível" }
        val doc = requireNotNull(DocumentFile.fromSingleUri(context, song.uri))
        val size = doc.length(); val modified = doc.lastModified()
        require(doc.isFile && doc.name == song.original && (song.size <= 0 || song.size == size) && (song.modified <= 0 || song.modified == modified)) { "Origem alterada; analise novamente" }
        val digest = MessageDigest.getInstance("SHA-256")
        val snapshot = DigestInputStream(requireNotNull(resolver.openInputStream(song.uri)), digest).use { input -> if (song.isFlac()) FlacTags.capture(input, check) { progress("Verificando música para backup", it) } else if (song.isM4a()) M4aTags.capture(input, check) { progress("Verificando música para backup", it) } else TagBackup.capture(input, check) { progress("Verificando música para backup", it) } }
        require(doc.isFile && doc.name == song.original && doc.length() == size && doc.lastModified() == modified) { "Origem modificada durante leitura" }
        return Capture(snapshot, TagBackup.hex(digest.digest()), false)
    }
    fun capture(song: Song, check: () -> Unit, progress: (String, Long) -> Unit): Capture = synchronized(BackupArchive.lock) {
        val current = scan(song, check, progress)
        val file = file(song, current.snapshot)
        if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) {
            val old = file.openRead().use { TagBackup.read(it, song.isM4a(), song.isFlac()) }
            require(MessageDigest.isEqual(old.bodyHash, current.snapshot.bodyHash)) { "Backup não corresponde ao áudio" }
            return@synchronized current.copy(snapshot = old)
        }
        require(folder.usableSpace >= current.snapshot.header.size.toLong() + 1024 * 1024) { "Espaço insuficiente para backup; original preservado" }
        check()
        val output = file.startWrite()
        try { TagBackup.write(output, current.snapshot, song.isM4a(), song.isFlac()); file.finishWrite(output) }
        catch (e: Exception) { file.failWrite(output); throw e }
        val verified = file.openRead().use { TagBackup.read(it, song.isM4a(), song.isFlac()) }
        require(verified.header.contentEquals(current.snapshot.header) && verified.bodyHash.contentEquals(current.snapshot.bodyHash)) { "Backup divergente" }
        current.copy(created = true)
    }
    fun find(song: Song, check: () -> Unit, progress: (String, Long) -> Unit): Capture = synchronized(BackupArchive.lock) {
        val current = scan(song, check, progress)
        val file = file(song, current.snapshot)
        require(file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) { "Sem backup para este caminho e conteúdo" }
        val snapshot = file.openRead().use { TagBackup.read(it, song.isM4a(), song.isFlac()) }
        require(snapshot.bodyHash.contentEquals(current.snapshot.bodyHash)) { "Backup não corresponde ao áudio" }
        current.copy(snapshot = snapshot)
    }
    /** Copy only the backup matching the verified relocated audio; retain the old snapshot. */
    fun relocate(receipt: FileReceipt, check: () -> Unit) = synchronized(BackupArchive.lock) {
        val old = android.net.Uri.parse(receipt.source)
        val target = android.net.Uri.parse(receipt.target)
        if (old.authority != UndoRules.LOCAL || target.authority != UndoRules.LOCAL || sameLocalDocument(old, target)) return@synchronized
        val song = Song(target, receipt.targetName, receipt.targetName, "", "", "", "", 0L, receipt.size, receipt.mime, receipt.targetModified)
        if (!song.supportsTagEditing() || receipt.originalName.substringAfterLast('.').lowercase() != receipt.targetName.substringAfterLast('.').lowercase()) return@synchronized
        val oldPath = (if (song.isFlac()) "flac:" else if (song.isM4a()) "m4a:" else "") + DocumentsContract.getDocumentId(old)
        val prefix = TagBackup.key(oldPath, ByteArray(32)).substringBefore('-') + "-"
        if (folder.listFiles().orEmpty().none { it.name.startsWith(prefix) && (it.name.endsWith(".alstudio") || it.name.endsWith(".alstudio.bak")) }) return@synchronized
        val current = scan(song, check) { _, _ -> }
        require(current.originalHash == receipt.hash) { "Destino alterado após a movimentação" }
        val previous = AtomicFile(File(folder, TagBackup.key(oldPath, current.snapshot.bodyHash) + ".alstudio"))
        if (!previous.baseFile.exists() && !File(previous.baseFile.path + ".bak").exists()) return@synchronized
        val snapshot = previous.openRead().use { TagBackup.read(it, song.isM4a(), song.isFlac()) }
        require(snapshot.bodyHash.contentEquals(current.snapshot.bodyHash)) { "Backup divergente do áudio" }
        val next = file(song, snapshot)
        if (next.baseFile.exists() || File(next.baseFile.path + ".bak").exists()) {
            val existing = next.openRead().use { TagBackup.read(it, song.isM4a(), song.isFlac()) }
            require(existing.bodyHash.contentEquals(snapshot.bodyHash) && existing.header.contentEquals(snapshot.header)) { "Outro backup já existe no destino; ambos preservados" }
            return@synchronized
        }
        check()
        val out = next.startWrite()
        try { TagBackup.write(out, snapshot, song.isM4a(), song.isFlac()); next.finishWrite(out) }
        catch (e: Exception) { next.failWrite(out); throw e }
        val verified = next.openRead().use { TagBackup.read(it, song.isM4a(), song.isFlac()) }
        require(verified.header.contentEquals(snapshot.header) && verified.bodyHash.contentEquals(snapshot.bodyHash)) { "Backup no destino divergente" }
    }
    fun exportArchive(output: java.io.OutputStream, check: () -> Unit, progress: (Int) -> Unit) = BackupArchive.export(folder, output, check, progress)
    fun importArchive(input: java.io.InputStream, check: () -> Unit, progress: (Int) -> Unit) = BackupArchive.importArchive(folder, input, check, progress)
    fun summary(): Pair<Int, Long> {
        val files = folder.listFiles().orEmpty().filter { it.isFile && it.name.endsWith(".alstudio") }
        return files.size to files.sumOf { it.length() }
    }
}
