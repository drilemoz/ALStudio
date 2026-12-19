package alsistemas.alstudio

/** End-aligned overlay; never extends or trims the original video. */
internal object EndingLaughPolicy {
    const val DEFAULT_MS = 3000L
    data class Window(val startMs: Long, val durationMs: Long)
    fun window(projectMs: Long, sourceMs: Long, desiredMs: Long): Window? {
        val max = minOf(projectMs, sourceMs)
        if (max < AudioTrackTiming.MIN_TRIM_MS || desiredMs < AudioTrackTiming.MIN_TRIM_MS) return null
        val length = minOf(max, desiredMs)
        return Window(projectMs - length, length)
    }
    fun attach(project: VideoProject, uri: String, name: String, sourceMs: Long,
               desiredMs: Long, volume: Float): VideoProject? {
        if (uri.isBlank() || !volume.isFinite() || volume !in 0f..1f) return null
        val placement = window(project.durationMs, sourceMs, desiredMs) ?: return null
        val title = "Risada: " + name.take(120)
        // Repeated confirmation of the same effect must not stack identical copies.
        if (project.audioTracks.any { it.uri == uri && it.title == title &&
                it.clipId == null && it.sourceStartMs == 0L && it.startMs == placement.startMs &&
                it.durationMs == placement.durationMs && it.volume == volume }) return project
        val track = AudioTrack(uri, title, startMs = placement.startMs,
            durationMs = placement.durationMs, volume = volume, sourceStartMs = 0L)
        return project.copy(audioTracks = project.audioTracks + track)
    }
}
