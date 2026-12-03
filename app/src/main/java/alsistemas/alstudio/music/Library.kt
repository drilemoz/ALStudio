package alsistemas.alstudio.music

import android.content.Context
import android.net.Uri
import android.media.MediaMetadataRetriever
import androidx.documentfile.provider.DocumentFile
import java.security.MessageDigest
import java.io.File
import java.time.LocalDateTime
import android.provider.DocumentsContract
import java.util.UUID
import java.io.InterruptedIOException

 data class Song(val uri: Uri, val original: String, val title: String, val artist: String, val album: String, val year: String, val track: String, val duration: Long, val size: Long, val mime: String, val modified: Long = 0L, val genre: String = "", val titleMissing: Boolean = false, val artistMissing: Boolean = false, val hasCover: Boolean? = null, val firstSeen: Long = 0L)
 data class Plan(val song: Song, val artist: String, val album: String, val filename: String, val tags: TagPatch? = null, val folders: List<String> = listOf(artist, album).filter { it.isNotBlank() }, val onlineRelease: String = "", val undoId: String = "", val identificationMode: String = AcousticRules.TEXT) {
    val relativePath: String get() = (folders + filename).joinToString(" / ")
}
class Library(private val ctx: Context) {
    private val resolver = ctx.contentResolver
    private val history = File(ctx.filesDir, "historico.txt")
    fun log(msg: String) { synchronized(historyLock) { history.appendText("${LocalDateTime.now()} | ${msg.replace('\n', ' ')}\n") } }
    companion object { private val historyLock = Any() }
    fun history() = synchronized(historyLock) { if (history.exists()) history.readText() else "Nenhuma operação registrada." }
    fun tree(uri: Uri) = requireNotNull(DocumentFile.fromTreeUri(ctx, uri)) { "Pasta indisponível." }
    internal fun scan(uri: Uri, force: Boolean = false, check: () -> Unit = {}, progress: (Int) -> Unit): Pair<List<Song>, ScanStats> {
        val started = android.os.SystemClock.elapsedRealtime()
        val root = tree(uri)
        require(root.isDirectory && root.canRead()) { "Pasta inacessível. Selecione novamente a biblioteca." }
        val local = uri.authority == "com.android.externalstorage.documents"
        val index = LibraryIndex(ctx)
        val snapshot = index.load(uri, force || !local)
        val observedAt = System.currentTimeMillis()
        val songs = mutableListOf<Song>()
        val cacheable = mutableListOf<Song>()
        val pending = java.util.ArrayDeque<String>()
        val seen = hashSetOf<String>()
        val listed = hashSetOf<String>()
        pending.add(DocumentsContract.getTreeDocumentId(uri))
        val columns = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED)
        val temporary = Regex("\\.alstudio-[a-f0-9-]{36}-.*")
        var reused = 0; var read = 0; var lastProgress = started
        while (pending.isNotEmpty()) {
            check()
            val parent = pending.removeFirst()
            if (!listed.add(parent)) continue
            val children = DocumentsContract.buildChildDocumentsUriUsingTree(uri, parent)
            // Read each directory in one query, close cursor before opening audio streams.
            val documents = requireNotNull(resolver.query(children, columns, null, null, null)) { "Não foi possível listar a pasta." }.use { c ->
                val idCol = c.getColumnIndexOrThrow(columns[0]); val nameCol = c.getColumnIndexOrThrow(columns[1]); val mimeCol = c.getColumnIndexOrThrow(columns[2])
                val sizeCol = c.getColumnIndex(columns[3]); val modifiedCol = c.getColumnIndex(columns[4])
                buildList {
                    while (c.moveToNext()) {
                        check()
                        val id = c.getString(idCol) ?: continue
                        val name = c.getString(nameCol).orEmpty()
                        val mime = c.getString(mimeCol).orEmpty()
                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) { pending.add(id); continue }
                        if (name.isBlank() || name.startsWith(".alstudio-tags-") || temporary.matches(name)) continue
                        if (!(mime.startsWith("audio/") || name.substringAfterLast('.', "").lowercase() in Rules.extensions)) continue
                        val document = DocumentsContract.buildDocumentUriUsingTree(uri, id).toString()
                        if (!seen.add(document)) continue
                        val size = if (sizeCol >= 0 && !c.isNull(sizeCol)) c.getLong(sizeCol).coerceAtLeast(0) else 0L
                        val modified = if (modifiedCol >= 0 && !c.isNull(modifiedCol)) c.getLong(modifiedCol).coerceAtLeast(0) else 0L
                        add(LibraryStamp(document, name, mime.ifBlank { "application/octet-stream" }, size, modified))
                    }
                }
            }
            for (stamp in documents) {
                check()
                val previous = snapshot.songs[stamp.uri]
                if (previous != null && stamp.matches(previous.stamp(), local, force)) {
                    songs.add(previous); cacheable.add(previous); reused++
                } else {
                    val (rawSong, complete) = readSong(stamp)
                    val song = rawSong.copy(firstSeen=SmartPlaylistRules.firstSeen(snapshot.known[stamp.uri],snapshot.hasBaseline,observedAt))
                    songs.add(song)
                    if (complete && song.hasCover != null && stamp.reusable(local)) cacheable.add(song)
                    read++
                }
                val now = android.os.SystemClock.elapsedRealtime()
                if (now - lastProgress >= 150L) { progress(songs.size); lastProgress = now }
            }
        }
        check()
        val saved = runCatching { index.save(uri, snapshot, songs, cacheable) }.getOrDefault(false)
        val stats = ScanStats(reused, read, android.os.SystemClock.elapsedRealtime() - started, saved)
        progress(songs.size)
        log("Análise: ${stats.summary()}")
        return songs.sortedWith(compareBy({ it.artist.lowercase() }, { it.album.lowercase() }, { it.original.lowercase() })) to stats
    }
    private fun readSong(stamp: LibraryStamp): Pair<Song, Boolean> {
        val document = Uri.parse(stamp.uri)
        val yearPattern = Regex("(?<!\\d)[0-9]{4}(?!\\d)")
        val mm = MediaMetadataRetriever()
        try {
            val readable = runCatching { mm.setDataSource(ctx, document) }.onFailure { log("Leitura de tags: ${stamp.name} — ${it.message}") }.isSuccess
            var complete = readable
            fun tag(key: Int): String = if (!readable) "" else runCatching { mm.extractMetadata(key).orEmpty() }.getOrElse { complete = false; "" }
            val rawTitle = tag(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val rawArtist = tag(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val year = yearPattern.find(tag(MediaMetadataRetriever.METADATA_KEY_YEAR).ifBlank { tag(MediaMetadataRetriever.METADATA_KEY_DATE) })?.value?.takeUnless { it == "0000" }.orEmpty()
            val song = Song(document, stamp.name, rawTitle.ifBlank { stamp.name.substringBeforeLast('.') }, rawArtist.ifBlank { tag(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST) }, tag(MediaMetadataRetriever.METADATA_KEY_ALBUM), year, tag(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER), tag(MediaMetadataRetriever.METADATA_KEY_DURATION).toLongOrNull() ?: 0L, stamp.size, stamp.mime, stamp.modified, tag(MediaMetadataRetriever.METADATA_KEY_GENRE), rawTitle.isBlank(), rawArtist.isBlank(), if (readable) runCatching { mm.embeddedPicture != null }.getOrNull() else null)
            return song to complete
        } finally { runCatching { mm.release() } }
    }
    // Query only the affected document, never enumerate the directory here.
    internal fun readIndexedDocument(uri: Uri): Pair<Song, Boolean> {
        val cols = arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED)
        val stamp = requireNotNull(resolver.query(uri, cols, null, null, null)) { "Arquivo indisponível" }.use { c ->
            require(c.moveToFirst()) { "Arquivo não encontrado" }
            val name = c.getString(0).orEmpty(); val mime = c.getString(1).orEmpty()
            require(name.isNotBlank() && (mime.startsWith("audio/") || name.substringAfterLast('.', "").lowercase() in Rules.extensions)) { "Documento não musical" }
            LibraryStamp(uri.toString(),name,mime.ifBlank { "application/octet-stream" },c.getLong(2).coerceAtLeast(0),c.getLong(3).coerceAtLeast(0))
        }
        return readSong(stamp)
    }
    fun plan(song: Song, pattern: OrganizationRules.Compiled, edited: String? = null): Plan {
        val values = OrganizationRules.Values(song.title, song.artist, song.album, song.year, song.track, song.genre, song.original)
        return Plan(song, Rules.artist(song.artist), Rules.album(song.album, song.year), pattern.filename(values, edited), folders = pattern.folderPath(values))
    }
    private fun dir(parent: DocumentFile, name: String): DocumentFile {
        val existing = matchingChild(parent, name)
        if (existing != null) { require(existing.isDirectory && existing.name == name) { "Nome de pasta ocupado ou com grafia diferente: $name" }; return existing }
        return requireNotNull(parent.createDirectory(name)) { "Não foi possível criar $name" }.also { require(it.isDirectory && it.name == name) { "Provedor alterou a pasta: $name" } }
    }
    private fun matchingChild(parent: DocumentFile, name: String): DocumentFile? = parent.listFiles().firstOrNull { child -> child.name?.let { OrganizationRules.conflictKey(listOf(it)) == OrganizationRules.conflictKey(listOf(name)) } == true }
    fun sha(uri: Uri, check: () -> Unit = {}): String {
        val digest = MessageDigest.getInstance("SHA-256")
        requireNotNull(resolver.openInputStream(uri)).use { input ->
            val b = ByteArray(128 * 1024)
            while (true) { check(); val n = input.read(b); if (n < 0) break; if (n > 0) digest.update(b, 0, n) }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
    // SAF providers may not expose capacity. Null means unknown, not unlimited.
    private fun availableBytes(uri: Uri): Long? = runCatching {
        val rootId = DocumentsContract.getTreeDocumentId(uri).substringBefore(':')
        val roots = DocumentsContract.buildRootsUri(requireNotNull(uri.authority))
        resolver.query(roots, arrayOf(DocumentsContract.Root.COLUMN_ROOT_ID, DocumentsContract.Root.COLUMN_AVAILABLE_BYTES), null, null, null)?.use { c ->
            var available: Long? = null
            while (c.moveToNext()) if (c.getString(0).equals(rootId, true) && !c.isNull(1)) available = c.getLong(1).takeIf { it >= 0 }
            available
        }
    }.getOrNull()
    fun copy(plan: Plan, destination: Uri, move: Boolean, check: () -> Unit = {}, progress: (String, Long) -> Unit = { _, _ -> }, expectedHash: String? = null, receipt: (FileReceipt) -> Unit = {}): String {
        check()
        require((plan.folders + plan.filename).all(OrganizationRules::isSafeComponent)) { "Caminho inválido; revise a proposta." }
        val p = plan.folders.fold(tree(destination)) { parent, name -> dir(parent, name) }
        if (matchingChild(p, plan.filename) != null) return "Ignorada: destino já existe — ${plan.filename}"
        val source = requireNotNull(DocumentFile.fromSingleUri(ctx, plan.song.uri))
        require(source.isFile && source.name == plan.song.original) { "Origem alterada ou indisponível" }
        val size = source.length()
        val modified = source.lastModified()
        if (plan.song.size > 0) require(size == plan.song.size) { "Tamanho da origem mudou; analise novamente" }
        if (plan.song.modified > 0) require(modified == plan.song.modified) { "Origem modificada; analise novamente" }
        availableBytes(destination)?.let { require(size <= it) { "Espaço insuficiente no destino" } }
        val tempName = ".alstudio-${UUID.randomUUID()}-${plan.filename.substringAfterLast('.', "audio")}"
        val path = (plan.folders + plan.filename).joinToString("/")
        log("Iniciando: ${source.uri} -> ${p.uri}/$path | temporário: $tempName")
        val target = requireNotNull(p.createFile(plan.song.mime, tempName)) { "Falha ao criar temporário" }
        var publishing = false
        try {
            require(!sameLocalDocument(target.uri, source.uri) && target.uri != source.uri && target.name.orEmpty().startsWith(tempName)) { "Provedor não criou um temporário exclusivo" }
            val digest = MessageDigest.getInstance("SHA-256")
            var copied = 0L
            progress("Copiando", 0)
            requireNotNull(resolver.openInputStream(source.uri)).use { input ->
                requireNotNull(resolver.openOutputStream(target.uri, "w")).use { output ->
                    val buffer = ByteArray(128 * 1024)
                    while (true) {
                        check(); val n = input.read(buffer); if (n < 0) break
                        if (n > 0) { output.write(buffer, 0, n); digest.update(buffer, 0, n); copied += n; progress("Copiando", copied) }
                    }
                    output.flush()
                }
            }
            val expected = digest.digest().joinToString("") { "%02x".format(it) }
            require(expectedHash == null || expected == expectedHash) { "Conteúdo mudou desde o registro; original preservado" }
            require(size <= 0 || copied == size) { "Tamanho copiado divergente" }
            progress("Verificando integridade", copied)
            require(sha(target.uri, check) == expected) { "Cópia divergente (SHA-256)" }
            require(source.length() == size && source.lastModified() == modified) { "Origem modificada durante a cópia" }
            check()
            if (matchingChild(p, plan.filename) != null) throw IllegalStateException("Conflito de nome no destino")
            // After publication is attempted, never delete the target automatically: its URI/name may have changed.
            publishing = true
            require(target.renameTo(plan.filename)) { "Provedor recusou finalizar o temporário" }
            require(target.name == plan.filename && target.uri != source.uri && !sameLocalDocument(target.uri, source.uri)) { "Provedor alterou o destino" }
            require(sha(target.uri, check) == expected) { "Destino final divergente" }
            log("Cópia verificada: ${source.uri} -> ${target.uri} ($path)")
            if (move) {
                progress("Verificando origem", copied)
                require(sha(source.uri, check) == expected && source.length() == size && source.lastModified() == modified) { "Origem mudou; mantida por segurança" }
                check()
                if (source.delete()) { log("Original removido após verificação: ${plan.song.original}"); receipt(FileReceipt(source.uri.toString(), target.uri.toString(), plan.song.original, plan.filename, expected, copied, modified, target.lastModified(), plan.song.mime)); return "Movida: $path" }
                throw OperationReviewException("Cópia concluída; original preservado (remoção recusada): $path")
            }
            receipt(FileReceipt(source.uri.toString(), target.uri.toString(), plan.song.original, plan.filename, expected, copied, modified, target.lastModified(), plan.song.mime))
            return "Copiada: $path"
        } catch (e: Exception) {
            val canClean = !publishing && target.uri != source.uri && !sameLocalDocument(target.uri, source.uri) && runCatching { target.name.orEmpty().startsWith(tempName) && target.delete() }.getOrDefault(false)
            if (!canClean || e is InterruptedIOException) throw OperationReviewException("Revisar $path / $tempName: ${e.message}")
            throw e
        }
    }
    fun rename(song: Song, name: String, check: () -> Unit = {}, expectedHash: String? = null, receipt: (FileReceipt) -> Unit = {}): String {
        require(OrganizationRules.isSafeComponent(name)) { "Nome inválido; revise a proposta." }
        val target = name
        if (target == song.original) return "Nome inalterado"
        val doc = requireNotNull(DocumentFile.fromSingleUri(ctx, song.uri))
        require(doc.isFile && doc.name == song.original && (song.size <= 0L || doc.length() == song.size) && (song.modified <= 0L || doc.lastModified() == song.modified)) { "Origem alterada; analise novamente" }
        // SingleDocumentFile não implementa renameTo; usa DocumentsContract, que retorna a URI nova.
        val docId = android.provider.DocumentsContract.getDocumentId(song.uri)
        val parentId = docId.substringBeforeLast('/', "")
        // O provedor pode renomear com sufixo; checagem explícita disponível no provedor de armazenamento externo.
        if (song.uri.authority == "com.android.externalstorage.documents") {
            val parent = if (parentId.isNotEmpty()) parentId else docId.substringBefore(':') + ":"
            // Não use fromTreeUri para representar o pai, pois ele retorna a raiz concedida.
            val childUri = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(song.uri,parent)
            requireNotNull(resolver.query(childUri, arrayOf(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME),null,null,null)) { "Não foi possível verificar conflitos" }.use { c -> while(c.moveToNext()) require(!c.getString(0).equals(target,true)) { "Nome já existe na pasta" } }
        } else throw IllegalStateException("Renomeação segura disponível no armazenamento local e cartão SD pelo seletor do Android.")
        val beforeSize = doc.length(); val beforeModified = doc.lastModified()
        val beforeHash = sha(doc.uri, check)
        require(expectedHash == null || expectedHash == beforeHash) { "Conteúdo alterado desde o registro" }
        require(doc.length() == beforeSize && doc.lastModified() == beforeModified) { "Origem modificada durante a verificação" }
        check()
        val next = requireNotNull(android.provider.DocumentsContract.renameDocument(resolver,doc.uri,target)) { "Renomeação recusada" }
        val actual = DocumentFile.fromSingleUri(ctx,next)?.name ?: target
        log("Renomeada: ${song.original} -> $actual | ${song.uri} -> $next")
        if (actual != target) throw OperationReviewException("Provedor alterou o nome para $actual; revise a pasta")
        val renamed = requireNotNull(DocumentFile.fromSingleUri(ctx, next))
        if (renamed.length() != beforeSize || sha(next, check) != beforeHash) throw OperationReviewException("Nome alterado; conteúdo divergente, revise o arquivo")
        receipt(FileReceipt(song.uri.toString(), next.toString(), song.original, actual, beforeHash, beforeSize, beforeModified, renamed.lastModified(), song.mime))
        return "Renomeada: $actual"
    }
}

class OperationReviewException(message: String) : IllegalStateException(message)
