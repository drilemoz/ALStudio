package alsistemas.uaicortes.music

import java.text.Normalizer
import java.util.Locale

internal enum class NameField(val label: String) { ARTIST("Artista"), ALBUM("Álbum") }
internal data class NameInput(val id: String, val artist: String, val album: String, val year: String,
                              val artistMissing: Boolean, val editable: Boolean)
internal data class NameMember(val id: String, val value: String, val editable: Boolean)
internal data class NameGroup(val field: NameField, val key: String, val artistScope: String, val year: String,
                              val members: List<NameMember>, val options: List<String>) {
    val suggested get() = options.first()
    fun changes(target: String): List<NameMember> {
        require(target in options) { "Grafia não pertence ao grupo" }
        return members.filter { it.editable && it.value != target }
    }
    val eligible get() = members.count { it.editable }
}

/** Only orthographic equivalence, not identity matching. Never drop punctuation or infer missing tags. */
internal object NormalizationRules {
    private val spaces = Regex("[\\p{Z}\\s]+"); private val marks = Regex("\\p{M}+")
    private val invalid = Regex("[\\p{Cc}\\p{Cf}]")
    private val generic = setOf("unknown", "unknown artist", "unknown album", "desconhecido", "artista desconhecido", "album desconhecido", "sem artista", "sem album", "untitled", "various artists", "varios artistas")
    fun clean(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFC).replace(spaces, " ").trim()
    fun key(value: String): String = Normalizer.normalize(clean(value), Normalizer.Form.NFD).replace(marks, "").lowercase(Locale.ROOT)
    private fun valid(value: String): Boolean = value.length <= 1000 && !invalid.containsMatchIn(value) && key(value).let { it.isNotBlank() && it !in generic && it.any(Char::isLetterOrDigit) }

    fun groups(input: List<NameInput>): List<NameGroup> {
        val rows = input.distinctBy { it.id }.filter { !it.artistMissing && valid(it.artist) }
        val out = mutableListOf<NameGroup>()
        fun add(field: NameField, groupKey: String, scope: String, year: String, entries: List<NameInput>) {
            val members = entries.map { NameMember(it.id, if (field == NameField.ARTIST) it.artist else it.album, it.editable) }.sortedBy { it.id }
            val raw = members.map { it.value }.distinct()
            val counts = members.groupingBy { clean(it.value) }.eachCount()
            val options = counts.keys.sortedWith(compareByDescending<String> { counts.getValue(it) }.thenBy { it })
            if (raw.size <= 1 && raw.firstOrNull() == options.firstOrNull()) return
            if (options.isEmpty()) return
            out += NameGroup(field, groupKey, scope, year, members, options)
        }
        rows.groupBy { key(it.artist) }.forEach { (k, entries) -> add(NameField.ARTIST, k, "", "", entries) }
        rows.filter { valid(it.album) }.groupBy { Triple(key(it.artist), key(it.album), it.year) }.forEach { (k, entries) ->
            val scope = entries.groupingBy { clean(it.artist) }.eachCount().entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).first().key
            // Length prefix avoids collisions from names containing separator characters.
            add(NameField.ALBUM, "${k.first.length}:${k.first}${k.second.length}:${k.second}${k.third}", scope, k.third, entries)
        }
        return out.sortedWith(compareBy<NameGroup> { it.field.ordinal }.thenByDescending { it.changes(it.suggested).size }.thenBy { it.key })
    }
}
