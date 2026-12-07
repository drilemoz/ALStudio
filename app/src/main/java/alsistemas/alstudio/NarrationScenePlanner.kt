package alsistemas.alstudio

/** Read-only plan. Estimates are not audio measurements or timeline edits. */
internal object NarrationScenePlanner {
    val densities = listOf(30, 50, 75, 100)
    const val MAX_TEXT = 120_000
    data class Scene(val index: Int, val startMs: Long, val windowMs: Long,
        val text: String, val estimateMs: Long, val budgetMs: Long) {
        val exceedsBudget get() = estimateMs > budgetMs
        val exceedsScene get() = estimateMs > windowMs
        // Center a fitting fragment, otherwise retain the start of the clip and flag overflow.
        val suggestedStartMs get() = startMs + ((windowMs - estimateMs).coerceAtLeast(0L) / 2)
    }
    data class Plan(val scenes: List<Scene>, val totalMs: Long, val budgetMs: Long,
        val estimatedMs: Long, val words: Int) {
        val overBudget get() = estimatedMs > budgetMs
        val overSceneCount get() = scenes.count { it.exceedsScene }
    }
    private val word = Regex("\\S+")
    fun plan(text: String, windows: List<Long>, density: Int, style: String,
        tone: VoiceStudioTone): Plan {
        require(text.length <= MAX_TEXT && text.isNotBlank()) { "Informe um roteiro de até 120.000 caracteres." }
        require(windows.isNotEmpty() && windows.size <= VoiceStudioPlan.MAX_SCENES &&
            windows.all { it in 1..(Long.MAX_VALUE / 1000) }) { "Planeje de 1 a 160 clipes válidos por vez." }
        require(density in densities)
        val fragments = VoiceStudioPlan.balancedSceneTexts(text, windows)
        var start = 0L
        val scenes = windows.mapIndexed { i, window ->
            val fragment = fragments[i]
            Scene(i, start, window, fragment, VoiceStudioPlan.estimateMs(fragment, style, tone),
                window * density / 100).also { start += window }
        }
        return Plan(scenes, start, scenes.sumOf { it.budgetMs }, scenes.sumOf { it.estimateMs }, word.findAll(text).count())
    }
}
