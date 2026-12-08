package alsistemas.alstudio

fun main() {
    var count = 0
    fun verify(value: Boolean) { check(value); count++ }
    val now = 2_000_000_000_000L
    val day = 86_400_000L
    fun row(age: Long, audience: Long?, source: String = "manual", account: String = "a", platform: StatsPlatform = StatsPlatform.YOUTUBE) =
        StatsSnapshot(platform, now - age * day, audience, null, account, source)
    val all = listOf(row(2, 200), row(4, 100), row(8, 25), row(1, 999, "capture"), row(1, 1000, account="b"),
        row(1, 500, platform=StatsPlatform.FACEBOOK), row(-1, 500), row(0, null))
    val rows = ChannelReportRules.points(all, "a", StatsPlatform.YOUTUBE, now, 7)
    verify(rows.size == 3)
    verify(rows.map { it.audience } == listOf(100L, 200L, null))
    verify(ChannelReportRules.points(all, "a", StatsPlatform.YOUTUBE, now, 28).size == 4)
    verify(ChannelReportRules.points(all, "b", StatsPlatform.YOUTUBE, now, 7).single().audience == 1000L)
    verify(ChannelReportRules.points(all, "a", StatsPlatform.FACEBOOK, now, 7).single().audience == 500L)
    val points = rows.map { StatsHistoryPoint(it.recordedAt, it.audience) }
    verify(StatisticsHistoryRules.compare(points)?.difference == 100L)
    verify(StatisticsHistoryRules.compare(points)?.percent?.toPlainString() == "100.00")
    verify(ChannelReportRules.latest(points)?.value == 200L)
    verify(ChannelReportRules.latest(points + StatsHistoryPoint(now - 2*day, 201)) == null)
    verify(ChannelReportRules.latest(points + StatsHistoryPoint(now - 2*day, 200))?.value == 200L)
    verify(ChannelReportRules.latest(emptyList()) == null)
    verify(ChannelReportRules.remaining(200, 300) == 100L)
    verify(ChannelReportRules.remaining(300, 200) == 0L)
    verify(ChannelReportRules.remaining(null, 300) == null)
    verify(ChannelReportRules.remaining(200, 0) == null)
    verify(ChannelReportRules.remaining(0, Long.MAX_VALUE) == Long.MAX_VALUE)
    verify(StatisticsHistoryRules.compare(listOf(StatsHistoryPoint(1,0),StatsHistoryPoint(2,2)))?.percent == null)
    verify(ChannelStrategy.entries.map { it.prompt() }.distinct().size == 4)
    ChannelStrategy.entries.forEach { verify("Não recebeu dados de canal" in it.prompt()); verify("não invente números" in it.prompt()) }
    println("OK: $count verificações JVM de relatórios")
}
