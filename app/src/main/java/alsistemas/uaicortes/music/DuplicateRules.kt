package alsistemas.uaicortes.music

import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.InputStream
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale

enum class DuplicateKind(val label: String) { EXACT("Arquivo idêntico"), MP3("Dados MP3 idênticos (sem ID3)"), POSSIBLE("Possível mesma música") }
data class DuplicateEntry(val id: String, val title: String, val artist: String, val duration: Long, val exact: String? = null, val mp3: String? = null)
data class DuplicateGroup(val kind: DuplicateKind, val ids: List<String>)
object DuplicateRules {
    fun normalized(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFKD).replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()
    fun groups(entries: List<DuplicateEntry>): List<DuplicateGroup> {
        val unique = entries.distinctBy { it.id }
        val results = mutableListOf<DuplicateGroup>()
        val seen = hashSetOf<Set<String>>()
        fun add(kind: DuplicateKind, rows: List<DuplicateEntry>) {
            val ids = rows.map { it.id }
            if (ids.size > 1 && seen.add(ids.toSet())) results.add(DuplicateGroup(kind, ids))
        }
        unique.filter { !it.exact.isNullOrEmpty() }.groupBy { it.exact }.values.forEach { add(DuplicateKind.EXACT, it) }
        unique.filter { !it.mp3.isNullOrEmpty() }.groupBy { it.mp3 }.values.forEach { add(DuplicateKind.MP3, it) }
        unique.filter { it.duration > 0 && normalized(it.title).isNotEmpty() && normalized(it.artist).isNotEmpty() }
            .groupBy { normalized(it.artist) to normalized(it.title) }.values.forEach { rows ->
                // Overlapping windows prevent chain grouping distant durations; retain all close matches.
                val sorted = rows.sortedBy { it.duration }
                var end = 0
                var previousEnd = -1
                for (start in sorted.indices) {
                    end = maxOf(end, start + 1)
                    while (end < sorted.size && sorted[end].duration - sorted[start].duration <= 2000L) end++
                    if (end > previousEnd) add(DuplicateKind.POSSIBLE, sorted.subList(start, end))
                    previousEnd = end
                }
            }
        return results
    }
    /** Hash the post-ID3v2 MP3 stream, excluding a conventional final ID3v1 tag.
     * Not an acoustic fingerprint; unsupported headers are rejected conservatively. */
    fun mp3Hash(raw: InputStream, check: () -> Unit = {}): String {
        val input = DataInputStream(BufferedInputStream(raw))
        val header = ByteArray(10); input.readFully(header)
        val tagged = header.copyOfRange(0, 3).contentEquals(byteArrayOf(73, 68, 51))
        val first = if (tagged) {
            require(header[3].toInt() in 2..4 && header[4].toInt() == 0 && header[5].toInt() == 0) { "ID3 não suportado" }
            var size = 0
            for (i in 6..9) { val n = header[i].toInt() and 255; require(n < 128); size = (size shl 7) or n }
            val skip = ByteArray(8192)
            while (size > 0) { check(); val n = minOf(size, skip.size); input.readFully(skip, 0, n); size -= n }
            ByteArray(10).also { input.readFully(it) }
        } else header
        val b = first[1].toInt() and 255; val c = first[2].toInt() and 255
        require((first[0].toInt() and 255) == 255 && (b and 224) == 224 && (b and 24) != 8 && (b and 6) == 2 && (c ushr 4) in 1..14 && (c and 12) != 12) { "Fluxo MPEG Layer III não reconhecido" }
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(128 * 1024 + 128)
        first.copyInto(buffer); var held = first.size; var total = first.size.toLong()
        while (true) {
            check(); val n = input.read(buffer, held, buffer.size - held)
            if (n < 0) break
            if (n == 0) continue
            total += n; val available = held + n; val flush = (available - 128).coerceAtLeast(0)
            digest.update(buffer, 0, flush); buffer.copyInto(buffer, 0, flush, available); held = available - flush
        }
        require(total >= 128) { "MP3 muito curto" }
        val id3v1 = held == 128 && buffer[0] == 84.toByte() && buffer[1] == 65.toByte() && buffer[2] == 71.toByte()
        require(!id3v1 || total > 128)
        if (!id3v1) digest.update(buffer, 0, held)
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
    fun canReadLibrary(localBusy: Boolean, operationActive: Boolean): Boolean = !localBusy && !operationActive
}
