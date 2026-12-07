package alsistemas.alstudio

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NarrationCompact400AndroidTest {
    @get:Rule val rule = createComposeRule()

    @Test fun checklistKeepsFutureStepsBlocked() {
        var chosen: NarrationGuideStep? = null
        val guide = NarrationGuideSession("test").advance(false, true, false)
        rule.setContent {
            MaterialTheme { NarrationChecklistDialog(guide, {}, { chosen = it }, {}) }
        }
        rule.onNodeWithText("7. Conferir e exportar").performScrollTo().assertIsNotEnabled()
        rule.onNodeWithText("1. Preparar vídeos").performScrollTo().performClick()
        rule.runOnIdle { assertEquals(NarrationGuideStep.MEDIA, chosen) }
    }
}
