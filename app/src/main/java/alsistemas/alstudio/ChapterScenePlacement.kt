package alsistemas.alstudio

/** Planejamento temporal local, sem inferir o conteúdo das imagens ou modificar os WAVs. */
internal object ChapterScenePlacement {
    const val GAP_MS = 500L
    data class Range(val start: Long, val end: Long)
    data class Placement(val start: Long, val end: Long, val firstScene: Int, val lastScene: Int)
    data class Plan(val placements: List<Placement>, val aligned: Boolean)

    fun plan(windows: List<Long>, durations: List<Long>, cursor: Long, occupied: List<Range>,
        preferScenes: Boolean): Plan? {
        if (windows.isEmpty() || windows.any { it <= 0 } || durations.isEmpty() ||
            durations.any { it < 250 } || cursor < 0) return null
        var total = 0L
        val ends = windows.map { if (it > Long.MAX_VALUE - total) return null; total += it; total }
        if (cursor >= total) return null
        val blocked = occupied.mapNotNull { r ->
            val start = r.start.coerceIn(0, total); val end = r.end.coerceIn(0, total)
            if (end > start) Range(start, end) else null
        }.sortedBy { it.start }
        val free = mutableListOf<Range>()
        var open = cursor
        for (r in blocked) {
            if (r.end <= open) continue
            if (r.start > open) free += Range(open, r.start)
            open = maxOf(open, r.end)
        }
        if (open < total) free += Range(open, total)
        val boundaries = listOf(0L) + ends.dropLast(1)
        fun place(align: Boolean): List<Placement>? {
            var next = cursor
            val result = mutableListOf<Placement>()
            for ((index, duration) in durations.withIndex()) {
                var selected: Long? = null
                for (r in free) {
                    val earliest = maxOf(next, r.start)
                    if (earliest >= r.end || duration > r.end - earliest) continue
                    val start = if (align) boundaries.firstOrNull { it >= earliest && it <= r.end - duration }
                        ?: earliest else earliest
                    selected = start
                    break
                }
                val start = selected ?: return null
                val end = start + duration
                result += Placement(start, end, ends.indexOfFirst { it > start } + 1,
                    ends.indexOfFirst { it >= end } + 1)
                if (index != durations.lastIndex) {
                    if (total - end < GAP_MS) return null
                    next = end + GAP_MS
                }
            }
            return result
        }
        if (preferScenes) place(true)?.let { return Plan(it, true) }
        return place(false)?.let { Plan(it, false) }
    }
}
