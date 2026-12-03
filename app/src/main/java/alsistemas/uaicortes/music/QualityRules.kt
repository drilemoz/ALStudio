package alsistemas.uaicortes.music

/** A quality report describes the saved index, never the audio quality or factual accuracy of tags. */
internal enum class QualityIssue(val label: String) {
    TITLE("Sem título"), ARTIST("Sem artista"), ALBUM("Sem álbum"), COVER("Sem capa"),
    YEAR("Sem ano"), GENRE("Sem gênero"), TRACK("Faixa ausente ou inválida"),
    NAME("Nome fora do padrão"), FOLDER("Pasta fora do padrão"),
    COVER_UNKNOWN("Capa não verificada"), FOLDER_UNKNOWN("Pasta não verificável"),
    PLACEHOLDER("Tags genéricas"), TEXT_FORMAT("Espaços ou caracteres incomuns"),
    TRACK_FORMAT("Numeração inconsistente"), POSSIBLE_DUPLICATE("Possíveis duplicatas pelo índice");
    companion object {
        val essentials = listOf(TITLE, ARTIST, ALBUM, COVER)
        val optional = listOf(YEAR, GENRE, TRACK)
        val organization = listOf(NAME, FOLDER)
        val consistency = listOf(PLACEHOLDER, TEXT_FORMAT, TRACK_FORMAT)
        const val REVIEW = "Essenciais ausentes"
        const val TAG_REVIEW = "Tags para revisar"
        const val PRIORITY = "Pendências prioritárias"
        val priorityIssues = essentials + consistency
        val tagIssues = listOf(TITLE, ARTIST, ALBUM) + optional + consistency
        fun matches(row: Set<QualityIssue>, label: String): Boolean = when (label) {
            REVIEW -> essentials.any { it in row }
            TAG_REVIEW -> tagIssues.any { it in row }
            PRIORITY -> priorityIssues.any { it in row }
            else -> filter(label)?.let { it in row } == true
        }
        fun filter(label: String): QualityIssue? = entries.firstOrNull { it.label == label }
        fun isFilter(label: String) = label == REVIEW || label == TAG_REVIEW || label == PRIORITY || filter(label) != null
    }
}
internal data class QualityInput(
    val id: String, val titleMissing: Boolean, val artistMissing: Boolean, val album: String,
    val year: String, val genre: String, val track: String, val cover: Boolean?,
    val nameMatches: Boolean?, val folderMatches: Boolean?,
    val title: String = "", val artist: String = "", val duration: Long = 0L
)
internal data class QualityReport(val issues: Map<String, Set<QualityIssue>>, val assessed: Int, val present: Int) {
    val total get() = issues.size
    val percent: Int? get() = if (assessed == 0) null else ((present * 100L + assessed / 2) / assessed).toInt()
    private val counts = QualityIssue.entries.associateWith { issue -> issues.values.count { issue in it } }
    fun count(issue: QualityIssue) = counts.getValue(issue)
    val reviewCount = issues.values.count { QualityIssue.matches(it, QualityIssue.REVIEW) }
    val tagReviewCount = issues.values.count { QualityIssue.matches(it, QualityIssue.TAG_REVIEW) }
    val priorityCount = issues.values.count { row -> QualityIssue.matches(row, QualityIssue.PRIORITY) }
    val unverifiedCovers get() = count(QualityIssue.COVER_UNKNOWN)
    fun matches(id: String, filter: String): Boolean = issues[id]?.let { QualityIssue.matches(it, filter) } == true
    fun ids(filter: String): Set<String> = issues.keys.filterTo(linkedSetOf()) { matches(it, filter) }
    fun labels(id: String): List<String> = issues[id].orEmpty().map { it.label }

}
internal object QualityRules {
    private val placeholders = setOf("unknown", "unknown artist", "unknown album", "unknown title", "untitled", "desconhecido", "artista desconhecido", "album desconhecido", "sem titulo", "sem artista", "sem album")
    private val whitespace = Regex("[\\p{Cntrl}]| {2,}")
    private val trackSyntax = Regex("[0-9]+(?:/[0-9]+)?")
    private fun unusualText(s: String) = s.isNotBlank() && (s != s.trim() || whitespace.containsMatchIn(s))
    private fun suspiciousTrack(s: String): Boolean {
        if (s.isBlank() || Rules.track(s).isBlank()) return false // already counted as missing/invalid
        if (!trackSyntax.matches(s.trim())) return true
        if ('/' !in s) return false
        val total = s.substringAfter('/').trim().toIntOrNull() ?: return true
        return total <= 0 || s.substringBefore('/').trim().toInt() > total
    }
    /** Index-only candidates: same normalized artist/title and durations within two seconds.
     * Adjacent sorted entries suffice to find every member with a close neighbour, without expanding overlapping groups. */
    private fun possibleDuplicates(rows: Collection<QualityInput>): Set<String> {
        val result = hashSetOf<String>()
        rows.asSequence().filter { !it.titleMissing && !it.artistMissing && it.duration > 0 }
            .map { Triple(it, DuplicateRules.normalized(it.artist), DuplicateRules.normalized(it.title)) }
            .filter { (_, artist, title) -> artist.isNotBlank() && title.isNotBlank() && artist !in placeholders && title !in placeholders }
            .groupBy { it.second to it.third }.values.forEach { entries ->
                val sorted = entries.sortedBy { it.first.duration }
                for (i in 1 until sorted.size) {
                    val a = sorted[i-1].first; val b = sorted[i].first
                    if (b.duration - a.duration <= 2000L) { result.add(a.id); result.add(b.id) }
                }
            }
        return result
    }
    fun report(input: List<QualityInput>): QualityReport {
        val rows = input.associateBy { it.id }
        val possible = possibleDuplicates(rows.values)
        val issues = rows.mapValues { (_, song) -> buildSet {
            if (song.titleMissing) add(QualityIssue.TITLE)
            if (song.artistMissing) add(QualityIssue.ARTIST)
            if (song.album.isBlank()) add(QualityIssue.ALBUM)
            if (song.cover == false) add(QualityIssue.COVER)
            if (song.cover == null) add(QualityIssue.COVER_UNKNOWN)
            if (song.year.isBlank()) add(QualityIssue.YEAR)
            if (song.genre.isBlank()) add(QualityIssue.GENRE)
            if (Rules.track(song.track).isBlank()) add(QualityIssue.TRACK)
            if (song.nameMatches == false) add(QualityIssue.NAME)
            if (song.folderMatches == false) add(QualityIssue.FOLDER)
            if (song.folderMatches == null) add(QualityIssue.FOLDER_UNKNOWN)
            val textTags = listOf(if (song.titleMissing) "" else song.title, if (song.artistMissing) "" else song.artist, song.album, song.genre)
            if (textTags.any { DuplicateRules.normalized(it) in placeholders }) add(QualityIssue.PLACEHOLDER)
            if (textTags.any(::unusualText)) add(QualityIssue.TEXT_FORMAT)
            if (suspiciousTrack(song.track)) add(QualityIssue.TRACK_FORMAT)
            if (song.id in possible) add(QualityIssue.POSSIBLE_DUPLICATE)
        } }
        val assessed = rows.size * 3 + rows.values.count { it.cover != null }
        val missing = issues.values.sumOf { row -> QualityIssue.essentials.count { it in row } }
        return QualityReport(issues, assessed, assessed - missing)
    }
    /** Only for document IDs from ExternalStorageProvider; never guess paths for other providers. */
    fun relativeFolders(root: String, document: String): List<String>? {
        if (!documentWithinRoot(root, document)) return null
        val prefix = if (root.endsWith(':')) root else "$root/"
        val relative = document.removePrefix(prefix).split('/')
        if (relative.any { it.isBlank() || it == "." || it == ".." }) return null
        return relative.dropLast(1)
    }
}
