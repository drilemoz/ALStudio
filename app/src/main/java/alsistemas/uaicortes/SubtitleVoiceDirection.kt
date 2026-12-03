package alsistemas.uaicortes

internal object SubtitleVoiceDirection {
    private val words = Regex("""[\p{L}\p{N}]+(?:[-’'][\p{L}\p{N}]+)*""")

    data class Plan(val label: String, val intonation: String, val instruction: String)

    fun plan(text: String, start: Long, end: Long, nextStart: Long): Plan {
        val window = (minOf(end, nextStart) - start).coerceAtLeast(0L)
        val ending = text.trimEnd().trimEnd('"', '”', '»', ')', '’').trimEnd()
        val (tone, direction) = when {
            ending.takeLastWhile { it == '?' || it == '!' }.contains('?') ->
                "Pergunta" to "Dê à pergunta uma entonação natural."
            ending.endsWith('!') -> "Exclamação" to "Marque a exclamação respeitando o estilo escolhido."
            ending.endsWith("...") || ending.endsWith('…') ->
                "Suspensão" to "Deixe o final em suspensão."
            else -> "Fala" to "Respeite a pontuação e o estilo escolhido."
        }
        val count = words.findAll(text).count()
        val tight = window < NarrationDurationAssist.MIN_TARGET_MS || count * 1000L > window * 4
        val label = if (tight) "$tone · tempo curto. Confira o texto e os horários." else
            "$tone · janela de ${NarrationReferenceAlignment.timeLabel(window)}"
        val timing = if (window in NarrationDurationAssist.MIN_TARGET_MS..NarrationDurationAssist.MAX_TARGET_MS && !tight)
            NarrationDurationAssist.instruction(window) else
            "Priorize a clareza e pronuncie todas as palavras no ritmo escolhido."
        return Plan(label, direction, "$direction $timing")
    }
}
