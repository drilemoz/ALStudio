package alsistemas.alstudio

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** As ações permanecem acessíveis no cartão compacto, sem chamadas de rede. */
@RunWith(AndroidJUnit4::class)
class CompactSubtitleReview383AndroidTest {
    @get:Rule val rule = createComposeRule()

    @Test fun compactMenuDispatchesMergeAndSplit() {
        val first = SubtitleCue(id = "first", text = "Qual mulher", startMs = 100L, endMs = 1200L)
        val second = SubtitleCue(id = "second", text = "Mais gosta?", startMs = 1200L, endMs = 1800L)
        var merged: String? = null
        var split: Pair<String, Int>? = null
        rule.setContent {
            MaterialTheme {
                AutoSubtitleReviewList(listOf(first, second), emptySet(), "",
                    SubtitleAppearanceMode.CLASSIC_SRT, {}, 16, {}, false, {},
                    VideoProject(), SubtitleSpeechRange(0L, 2000L), emptyMap(), emptyMap(),
                    onDecision = { _, _ -> }, onName = { _, _ -> }, onNew = {}, onRedo = {}, onEdit = {},
                    onMerge = { merged = it.id }, onSplit = { cue, boundary -> split = cue.id to boundary })
            }
        }
        rule.onAllNodesWithContentDescription("Opções da legenda")[0].performClick()
        rule.onNodeWithText("Unir à próxima").performClick()
        rule.runOnIdle { assertEquals("first", merged) }
        rule.onAllNodesWithContentDescription("Opções da legenda")[0].performClick()
        rule.onNodeWithText("Dividir legenda").performClick()
        rule.onNodeWithText("Dividir", substring = false).performClick()
        rule.runOnIdle { assertEquals("first" to 1, split) }
    }
}
