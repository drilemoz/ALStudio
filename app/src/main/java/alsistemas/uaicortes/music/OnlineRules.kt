package alsistemas.uaicortes.music

import java.text.Normalizer
import java.util.Locale

/** Search terms only; no guessed metadata is ever written. */
object OnlineRules {
    fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()
    private fun quoted(value: String) = "\"" + value.take(250).replace("\\", "\\\\").replace("\"", "\\\"") + "\""
    fun query(original: String, title: String, artist: String, titleMissing: Boolean, artistMissing: Boolean): String {
        val filename = original.substringBeforeLast('.').replace('_', ' ')
            .replace(Regex("(?i)\\b\\d{2,4}\\s*kbps\\b"), " ").replace(Regex("\\s+"), " ").trim()
        val pieces = filename.split(Regex("\\s+-\\s+"), limit = 2)
        val t = if (!titleMissing && title.isNotBlank()) title else if (pieces.size == 2) pieces[1] else filename
        val a = if (!artistMissing && artist.isNotBlank()) artist else if (pieces.size == 2) pieces[0] else ""
        require(normalize(t).isNotBlank()) { "Nome sem termos pesquisáveis" }
        if (titleMissing && pieces.size != 2 && a.isBlank()) {
            // Filename may contain both artist and song; search each token in either field.
            return normalize(t).split(' ').filter { it.isNotBlank() }.take(14).joinToString(" AND ") { "(recording:${quoted(it)} OR artist:${quoted(it)})" }
        }
        return "recording:${quoted(t)}" + if (a.isNotBlank()) " AND artist:${quoted(a)}" else ""
    }
    fun validId(value: String) = value.matches(Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"))
    fun year(date: String) = date.take(4).takeIf { it.matches(Regex("[0-9]{4}")) && it != "0000" }.orEmpty()
    fun track(number: String) = number.takeIf { it.matches(Regex("[0-9]{1,6}")) && (it.toIntOrNull() ?: 0) > 0 }.orEmpty()
    fun suggested(candidate: OnlineCandidate, old: TagPatch, missingOnly: Boolean): TagPatch {
        fun field(new: String, previous: String) = new.takeIf { it.isNotBlank() && it != previous && (!missingOnly || previous.isBlank()) }.orEmpty()
        val editionCompatible = !missingOnly || old.album.isBlank() || normalize(candidate.album) == normalize(old.album)
        return TagPatch(field(candidate.title, old.title), field(candidate.artist, old.artist), field(candidate.album, old.album), if (editionCompatible) field(candidate.year, old.year) else "", "", if (editionCompatible) field(candidate.track, old.track) else "")
    }
}
data class OnlineCandidate(val recordingId: String, val releaseId: String, val title: String, val artist: String, val album: String, val year: String, val track: String, val score: Int, val duration: Long, val source: String = AcousticRules.TEXT, val releaseType: String = "") {
    val key get() = "$recordingId/$releaseId/$track"
}

/** Bulk review is opt-in and only when existing title/artist/album agree with a single edition. */
fun conservativeMatch(candidates: List<OnlineCandidate>, title: String, artist: String, album: String, duration: Long): OnlineCandidate? {
    if (listOf(title,artist,album).any { it.isBlank() } || duration <= 0) return null
    val n = OnlineRules::normalize
    return candidates.filter { it.source == AcousticRules.TEXT && it.score >= 90 && it.duration > 0 && kotlin.math.abs(it.duration-duration) <= 3000 && n(it.title)==n(title) && n(it.artist)==n(artist) && n(it.album)==n(album) && it.releaseId.isNotEmpty() }.singleOrNull()
}
