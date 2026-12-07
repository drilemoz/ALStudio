package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class NarrationScenePlannerTest {
    private fun plan(text: String, windows: List<Long>, density: Int = 50) = NarrationScenePlanner.plan(
        text, windows, density, VoiceStudioPlan.AUTO, VoiceStudioPlan.suggest(text))

    @Test fun preservesWordsAndClipPositions() {
        val text = "Saí de Iguatama. Preparei café. Continuei pela estrada."
        val p = plan(text, listOf(10_000L, 20_000L, 30_000L))
        assertEquals(text, p.scenes.map { it.text }.filter { it.isNotBlank() }.joinToString(" "))
        assertEquals(listOf(0L, 10_000L, 30_000L), p.scenes.map { it.startMs })
        assertEquals(30_000L, p.budgetMs)
        assertEquals(60_000L, p.totalMs)
    }

    @Test fun reportsOverflowRatherThanTruncating() {
        val text = "Esta frase é longa demais para um único segundo."
        val p = plan(text, listOf(1000L))
        assertTrue(p.overBudget)
        assertTrue(p.scenes.single().exceedsScene)
        assertEquals(text, p.scenes.single().text)
    }

    @Test fun supportsSilentClipsAndBudgetOptions() {
        val p = plan("Olá!", List(160) { 1000L }, 30)
        assertEquals(48_000L, p.budgetMs)
        assertEquals(1, p.scenes.count { it.text.isNotBlank() })
    }
}
