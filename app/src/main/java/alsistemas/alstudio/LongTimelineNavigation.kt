package alsistemas.alstudio

import kotlin.math.roundToInt

internal object LongTimelineNavigation {
    fun starts(durations: List<Long>): List<Long> {
        var elapsed = 0L
        return durations.map { duration -> elapsed.also { elapsed += duration.coerceAtLeast(1L) } }
    }
    fun previous(durations: List<Long>, position: Long): Long =
        starts(durations).lastOrNull { it < position } ?: 0L
    fun next(durations: List<Long>, position: Long): Long =
        starts(durations).firstOrNull { it > position } ?: durations.sumOf { it.coerceAtLeast(1L) }
    fun centerOffset(position: Long, total: Long, zoom: Int, maxScroll: Int): Int {
        if (zoom <= 1 || maxScroll <= 0 || total <= 0) return 0
        val viewport = maxScroll.toDouble() / (zoom - 1)
        return (position.coerceIn(0L, total).toDouble() / total * (maxScroll + viewport) - viewport / 2)
            .coerceIn(0.0, maxScroll.toDouble()).roundToInt()
    }
}
