package alsistemas.alstudio

import java.math.BigDecimal
import java.math.RoundingMode

/** Only independently supplied, exact cumulative counters enter this calculator. */
internal data class StatsHistoryPoint(val recordedAt: Long, val value: Long?)
internal data class StatsHistoryChange(val previous: StatsHistoryPoint, val current: StatsHistoryPoint,
    val difference: Long, val percent: BigDecimal?)

internal object StatisticsHistoryRules {
    fun inWindow(recordedAt: Long, now: Long, days: Int?): Boolean {
        require(days == null || days in 1..90)
        return recordedAt > 0 && recordedAt <= now && (days == null || recordedAt >= now - days * 86_400_000L)
    }

    fun compare(points: List<StatsHistoryPoint>): StatsHistoryChange? {
        // Ignore missing values, collapse identical duplicates; reject ambiguous timestamps.
        val valid = points.filter { it.recordedAt > 0 && it.value != null && it.value >= 0 }
            .groupBy { it.recordedAt }.toSortedMap().values
        val last = valid.toList().takeLast(2)
        if (last.size != 2 || last.any { group -> group.map { it.value }.distinct().size != 1 }) return null
        val previous = last.first().first(); val current = last.last().first()
        val before = previous.value!!; val after = current.value!!
        val delta = after - before // both are non-negative Longs
        val percent = if (before == 0L) null else BigDecimal.valueOf(delta).multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(before), 2, RoundingMode.HALF_UP)
        return StatsHistoryChange(previous, current, delta, percent)
    }
}
