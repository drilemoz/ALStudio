package alsistemas.alstudio

/** Only independently collected, exact manual records, explicitly confirmed by the user. */
internal object ChannelReportRules {
    fun points(rows: List<StatsSnapshot>, account: String, platform: StatsPlatform, now: Long, days: Int): List<StatsSnapshot> =
        rows.filter { it.brandId == account && it.platform == platform && it.source == "manual" &&
            StatisticsHistoryRules.inWindow(it.recordedAt, now, days) }.sortedBy { it.recordedAt }

    fun latest(points: List<StatsHistoryPoint>): StatsHistoryPoint? {
        val last = points.filter { it.recordedAt > 0 && it.value != null && it.value >= 0 }
            .groupBy { it.recordedAt }.maxByOrNull { it.key }?.value ?: return null
        return last.first().takeIf { last.map { it.value }.distinct().size == 1 }
    }

    fun remaining(current: Long?, goal: Long?): Long? = if (current == null || goal == null || current < 0 || goal <= 0) null
        else (goal - current).coerceAtLeast(0L)
}

/** A closed set of prompts. No account, API results, raw comments or free text enters this boundary. */
internal enum class ChannelStrategy(val label: String, private val focus: String) {
    GROWTH("Crescimento", "crescer a audiência com consistência"),
    CONTENT("Ideias de conteúdo", "criar ideias e formatos de vídeos originais"),
    RETENTION("Retenção", "melhorar abertura, ritmo e clareza dos vídeos"),
    SCHEDULE("Planejamento", "organizar uma rotina sustentável de publicação e revisão");

    fun prompt(): String = "Em português brasileiro, sugira ações práticas para um criador que deseja $focus. " +
        "Não recebeu dados de canal; não afirme que analisou métricas ou público, não invente números ou resultados. " +
        "Separe hipóteses de ações testáveis. Não prometa alcance. Seja conciso."
}
