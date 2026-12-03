package alsistemas.uaicortes.music

internal data class SavedTrack(val id: String, val title: String, val artist: String = "", val album: String = "")
internal data class SavedPlaylist(val id: String, val name: String, val tracks: List<SavedTrack> = emptyList())
internal data class PlaybackCheckpoint(val tracks: List<SavedTrack>, val selectedId: String, val position: Long, val shuffle: Boolean, val repeat: Int)

internal object PlaylistRules {
    const val MAX_TRACKS = 10000
    const val MAX_LISTS = 50
    const val FAVORITES = "favorites"
    fun name(raw: String): String = raw.trim().also { require(it.isNotBlank() && it.length <= 80 && it.none(Char::isISOControl)) { "Informe um nome válido de até 80 caracteres." } }
    fun merge(existing: List<SavedTrack>, incoming: List<SavedTrack>): List<SavedTrack> {
        val result = (existing + incoming).filter { PlaybackRules.isLocalId(it.id) }.distinctBy { it.id }
        require(result.size <= MAX_TRACKS) { "Limite de $MAX_TRACKS músicas por lista." }
        return result
    }
    fun toggle(existing: List<SavedTrack>, track: SavedTrack): List<SavedTrack> =
        if (existing.any { it.id == track.id }) existing.filterNot { it.id == track.id } else merge(existing,listOf(track))
    fun restore(saved: PlaybackCheckpoint, allowed: (String) -> Boolean): PlaybackCheckpoint {
        val tracks = saved.tracks.filter { PlaybackRules.isLocalId(it.id) && allowed(it.id) }.distinctBy { it.id }.take(MAX_TRACKS)
        val selected = saved.selectedId.takeIf { id -> tracks.any { it.id == id } }
        return saved.copy(tracks=tracks, selectedId=selected ?: tracks.firstOrNull()?.id.orEmpty(),
            position=if(selected==null) 0 else saved.position.coerceAtLeast(0), repeat=saved.repeat.takeIf { it in 0..2 } ?: 0)
    }
    fun availableName(raw: String, lists: List<SavedPlaylist>, except: String? = null): String = name(raw).also { n ->
        require(!n.equals("Favoritos",true) && lists.none { it.id != except && it.name.equals(n,true) }) { "Já existe uma lista com esse nome." }
    }
}
