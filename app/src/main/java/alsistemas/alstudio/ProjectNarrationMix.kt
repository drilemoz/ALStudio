package alsistemas.alstudio

/** Mesmo envelope para a prévia do editor, escuta de mixagem e exportação. */
internal class ProjectNarrationMix(project: VideoProject) {
    private val duration = project.durationMs
    private val percent = project.narrationDuckingPercent.coerceIn(0, 100)
    private val tracks = ClipAudioBindings.resolved(project).filter {
        ExportAudioPolicy.audible(it.volume) && it.durationMs > 0L && it.startMs >= 0L
    }
    private fun windows(filter: (AudioTrack) -> Boolean) = NarrationDucking.windows(
        tracks.filter(filter).map { NarrationDucking.Window(it.startMs,
            it.startMs + it.durationMs.coerceAtMost(Long.MAX_VALUE - it.startMs)) }, duration)
    private val narration = if (percent == 100) emptyList() else windows { it.narration }
    private val dubbing = windows { it.kind == VoiceIaPolicy.KIND }

    fun active(clip: Clip, start: Long): Boolean {
        val end = start + clip.durationMs
        fun intersects(windows: List<NarrationDucking.Window>) = windows.any {
            it.start - NarrationDucking.ATTACK_MS < end &&
                it.end > start - NarrationDucking.RELEASE_MS
        }
        return intersects(narration) || (clip.preDubVolume != null && intersects(dubbing))
    }

    fun gain(base: Float, legacyDub: Boolean, time: Long): Float = NarrationDucking.gain(base,
        NarrationDucking.strength(narration, time),
        if (legacyDub) NarrationDucking.strength(dubbing, time) else 0f,
        percent, GeneratedVoiceMix.ORIGINAL_GAIN_LIMIT)
}
