package alsistemas.uaicortes

/** Ajusta o volume salvo dos vídeos atingidos pela fala. Nunca modifica a fonte de mídia. */
internal object GeneratedVoiceMix {
    const val ORIGINAL_GAIN_LIMIT = .10f

    fun useOriginal(project: VideoProject, cue: SubtitleCue): VideoProject {
        val removed = project.audioTracks.filter { it.kind == VoiceIaPolicy.KIND && it.subtitleId == cue.id }
        var start = 0L
        val clips = project.clips.map { clip ->
            val end = start + clip.durationMs
            val affected = removed.any { it.startMs < end && it.startMs + it.durationMs > start } ||
                (cue.startMs < end && cue.endMs > start && project.audioTracks.any {
                    it.kind == VoiceIaPolicy.KIND && it.startMs < end && it.startMs + it.durationMs > start
                })
            start = end
            // Older projects only stored the 10% mix. A manual volume change takes precedence.
            if (affected && !clip.isImage && clip.volume == ORIGINAL_GAIN_LIMIT && clip.preDubVolume == null)
                clip.copy(preDubVolume = 1f) else clip
        }
        val remaining = project.audioTracks - removed.toSet()
        start = 0L
        val restored = clips.map { clip ->
            val end = start + clip.durationMs
            val stillDubbed = remaining.any { it.kind == VoiceIaPolicy.KIND && it.startMs < end &&
                it.startMs + it.durationMs > start }
            start = end
            if (!stillDubbed && clip.preDubVolume != null)
                clip.copy(volume = baseVolume(clip), preDubVolume = null) else clip
        }
        return project.copy(clips = restored, audioTracks = remaining,
            originalVoiceCues = project.originalVoiceCues + cue.id)
    }

    fun baseVolume(clip: Clip) = if (clip.volume == ORIGINAL_GAIN_LIMIT) clip.preDubVolume ?: clip.volume else clip.volume

    fun lowerOriginal(clips: List<Clip>, voiceStartMs: Long, voiceDurationMs: Long): List<Clip> {
        if (voiceStartMs < 0L || voiceDurationMs <= 0L) return clips
        val voiceEndMs = voiceStartMs + voiceDurationMs
        var cursorMs = 0L
        return clips.map { clip ->
            val start = cursorMs
            cursorMs += clip.durationMs
            if (!clip.isImage && voiceStartMs < cursorMs && voiceEndMs > start &&
                clip.volume > ORIGINAL_GAIN_LIMIT) clip.copy(volume = ORIGINAL_GAIN_LIMIT, preDubVolume = clip.volume)
            else clip
        }
    }
}
