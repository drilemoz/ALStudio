package alsistemas.uaicortes.music

import java.util.Locale

internal enum class SmartKind(val label: String, val hint: String = "") {
    ARTIST("Artista", "Nome exato do artista"), GENRE("Gênero", "Nome exato do gênero"),
    DECADE("Década", "Ex.: 1990"), FORMAT("Formato", "Ex.: FLAC, MP3, M4A"),
    FAVORITES("Favoritas"), RECENT("Novidades no índice (30 dias)"),
    LOSSLESS("Codec sem perdas / PCM"), BITRATE("Bitrate mínimo informado", "Ex.: 320 (kbps)");
    val technical get() = this == LOSSLESS || this == BITRATE
}
internal data class SmartPlaylist(val id: String, val name: String, val kind: SmartKind, val value: String = "")
internal data class SmartTrack(val track: SavedTrack, val filename: String, val year: String, val genre: String,
    val artistMissing: Boolean, val firstSeen: Long)
internal object SmartPlaylistRules {
    const val MAX_LISTS = 50
    const val RECENT_MS = 30L * 24 * 60 * 60 * 1000
    private fun normalized(value: String) = value.trim().lowercase(Locale.ROOT)
    fun validate(rule: SmartPlaylist): SmartPlaylist {
        require(rule.id.isNotBlank() && rule.id.length <= 80)
        val name = PlaylistRules.name(rule.name)
        val value = rule.value.trim()
        require(value.length <= 200 && value.none(Char::isISOControl)) { "Filtro inválido." }
        when(rule.kind) {
            SmartKind.ARTIST, SmartKind.GENRE -> require(value.isNotBlank()) { "Informe o nome." }
            SmartKind.DECADE -> require(value.toIntOrNull()?.let { it in 1000..9990 && it % 10 == 0 } == true) { "Informe uma década, como 1990." }
            SmartKind.FORMAT -> require(value.removePrefix(".").matches(Regex("[A-Za-z0-9]{1,12}"))) { "Informe uma extensão válida." }
            SmartKind.BITRATE -> require(value.toIntOrNull()?.let { it in 1..100000 } == true) { "Informe um bitrate em kbps." }
            else -> require(value.isEmpty()) { "Este filtro não usa valor." }
        }
        return rule.copy(name=name,value=value)
    }
    fun validateAll(rules: List<SmartPlaylist>): List<SmartPlaylist> {
        require(rules.size <= MAX_LISTS) { "Limite de $MAX_LISTS listas inteligentes." }
        val valid=rules.map(::validate)
        require(valid.map { it.id }.distinct().size == valid.size && valid.map { normalized(it.name) }.distinct().size == valid.size) { "Já existe uma lista inteligente com esse nome." }
        return valid
    }
    // Existing rows from older versions are a baseline (0 = unknown), not newly added songs.
    fun firstSeen(previous: Long?, hasBaseline: Boolean, now: Long): Long = previous ?: if(hasBaseline) now.coerceAtLeast(0) else 0L
    fun select(rule: SmartPlaylist, rows: List<SmartTrack>, favorites: Set<String>, profiles: Map<String, AudioProfile?>, now: Long): List<SavedTrack> {
        val value=normalized(rule.value)
        return rows.asSequence().filter { row ->
            val track=row.track
            PlaybackRules.isLocalId(track.id) && when(rule.kind) {
                SmartKind.ARTIST -> !row.artistMissing && normalized(track.artist)==value && value.isNotBlank()
                SmartKind.GENRE -> normalized(row.genre)==value && value.isNotBlank()
                SmartKind.DECADE -> row.year.trim().toIntOrNull()?.let { it in 1000..9999 && it/10*10==value.toIntOrNull() } == true
                SmartKind.FORMAT -> normalized(row.filename.substringAfterLast('.', ""))==value.removePrefix(".") && value.isNotBlank()
                SmartKind.FAVORITES -> track.id in favorites
                SmartKind.RECENT -> row.firstSeen > 0 && row.firstSeen <= now && now-row.firstSeen <= RECENT_MS
                SmartKind.LOSSLESS -> profiles[track.id]?.lossless == true
                SmartKind.BITRATE -> profiles[track.id]?.bitrate?.let { b -> value.toLongOrNull()?.let { b.toLong() >= it*1000L } } == true
            }
        }.map { it.track }.distinctBy { it.id }.toList()
    }
}
