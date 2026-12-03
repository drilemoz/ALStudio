package alsistemas.alstudio.music

import java.io.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Locale

/** Native FLAC (RFC 9639): only comment/picture blocks change, audio frames copied verbatim. */
internal object FlacTags {
    private val marker = byteArrayOf(102, 76, 97, 67)
    private const val LIMIT = TagBackup.MAX_TAG
    private const val BLOCK_LIMIT = 0xffffff
    private data class Block(val type: Int, val bytes: ByteArray)
    private data class Comments(val vendor: ByteArray, val fields: List<ByteArray>)
    private fun readHeader(input: DataInputStream, check: () -> Unit): List<Block> {
        require(ByteArray(4).also { input.readFully(it) }.contentEquals(marker)) { "FLAC nativo não reconhecido" }
        val blocks = mutableListOf<Block>(); var size = 4
        do {
            check()
            val flag = input.readUnsignedByte(); val type = flag and 127
            val length = (input.readUnsignedByte() shl 16) or (input.readUnsignedByte() shl 8) or input.readUnsignedByte()
            size += 4 + length
            require(size <= LIMIT && blocks.size < 4096 && type in 0..6) { "Metadados FLAC grandes ou incompatíveis" }
            require(if (blocks.isEmpty()) type == 0 && length == 34 else type != 0) { "STREAMINFO inválido" }
            require(type != 4 || blocks.none { it.type == 4 }) { "Comentários FLAC duplicados" }
            blocks.add(Block(type, ByteArray(length).also { input.readFully(it) }))
        } while (flag and 128 == 0)
        return blocks
    }
    private fun header(blocks: List<Block>): ByteArray {
        require(blocks.size in 1..4096 && blocks.all { it.bytes.size <= BLOCK_LIMIT } && blocks.sumOf { 4L + it.bytes.size } + 4 <= LIMIT) { "Metadados FLAC excedem o limite" }
        val out = ByteArrayOutputStream(); out.write(marker)
        blocks.forEachIndexed { i, b ->
            val n = b.bytes.size
            out.write(b.type or (if (i == blocks.lastIndex) 128 else 0))
            out.write(n ushr 16); out.write(n ushr 8); out.write(n); out.write(b.bytes)
        }
        return out.toByteArray()
    }
    private fun parseSnapshot(bytes: ByteArray): List<Block> {
        val input = DataInputStream(ByteArrayInputStream(bytes)); val blocks = readHeader(input) {}
        require(input.read() == -1) { "Backup FLAC inválido" }; return blocks
    }
    fun validSnapshot(bytes: ByteArray): Boolean = runCatching { parseSnapshot(bytes); true }.getOrDefault(false)
    private fun comments(bytes: ByteArray): Comments {
        val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        fun field(): ByteArray {
            require(b.remaining() >= 4) { "Comentário FLAC truncado" }
            val n = b.int; require(n in 0..b.remaining()) { "Comentário FLAC inválido" }
            return ByteArray(n).also { b.get(it) }
        }
        val vendor = field(); require(b.remaining() >= 4)
        val count = b.int; require(count in 0..minOf(100_000, b.remaining() / 4)) { "Quantidade de comentários inválida" }
        val fields = List(count) { field() }; require(!b.hasRemaining()) { "Dados extras nos comentários FLAC" }
        return Comments(vendor, fields)
    }
    private fun serialize(c: Comments): ByteArray {
        val total = 8L + c.vendor.size + c.fields.sumOf { 4L + it.size }
        require(total <= BLOCK_LIMIT) { "Comentários FLAC muito grandes" }
        val b = ByteBuffer.allocate(total.toInt()).order(ByteOrder.LITTLE_ENDIAN)
        fun putField(bytes: ByteArray) { b.putInt(bytes.size); b.put(bytes) }
        putField(c.vendor); b.putInt(c.fields.size); c.fields.forEach(::putField); return b.array()
    }
    private fun key(field: ByteArray): String = field.indexOf(61.toByte()).let { n ->
        if (n <= 0) "" else String(field, 0, n, Charsets.US_ASCII).uppercase(Locale.ROOT)
    }
    private fun picture(image: ByteArray): Block {
        val mime = CoverFormat.mime(image).toByteArray(Charsets.US_ASCII); val out = ByteArrayOutputStream()
        DataOutputStream(out).apply {
            writeInt(3); writeInt(mime.size); write(mime); writeInt(0)
            // Informational dimensions/depth: zero means unknown (RFC 9639).
            repeat(4) { writeInt(0) }; writeInt(image.size); write(image)
        }
        return Block(6, out.toByteArray())
    }
    private fun edit(blocks: List<Block>, patch: TagPatch, cover: ByteArray?): List<Block> {
        patch.validate(); require(patch.values().isNotEmpty() || patch.coverAction != CoverAction.KEEP) { "Nenhum campo alterado" }; require((cover != null) == (patch.coverAction == CoverAction.REPLACE)) { "Capa ausente ou inesperada" }
        val changes = linkedMapOf("TITLE" to patch.title, "ARTIST" to patch.artist, "ALBUM" to patch.album,
            "DATE" to patch.year, "GENRE" to patch.genre, "TRACKNUMBER" to patch.track.substringBefore('/')).filterValues { it.isNotBlank() }.toMutableMap()
        if ('/' in patch.track) changes["TRACKTOTAL"] = patch.track.substringAfter('/')
        val removed = changes.keys.toMutableSet()
        if (patch.year.isNotBlank()) removed.add("YEAR")
        if ('/' in patch.track) removed.add("TOTALTRACKS")
        if (patch.coverAction != CoverAction.KEEP) removed.addAll(listOf("METADATA_BLOCK_PICTURE", "COVERART", "COVERARTMIME"))
        val result = blocks.toMutableList(); val index = result.indexOfFirst { it.type == 4 }
        if (changes.isNotEmpty() || (index >= 0 && patch.coverAction != CoverAction.KEEP)) {
            val old = if (index >= 0) comments(result[index].bytes) else Comments("ALStudioMusic".toByteArray(), emptyList())
            val fields = old.fields.filter { key(it) !in removed } + changes.map { (k, v) -> "$k=$v".toByteArray(Charsets.UTF_8) }
            val updated = Block(4, serialize(Comments(old.vendor, fields)))
            if (index >= 0) result[index] = updated else result.add(1, updated)
        }
        if (patch.coverAction != CoverAction.KEEP) result.removeAll { it.type == 6 }
        if (cover != null) result.add(picture(cover)); return result
    }
    private fun identity(blocks: List<Block>): ByteArray = header(blocks.filter { it.type != 4 && it.type != 6 })
    private fun stream(input: InputStream, output: OutputStream?, patch: TagPatch?, cover: ByteArray?, snapshot: TagBackup.Snapshot?, check: () -> Unit, progress: (Long) -> Unit): TagBackup.Snapshot {
        val data = DataInputStream(input); val blocks = readHeader(data, check); val original = header(blocks)
        val immutable = identity(blocks)
        val replacement = when {
            snapshot != null -> parseSnapshot(snapshot.header).also { require(identity(it).contentEquals(immutable)) { "Estrutura FLAC mudou" } }
            patch != null -> edit(blocks, patch, cover)
            else -> blocks
        }
        val hash = MessageDigest.getInstance("SHA-256"); hash.update(immutable)
        val first = ByteArray(2).also { data.readFully(it) }
        require(first[0] == 0xff.toByte() && (first[1].toInt() and 0xfe) == 0xf8) { "Quadros FLAC não reconhecidos" }
        output?.write(header(replacement)); output?.write(first); hash.update(first)
        var consumed = original.size.toLong() + first.size; progress(consumed)
        val buffer = ByteArray(128 * 1024)
        while (true) {
            check(); val n = data.read(buffer); if (n < 0) break
            if (n > 0) { hash.update(buffer, 0, n); output?.write(buffer, 0, n); consumed += n; progress(consumed) }
        }
        val bodyHash = hash.digest()
        require(snapshot == null || MessageDigest.isEqual(snapshot.bodyHash, bodyHash)) { "Áudio FLAC mudou; restauração bloqueada" }
        output?.flush(); return TagBackup.Snapshot(original, bodyHash)
    }
    fun capture(input: InputStream, check: () -> Unit = {}, progress: (Long) -> Unit = {}) = stream(input, null, null, null, null, check, progress)
    fun rewrite(input: InputStream, output: OutputStream, patch: TagPatch, check: () -> Unit = {}, cover: ByteArray? = null, progress: (Long) -> Unit = {}) { stream(input, output, patch, cover, null, check, progress) }
    fun restore(input: InputStream, output: OutputStream, snapshot: TagBackup.Snapshot, check: () -> Unit = {}, progress: (Long) -> Unit = {}) { stream(input, output, null, null, snapshot, check, progress) }
}
