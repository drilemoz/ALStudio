package alsistemas.uaicortes

import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleVoiceDirectionTest {
    @Test fun nextVoiceLimitsDurationAndQuotedQuestionKeepsIntonation() {
        val plan = SubtitleVoiceDirection.plan("“Cadê a linguiça?!”", 1000, 5000, 2200)
        assertTrue(plan.label.startsWith("Pergunta"))
        assertTrue(plan.instruction.contains("1.20 segundos"))
    }

    @Test fun denseOrOverlappingSpeechIsFlaggedBeforeGeneration() {
        for (next in listOf(1000L, 1800L)) {
            val plan = SubtitleVoiceDirection.plan("Uma frase longa demais!", 1000, 5000, next)
            assertTrue(plan.label.startsWith("Exclamação · tempo curto"))
            assertTrue(plan.instruction.contains("clareza"))
        }
    }

    @Test fun ellipsisUsesCaptionEndWhenNextVoiceIsLater() {
        val plan = SubtitleVoiceDirection.plan("Então…", 2000, 3500, 9000)
        assertTrue(plan.label.startsWith("Suspensão"))
        assertTrue(plan.instruction.contains("1.50 segundos"))
    }
}
