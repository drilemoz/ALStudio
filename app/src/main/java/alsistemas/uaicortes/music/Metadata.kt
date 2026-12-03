package alsistemas.uaicortes.music

import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.InputStream
import java.io.OutputStream

/** Null/blank fields are never written. No inference without explicit filename option. */
data class TagPatch(val title: String = "", val artist: String = "", val album: String = "", val year: String = "", val genre: String = "", val track: String = "", val fromFilename: Boolean = false, val clean: Boolean = false, val coverAction: CoverAction = CoverAction.KEEP, val coverAsset: String = "") {
    fun resolved(filename: String): TagPatch {
        fun tidy(s: String) = if (clean) s.replace(Regex("[\\p{Cntrl}]+"), " ").replace(Regex("\\s+"), " ").trim() else s.trim()
        return copy(title = tidy(if (fromFilename) filename.substringBeforeLast('.') else title), artist = tidy(artist), album = tidy(album), year = year.trim(), genre = tidy(genre), track = track.trim(), fromFilename = false, clean = false)
    }
    fun validate() {
        require(if (coverAction == CoverAction.REPLACE) coverAsset.matches(Regex("[a-f0-9-]{36}\\.img")) else coverAsset.isEmpty()) { "Referência de capa inválida" }
        require(listOf(title, artist, album, genre).all { it.length <= 1000 && '\u0000' !in it }) { "Texto muito longo ou inválido" }
        require(year.isBlank() || year.matches(Regex("[0-9]{4}")) && year != "0000") { "Informe um ano com quatro dígitos" }
        require(track.isBlank() || track.matches(Regex("[0-9]{1,6}(/[0-9]{1,6})?")) && track.split('/').all { it.toInt() > 0 }) { "Faixa inválida (ex.: 1 ou 1/12)" }
    }
    fun values(): List<Pair<String,String>> = listOf("Título" to title, "Artista" to artist, "Álbum" to album, "Ano" to year, "Gênero" to genre, "Faixa" to track).filter { it.second.isNotBlank() }
}

/** Conservative ID3 writer. Only simple v2.3/v2.4 headers and unflagged frames.
 * All unaffected frames, including artwork, and the complete post-tag stream are preserved.
 */
enum class CoverAction { KEEP, REPLACE, REMOVE }

object CoverFormat {
    const val MAX_BYTES = 4 * 1024 * 1024
    fun mime(data: ByteArray): String {
        require(data.size in 12..MAX_BYTES) { "Imagem inválida ou maior que 4 MB" }
        return when {
            data[0] == 0xff.toByte() && data[1] == 0xd8.toByte() && data[2] == 0xff.toByte() && data[data.lastIndex-1] == 0xff.toByte() && data.last() == 0xd9.toByte() -> "image/jpeg"
            data.copyOfRange(0,8).contentEquals(byteArrayOf(137.toByte(),80,78,71,13,10,26,10)) -> "image/png"
            else -> error("Escolha uma imagem JPEG ou PNG válida")
        }
    }
    fun payload(data: ByteArray): ByteArray = byteArrayOf(0) + mime(data).toByteArray(Charsets.US_ASCII) + byteArrayOf(0,3,0) + data
}

object Mp3Tags {
    private const val LIMIT = 16 * 1024 * 1024
    private data class Frame(val id: String, val bytes: ByteArray)
    private fun size(b: ByteArray, off: Int, sync: Boolean): Int {
        var result = 0L
        for (i in off until off + 4) {
            val n = b[i].toInt() and 255
            require(!sync || n < 128) { "Tamanho ID3 inválido" }
            result = (result shl if (sync) 7 else 8) or n.toLong()
        }
        require(result <= LIMIT) { "Tag muito grande" }
        return result.toInt()
    }
    private fun bytes(n: Int, sync: Boolean): ByteArray = ByteArray(4) { i -> ((n ushr ((3 - i) * if (sync) 7 else 8)) and if (sync) 127 else 255).toByte() }
    private fun isMpeg(b: ByteArray): Boolean {
        if (b.size < 4) return false
        val second = b[1].toInt() and 255; val third = b[2].toInt() and 255
        return (b[0].toInt() and 255) == 255 && second and 224 == 224 && second and 24 != 8 && second and 6 == 2 && (third ushr 4) in 1..14 && third and 12 != 12
    }
    fun rewrite(input: InputStream, output: OutputStream, patch: TagPatch, check: () -> Unit = {}, cover: ByteArray? = null, progress: (Long) -> Unit = {}) {
        patch.validate(); require((patch.coverAction == CoverAction.REPLACE) == (cover != null)) { "Imagem indisponível" }; require(patch.values().isNotEmpty() || patch.coverAction != CoverAction.KEEP) { "Nenhum campo alterado" }
        val data = DataInputStream(input)
        val prefix = ByteArray(10); data.readFully(prefix)
        val hasTag = prefix.copyOfRange(0,3).contentEquals(byteArrayOf(73,68,51))
        var version = 3
        val frames = mutableListOf<Frame>()
        var consumed = 10L
        val audioStart: ByteArray
        if (hasTag) {
            version = prefix[3].toInt()
            require(version in 3..4 && prefix[4].toInt() == 0 && prefix[5].toInt() == 0) { "Tag ID3 com versão ou recursos não suportados" }
            val tag = ByteArray(size(prefix, 6, true)); data.readFully(tag); consumed += tag.size
            var pos = 0
            while (pos < tag.size) {
                check()
                if (tag[pos].toInt() == 0) { require((pos until tag.size).all { tag[it].toInt() == 0 }) { "Preenchimento ID3 inválido" }; break }
                require(tag.size - pos >= 10) { "Quadro ID3 incompleto" }
                val id = String(tag, pos, 4, Charsets.US_ASCII)
                require(id.matches(Regex("[A-Z0-9]{4}")) && tag[pos+8].toInt() == 0 && tag[pos+9].toInt() == 0) { "Quadro ID3 não suportado: $id" }
                val len = size(tag, pos+4, version == 4)
                require(len > 0 && len <= tag.size - pos - 10) { "Quadro ID3 inválido: $id" }
                frames.add(Frame(id, tag.copyOfRange(pos, pos+10+len))); pos += 10+len
            }
            audioStart = ByteArray(4); data.readFully(audioStart); consumed += 4
        } else audioStart = prefix
        require(isMpeg(audioStart)) { "O conteúdo não começa com áudio MPEG Layer III válido" }
        val changes = linkedMapOf("TIT2" to patch.title, "TPE1" to patch.artist, "TALB" to patch.album, (if (version == 3) "TYER" else "TDRC") to patch.year, "TCON" to patch.genre, "TRCK" to patch.track).filterValues { it.isNotBlank() }
        val replaced = changes.keys + if (patch.year.isNotBlank()) setOf("TYER", "TDRC") else emptySet()
        val body = ByteArrayOutputStream()
        frames.filter { it.id !in replaced && (it.id != "APIC" || patch.coverAction == CoverAction.KEEP) }.forEach { body.write(it.bytes) }
        if (cover != null) {
            val payload = CoverFormat.payload(cover)
            body.write("APIC".toByteArray(Charsets.US_ASCII)); body.write(bytes(payload.size, version == 4)); body.write(byteArrayOf(0,0)); body.write(payload)
        }
        for ((id, value) in changes) {
            val payload = if (version == 3) byteArrayOf(1) + value.toByteArray(Charsets.UTF_16) else byteArrayOf(3) + value.toByteArray(Charsets.UTF_8)
            body.write(id.toByteArray(Charsets.US_ASCII)); body.write(bytes(payload.size, version == 4)); body.write(byteArrayOf(0,0)); body.write(payload)
        }
        require(body.size() <= LIMIT) { "Tag resultante muito grande" }
        output.write(byteArrayOf(73,68,51,version.toByte(),0,0)); output.write(bytes(body.size(), true)); body.writeTo(output)
        output.write(audioStart); progress(consumed)
        val buffer = ByteArray(128 * 1024)
        while (true) { check(); val n = data.read(buffer); if (n < 0) break; if (n > 0) { output.write(buffer,0,n); consumed += n; progress(consumed) } }
        output.flush()
    }
}
