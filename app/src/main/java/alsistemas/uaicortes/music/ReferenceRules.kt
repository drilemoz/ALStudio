package alsistemas.uaicortes.music

/** Apply a verified relocation once, never infer identity from a name or an online match. */
internal object ReferenceRules {
    fun tracks(tracks: List<SavedTrack>, source: String, target: String,
        key: (String) -> String = { it }): List<SavedTrack> {
        require(PlaybackRules.isLocalId(source) && PlaybackRules.isLocalId(target))
        val from = key(source)
        if (source == target || tracks.none { key(it.id) == from }) return tracks
        val to = key(target)
        val seen = hashSetOf<String>()
        return tracks.mapNotNull { track ->
            val next = if (key(track.id) == from || key(track.id) == to) track.copy(id = target) else track
            // Only collapse duplicates of the relocated document, not unrelated entries.
            if (key(next.id) == to && !seen.add(to)) null else next
        }
    }
    fun playlists(lists: List<SavedPlaylist>, source: String, target: String,
        key: (String) -> String = { it }): List<SavedPlaylist> = lists.map { list ->
        list.copy(tracks = tracks(list.tracks, source, target, key))
    }
    fun checkpoint(saved: PlaybackCheckpoint, source: String, target: String,
        key: (String) -> String = { it }): PlaybackCheckpoint {
        val next = tracks(saved.tracks, source, target, key)
        if (next == saved.tracks) return saved
        val selected = if (saved.selectedId.isNotEmpty() && key(saved.selectedId) == key(source)) target else saved.selectedId
        // The destination may already have existed as a reference with another SAF grant.
        val selectedId = next.firstOrNull { it.id == selected }?.id
            ?: next.firstOrNull { key(it.id) == key(selected) }?.id ?: selected
        return saved.copy(tracks = next, selectedId = selectedId)
    }
}
