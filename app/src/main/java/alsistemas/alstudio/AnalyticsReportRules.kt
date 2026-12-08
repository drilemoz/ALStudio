package alsistemas.alstudio

import java.time.LocalDate

internal enum class AnalyticsReportKind(val label: String) { SUMMARY("Resumo"), DAILY("Por dia"), VIDEOS("Vídeos") }
internal data class AnalyticsDateRange(val start: LocalDate, val end: LocalDate)
internal object AnalyticsReportRules {
    const val DEFAULT_DAYS = 90
    fun preset(days: Int, lastDay: LocalDate): AnalyticsDateRange {
        require(days in listOf(7, 28, DEFAULT_DAYS))
        return AnalyticsDateRange(lastDay.minusDays(days.toLong() - 1), lastDay)
    }
    fun validRange(start: LocalDate, end: LocalDate, lastDay: LocalDate): Boolean =
        end <= lastDay && java.time.temporal.ChronoUnit.DAYS.between(start, end) in 0..89
    fun lastAvailable(dates: List<LocalDate>): LocalDate? = dates.maxOrNull()
    fun hours(minutes: Long?): String = minutes?.let {
        java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 1 }.format(it / 60.0)
    } ?: "—"
    fun balance(gained: Long?, lost: Long?): Long? = if (gained != null && lost != null) gained - lost else null

    fun validVideo(id: String): Boolean = id.matches(Regex("[A-Za-z0-9_-]{11}"))
    // Missing days remain gaps; never substitute zero. Chart uses official daily values.
    fun series(start: LocalDate, end: LocalDate, values: Map<LocalDate, Long?>): List<Long?> {
        val days = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1
        require(days in 1..90)
        return (0 until days.toInt()).map { values[start.plusDays(it.toLong())]?.takeIf { n -> n >= 0 } }
    }
}
