package alsistemas.alstudio

/** Diagnóstico de metadados; não abre mídia nem promete que os arquivos sejam reproduzíveis. */
internal object NarrationPreflight {
    data class Track(val startMs: Long, val durationMs: Long, val volume: Float, val hasUri: Boolean)
    data class Result(val totalMs: Long, val activeCount: Int, val inactiveCount: Int,
        val clippedCount: Int, val coveredMs: Long) {
        val coveragePercent: Int get() = if (totalMs <= 0L) 0 else (coveredMs.toDouble() / totalMs * 100).toInt().coerceIn(0, 100)
    }

    fun inspect(durationMs: Long, declaredCount: Int, resolved: List<Track>): Result {
        val total = durationMs.coerceAtLeast(0L)
        var clipped = 0
        val windows = resolved.mapNotNull { track ->
            if (!track.hasUri || !track.volume.isFinite() || track.volume <= 0f || track.startMs < 0L ||
                track.startMs >= total || track.durationMs <= 0L) return@mapNotNull null
            val available = total - track.startMs
            if (track.durationMs > available) clipped++
            track.startMs to (track.startMs + minOf(track.durationMs, available))
        }.sortedBy { it.first }
        var coverage = 0L
        var end = 0L
        for ((start, stop) in windows) {
            if (stop > end) {
                coverage += stop - maxOf(start, end)
                end = stop
            }
        }
        return Result(total, windows.size, (maxOf(declaredCount, resolved.size) - windows.size).coerceAtLeast(0), clipped, coverage)
    }
}
