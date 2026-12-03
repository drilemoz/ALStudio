package alsistemas.uaicortes.music

import java.security.MessageDigest
import java.util.Locale

internal data class CoverAlbumKey(val artist: String, val album: String, val year: String)
internal data class CoverTrack(val id: String, val artist: String, val album: String, val year: String,
    val artistMissing: Boolean, val editable: Boolean, val indexedCover: Boolean?)
internal enum class CoverState { MISSING, IMAGE, UNVERIFIED }
internal data class CoverReading(val state: CoverState, val hash: String = "")
internal data class CoverMember(val track: CoverTrack, val reading: CoverReading)
internal data class CoverVariant(val hash: String, val members: List<CoverMember>)
internal data class CoverAlbum(val key: CoverAlbumKey, val members: List<CoverMember>, val shared: Boolean) {
    val variants = members.filter { it.reading.state == CoverState.IMAGE }.groupBy { it.reading.hash }
        .map { (hash, rows) -> CoverVariant(hash, rows) }.sortedWith(compareByDescending<CoverVariant> { it.members.size }.thenBy { it.hash })
    val missing = members.count { it.reading.state == CoverState.MISSING }
    val unverified = members.count { it.reading.state == CoverState.UNVERIFIED }
    val inconsistent = variants.size > 1
    fun targets(hash: String, replaceDifferent: Boolean): List<CoverMember> {
        require(variants.any { it.hash == hash }) { "Capa fora do álbum" }
        return members.filter { it.track.editable && (it.reading.state == CoverState.MISSING ||
            (replaceDifferent && it.reading.state == CoverState.IMAGE && it.reading.hash != hash)) }
    }
}
internal object AlbumCoverRules {
    private val generic = setOf("unknown", "unknown artist", "unknown album", "desconhecido", "artista desconhecido", "album desconhecido", "sem artista", "sem album", "untitled", "various artists", "varios artistas")
    private fun valid(text: String) = text.isNotBlank() && text.length <= 1000 && text.none { it.isISOControl() } && NormalizationRules.key(text) !in generic && text.any(Char::isLetterOrDigit)
    // Keep artist/album spelling exact; never infer identity across different years or compilations.
    fun key(track: CoverTrack): CoverAlbumKey? = if (track.artistMissing || !valid(track.artist) || !valid(track.album)) null
        else CoverAlbumKey(track.artist, track.album, track.year)
    fun hash(data: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(Locale.ROOT, it.toInt() and 255) }
    fun report(tracks: List<CoverTrack>, readings: Map<String, CoverReading>): List<CoverAlbum> {
        val groups = tracks.distinctBy { it.id }.mapNotNull { track -> key(track)?.let { it to CoverMember(track, readings[track.id] ?: CoverReading(CoverState.UNVERIFIED)) } }.groupBy({it.first}, {it.second})
        val shared = mutableMapOf<String, MutableSet<CoverAlbumKey>>()
        groups.forEach { (key, members) -> members.filter { it.reading.state == CoverState.IMAGE }.forEach { shared.getOrPut(it.reading.hash) { mutableSetOf() }.add(key) } }
        return groups.map { (key, members) -> CoverAlbum(key, members, members.any { it.reading.state == CoverState.IMAGE && (shared[it.reading.hash]?.size ?: 0) > 1 }) }
            .sortedWith(compareByDescending<CoverAlbum> { it.missing > 0 || it.inconsistent || it.shared || it.unverified > 0 }.thenBy { it.key.artist.lowercase(Locale.ROOT) }.thenBy { it.key.album.lowercase(Locale.ROOT) }.thenBy { it.key.year })
    }
}
