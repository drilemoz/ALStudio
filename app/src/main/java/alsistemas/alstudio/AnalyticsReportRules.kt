package alsistemas.alstudio

import java.time.LocalDate

internal enum class AnalyticsReportKind(val label: String) { SUMMARY("Resumo"), DAILY("Por dia"), VIDEOS("Vídeos") }
internal object AnalyticsReportRules {
    fun validVideo(id: String): Boolean = id.matches(Regex("[A-Za-z0-9_-]{11}"))
    // Missing days remain gaps; never substitute zero. Chart uses official daily values.
    fun series(start: LocalDate, end: LocalDate, values: Map<LocalDate, Long?>): List<Long?> {
        val days = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1
        require(days in 1..90)
        return (0 until days.toInt()).map { values[start.plusDays(it.toLong())]?.takeIf { n -> n >= 0 } }
    }
}
