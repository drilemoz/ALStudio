package alsistemas.alstudio.music

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import java.security.DigestInputStream
import java.security.DigestOutputStream
import java.security.MessageDigest
import java.util.UUID
import java.io.InputStream
import java.io.OutputStream

/** Transaction-like replacement using SAF. No original is truncated in place. */
class MetadataStorage(private val context: Context, private val library: Library) {
    private val resolver = context.contentResolver
    private fun hash() = MessageDigest.getInstance("SHA-256")
    private fun hex(d: MessageDigest) = d.digest().joinToString("") { "%02x".format(it) }
    private fun doc(uri: Uri) = requireNotNull(DocumentFile.fromSingleUri(context, uri))
    fun save(song: Song, patch: TagPatch, check: () -> Unit, progress: (String, Long) -> Unit): String {
        val cover = if (patch.coverAction == CoverAction.REPLACE) CoverAssets.read(context, patch.coverAsset) else null
        patch.validate()
        val backup = TagBackupStorage(context).capture(song, check, progress)
        return replace(song, backup.originalHash, backup.snapshot.bodyHash, check, progress, if (patch.coverAction == CoverAction.KEEP) "Metadados salvos" else "Capa atualizada") { input, output ->
            if (song.isFlac()) FlacTags.rewrite(input, output, patch, check, cover) { progress("Gravando metadados", it) } else if (song.isM4a()) M4aTags.rewrite(input, output, patch, check, cover) { progress("Gravando metadados", it) } else Mp3Tags.rewrite(input, output, patch, check, cover) { progress("Gravando metadados", it) }
        }
    }
    fun restore(song: Song, check: () -> Unit, progress: (String, Long) -> Unit): String {
        val backup = TagBackupStorage(context).find(song, check, progress)
        return replace(song, backup.originalHash, backup.snapshot.bodyHash, check, progress, "Metadados restaurados") { input, output ->
            if (song.isFlac()) FlacTags.restore(input, output, backup.snapshot, check) { progress("Restaurando metadados", it) } else if (song.isM4a()) M4aTags.restore(input, output, backup.snapshot, check) { progress("Restaurando metadados", it) } else TagBackup.restore(input, output, backup.snapshot, check) { progress("Restaurando metadados", it) }
        }
    }
    private fun replace(song: Song, expectedHash: String, expectedBodyHash: ByteArray, check: () -> Unit, progress: (String, Long) -> Unit, message: String, rewrite: (InputStream, OutputStream) -> Unit): String {
        require(song.supportsTagEditing()) { "Edição disponível para MP3, M4A e FLAC no armazenamento interno ou cartão SD" }
        val src = doc(song.uri)
        require(src.isFile && src.name == song.original && (song.size <= 0 || src.length() == song.size) && (song.modified <= 0 || src.lastModified() == song.modified)) { "Origem alterada; analise novamente" }
        val originalSize = src.length(); val originalModified = src.lastModified()
        val id = DocumentsContract.getDocumentId(song.uri)
        val parentId = id.substringBeforeLast('/', "").ifEmpty { id.substringBefore(':') + ":" }
        val parent = DocumentsContract.buildDocumentUriUsingTree(song.uri, parentId)
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(song.uri, parentId)
        fun free(name: String): Boolean = requireNotNull(resolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)) { "Não foi possível verificar conflitos" }.use { c ->
            var available = true; while (c.moveToNext()) if (c.getString(0).equals(name, true)) available = false; available
        }
        val token = UUID.randomUUID().toString()
        val temporary = ".alstudio-tags-$token.${if (song.isFlac()) "flac" else if (song.isM4a()) "m4a" else "mp3"}"; val backupName = ".alstudio-tags-$token.bak"
        require(free(temporary) && free(backupName)) { "Conflito com temporário" }
        library.log("Editar tags: ${song.uri} | temporário $temporary | original de segurança $backupName")
        check()
        val temp = requireNotNull(DocumentsContract.createDocument(resolver, parent, if (song.isFlac()) "audio/flac" else if (song.isM4a()) "audio/mp4" else "audio/mpeg", temporary)) { "Não foi possível criar arquivo temporário" }
        var swapping = false
        try {
            require(temp != song.uri && doc(temp).name == temporary) { "Temporário não exclusivo" }
            val originalDigest = hash(); val editedDigest = hash()
            progress("Gravando metadados", 0)
            DigestInputStream(requireNotNull(resolver.openInputStream(song.uri)), originalDigest).use { input ->
                DigestOutputStream(requireNotNull(resolver.openOutputStream(temp, "w")), editedDigest).use { output ->
                    rewrite(input, output)
                }
            }
            val oldHash = hex(originalDigest); val newHash = hex(editedDigest)
            require(oldHash == expectedHash) { "Origem modificada após a verificação do backup" }
            progress("Verificando integridade", originalSize)
            require(library.sha(temp, check) == newHash) { "Temporário divergente" }
            if (song.isFlac()) {
                val verified = requireNotNull(resolver.openInputStream(temp)).use { FlacTags.capture(it, check) }
                require(MessageDigest.isEqual(verified.bodyHash, expectedBodyHash)) { "Áudio ou estrutura FLAC divergentes; original preservado" }
            } else if (song.isM4a()) {
                val verified = requireNotNull(resolver.openInputStream(temp)).use { M4aTags.capture(it, check) }
                require(MessageDigest.isEqual(verified.bodyHash, expectedBodyHash)) { "Áudio ou estrutura M4A divergentes; original preservado" }
            }
            require(src.length() == originalSize && src.lastModified() == originalModified && library.sha(song.uri, check) == oldHash) { "Origem modificada durante a edição" }
            require(free(backupName)) { "Conflito com arquivo de segurança" }
            check()
            // From here, failures preserve all surviving files for review; never replay automatically.
            swapping = true
            val backup = requireNotNull(DocumentsContract.renameDocument(resolver, song.uri, backupName)) { "Não foi possível proteger o original" }
            require(doc(backup).name == backupName && backup != temp && library.sha(backup, check) == oldHash) { "Original de segurança divergente" }
            require(free(song.original)) { "Nome original ocupado" }
            val final = requireNotNull(DocumentsContract.renameDocument(resolver, temp, song.original)) { "Não foi possível publicar a edição" }
            require(final != backup && doc(final).name == song.original && library.sha(final, check) == newHash) { "Arquivo final divergente" }
            require(library.sha(backup, check) == oldHash) { "Original de segurança modificado; preservado" }
            check()
            library.log("Tags verificadas: ${song.original} | $final | segurança: $backup")
            require(DocumentsContract.deleteDocument(resolver, backup)) { "Tags gravadas; original de segurança preservado" }
            return "$message: ${song.original}"
        } catch (e: Exception) {
            if (swapping) throw OperationReviewException("Confira ${song.original}, $temporary e $backupName: ${e.message}")
            val removed = temp != song.uri && runCatching { doc(temp).name == temporary && DocumentsContract.deleteDocument(resolver, temp) }.getOrDefault(false)
            if (!removed) throw OperationReviewException("Original preservado; revise temporário $temporary: ${e.message}")
            throw e
        }
    }
}
