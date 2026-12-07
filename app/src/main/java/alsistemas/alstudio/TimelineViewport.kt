package alsistemas.alstudio

/** Janela em blocos de uma tela, com uma tela extra em cada lado. */
internal object TimelineViewport {
    fun window(offsetPx: Int, viewportPx: Float, stripPx: Float, durationMs: Long): LongRange {
        val total = durationMs.coerceAtLeast(0L)
        val page = viewportPx.toDouble().coerceAtLeast(1.0)
        val strip = stripPx.toDouble().coerceAtLeast(1.0)
        val bucket = kotlin.math.floor(offsetPx.coerceAtLeast(0) / page)
        fun time(px: Double) = (px.coerceIn(0.0, strip) / strip * total).toLong()
        return time((bucket - 1) * page)..time((bucket + 3) * page)
    }
    fun intersects(start: Long, duration: Long, window: LongRange): Boolean =
        start <= window.last && start + duration.coerceAtLeast(0L) >= window.first
}
