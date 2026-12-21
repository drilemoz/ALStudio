package alsistemas.alstudio

/** Pure review-only decisions. No changes to cues, timings, styles or cloud state. */
internal object SubtitleReviewPlaybackPolicy {
    fun window(cue: SubtitleCue, durationMs: Long, context: Boolean): SubtitleSpeechRange? {
        if (durationMs <= 0L || cue.startMs < 0L || cue.endMs <= cue.startMs || cue.endMs > durationMs) return null
        val extra = if (context) 1_000L else 0L
        return SubtitleSpeechRange((cue.startMs - extra).coerceAtLeast(0L),
            cue.endMs + minOf(extra, durationMs - cue.endMs))
    }

    fun adjacent(cues: List<SubtitleCue>, id: String, direction: Int, durationMs: Long): SubtitleCue? {
        val index = cues.indexOfFirst { it.id == id }
        if (index < 0 || direction !in listOf(-1, 1)) return null
        var next = index + direction
        while (next in cues.indices) {
            if (window(cues[next], durationMs, false) != null) return cues[next]
            next += direction
        }
        return null
    }

    /** Dividing/merging a translated cue invalidates exact pairing; never show unrelated original. */
    fun original(cue: SubtitleCue, originals: List<SubtitleCue>?): String? =
        originals?.firstOrNull { it.id == cue.id && it.startMs == cue.startMs && it.endMs == cue.endMs }?.text

    fun nextSpeed(current: Float): Float = when (current) {
        1f -> .75f
        .75f -> .5f
        else -> 1f
    }
}
