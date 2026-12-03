package alsistemas.alstudio.music

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

/** Exact leading ID3v2 snapshot. The entire remaining stream is bound by SHA-256. */
internal object TagBackup {
    const val MAX_TAG = 16 * 1024 * 1024 + 10
    const val MAGIC_MP3 = 0x414C5331 // ALS1
    const val MAGIC_M4A = 0x414C5332 // ALS2
    const val MAGIC_FLAC = 0x414C5333 // ALS3
    private fun magic(m4a: Boolean, flac: Boolean) = when {
        flac -> MAGIC_FLAC
        m4a -> MAGIC_M4A
        else -> MAGIC_MP3
    }
    data class Snapshot(val header: ByteArray, val bodyHash: ByteArray)
    private fun digest() = MessageDigest.getInstance("SHA-256")
    fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }
    fun key(path: String, bodyHash: ByteArray) = hex(digest().digest(path.toByteArray(Charsets.UTF_8))) + "-" + hex(bodyHash)
    private fun headerSize(h: ByteArray): Int {
        require(h.size >= 10 && h[0] == 73.toByte() && h[1] == 68.toByte() && h[2] == 51.toByte()) { "Cabeçalho ID3 inválido" }
        require(h[3].toInt() in 3..4 && h[4].toInt() == 0 && h[5].toInt() == 0) { "ID3 com recursos não suportados pelo backup" }
        var n = 0
        for (i in 6..9) { val b = h[i].toInt() and 255; require(b < 128); n = (n shl 7) or b }
        require(n <= MAX_TAG - 10) { "Tag excede 16 MiB" }
        return n + 10
    }
    private fun validHeader(h: ByteArray) = h.isEmpty() || headerSize(h) == h.size
    private fun mpeg(b: ByteArray): Boolean {
        val x = b[1].toInt() and 255; val y = b[2].toInt() and 255
        return b[0] == 255.toByte() && x and 224 == 224 && x and 24 != 8 && x and 6 == 2 && (y ushr 4) in 1..14 && y and 12 != 12
    }
    private fun stream(input: InputStream, replacement: Snapshot?, output: OutputStream?, check: () -> Unit, progress: (Long) -> Unit): Snapshot {
        val data = DataInputStream(input)
        val first = ByteArray(10); data.readFully(first)
        val tagged = first[0] == 73.toByte() && first[1] == 68.toByte() && first[2] == 51.toByte()
        val header = if (tagged) ByteArray(headerSize(first)).also { first.copyInto(it); data.readFully(it, 10, it.size - 10) } else ByteArray(0)
        val start = if (tagged) ByteArray(4).also { data.readFully(it) } else first
        require(mpeg(start)) { "Conteúdo MP3 não reconhecido" }
        if (replacement != null) require(validHeader(replacement.header) && replacement.bodyHash.size == 32) { "Backup inválido" }
        output?.write(requireNotNull(replacement).header)
        val hash = digest(); hash.update(start); output?.write(start)
        var consumed = header.size.toLong() + start.size
        progress(consumed)
        val buffer = ByteArray(128 * 1024)
        while (true) {
            check(); val n = data.read(buffer); if (n < 0) break
            if (n > 0) { hash.update(buffer, 0, n); output?.write(buffer, 0, n); consumed += n; progress(consumed) }
        }
        val body = hash.digest()
        require(replacement == null || MessageDigest.isEqual(body, replacement.bodyHash)) { "O conteúdo do áudio mudou; restauração bloqueada" }
        output?.flush()
        return Snapshot(header, body)
    }
    fun capture(input: InputStream, check: () -> Unit = {}, progress: (Long) -> Unit = {}): Snapshot = stream(input, null, null, check, progress)
    fun restore(input: InputStream, output: OutputStream, snapshot: Snapshot, check: () -> Unit = {}, progress: (Long) -> Unit = {}) { stream(input, snapshot, output, check, progress) }
    private fun checksum(s: Snapshot) = digest().apply { update(s.header); update(s.bodyHash) }.digest()
    fun write(output: OutputStream, s: Snapshot, m4a: Boolean = false, flac: Boolean = false) {
        require((if (flac) FlacTags.validSnapshot(s.header) else if (m4a) M4aTags.validSnapshot(s.header) else validHeader(s.header)) && s.bodyHash.size == 32)
        val d = DataOutputStream(output); d.writeInt(magic(m4a, flac)); d.writeInt(s.header.size); d.write(s.header); d.write(s.bodyHash); d.write(checksum(s)); d.flush()
    }
    fun read(input: InputStream, m4a: Boolean = false, flac: Boolean = false): Snapshot {
        val d = DataInputStream(input); require(d.readInt() == (magic(m4a, flac))) { "Formato de backup inválido" }
        val n = d.readInt(); require(n in 0..MAX_TAG) { "Tamanho de backup inválido" }
        val s = Snapshot(ByteArray(n).also { d.readFully(it) }, ByteArray(32).also { d.readFully(it) })
        val sum = ByteArray(32); d.readFully(sum)
        require(d.read() == -1 && (if (flac) FlacTags.validSnapshot(s.header) else if (m4a) M4aTags.validSnapshot(s.header) else validHeader(s.header)) && MessageDigest.isEqual(sum, checksum(s))) { "Backup corrompido" }
        return s
    }
}
