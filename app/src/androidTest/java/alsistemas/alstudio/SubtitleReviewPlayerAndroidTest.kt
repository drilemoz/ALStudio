package alsistemas.alstudio

import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SubtitleReviewPlayerAndroidTest {
    @get:Rule val rule = createComposeRule()

    @Test fun playerNavigatesAndCanExpandAndClose() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val file = File.createTempFile("review-player", ".mp4", instrumentation.targetContext.cacheDir)
        try {
            instrumentation.context.assets.open("junction_293_red.mp4").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            val project = VideoProject(clips = listOf(Clip(uri = Uri.fromFile(file).toString(),
                title = "Vídeo de teste", sourceDurationMs = 1600L)))
            val first = SubtitleCue(id = "first", text = "Olá", startMs = 0L, endMs = 500L)
            val second = SubtitleCue(id = "second", text = "Até logo", startMs = 600L, endMs = 1400L)
            rule.setContent {
                MaterialTheme {
                    AutoSubtitleReviewList(listOf(first, second), emptySet(), "",
                        SubtitleAppearanceMode.CLASSIC_SRT, {}, 16, {}, false, {}, project,
                        SubtitleSpeechRange(0L, 1600L), emptyMap(), emptyMap(),
                        onDecision = { _, _ -> }, onName = { _, _ -> }, onNew = {}, onRedo = {}, onEdit = {},
                        originalResults = listOf(first.copy(text = "Привет"), second.copy(text = "Пока")),
                        language = "Russo")
                }
            }
            rule.onAllNodesWithContentDescription("Ver trecho")[0].performClick()
            rule.onNodeWithText("Trecho 1 de 2").assertExists()
            rule.waitUntil(10_000L) {
                rule.onAllNodes(hasText("Reouvir") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
            }
            rule.onNodeWithText("Reouvir").performClick()
            rule.onNodeWithText("Próxima").performClick()
            rule.onNodeWithText("Trecho 2 de 2").assertExists()
            rule.onNodeWithText("Ampliar").performClick()
            rule.onNodeWithContentDescription("Reduzir prévia").assertExists().performClick()
            rule.onNodeWithContentDescription("Fechar prévia").assertExists().performClick()
            rule.onNodeWithText("Trecho 2 de 2").assertDoesNotExist()
        } finally {
            file.delete()
        }
    }
}
