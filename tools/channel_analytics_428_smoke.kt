package alsistemas.alstudio
import java.time.LocalDate
fun main() {
    val start = LocalDate.parse("2026-12-01")
    val end = start.plusDays(6)
    var count = 0
    fun verify(result: Boolean) { check(result); count++ }
    verify(AnalyticsReportRules.series(start,end,emptyMap()) == List<Long?>(7){null})
    verify(AnalyticsReportRules.series(start,end,mapOf(start to 0L, end to 12L)) == listOf(0L,null,null,null,null,null,12L))
    verify(AnalyticsReportRules.series(start,end,mapOf(start to -1L, end.plusDays(1) to 100L)).all { it == null })
    verify(AnalyticsReportRules.series(start,start.plusDays(89), emptyMap()).size == 90)
    verify(runCatching { AnalyticsReportRules.series(start,start.plusDays(90), emptyMap()) }.isFailure)
    verify(runCatching { AnalyticsReportRules.series(start,start.minusDays(1), emptyMap()) }.isFailure)
    verify(AnalyticsReportRules.validVideo("aBcd_123-XY"))
    for (id in listOf("", "a", "aBcd_123-XYZ", "https://foo", "aBcd 123-XY", "aBcd/123-XY")) verify(!AnalyticsReportRules.validVideo(id))
    verify(AnalyticsReportKind.values().size == 3)
    println("OK: $count verificações JVM")
}
