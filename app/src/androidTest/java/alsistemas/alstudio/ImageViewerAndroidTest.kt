package alsistemas.alstudio

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ImageViewerAndroidTest {
    @get:Rule val rule = createComposeRule()

    @Test fun realPngOpensAndWindowRestoresWithoutChangingFile() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("viewer-test", ".png", context.cacheDir)
        try {
            val bitmap = Bitmap.createBitmap(72, 128, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.RED)
            file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle()
            val original = file.readBytes()
            val uri = Uri.fromFile(file)
            val read = ViewerImageReader.read(context, uri)
            try {
                assertEquals(72, read.width)
                assertEquals(128, read.height)
                assertEquals(android.graphics.Color.RED, read.bitmap.getPixel(10, 10))
            } finally { read.bitmap.recycle() }
            rule.setContent {
                MaterialTheme {
                    var open by remember { mutableStateOf(true) }
                    if (open) ImageViewerDialog(uri, savedFrame = true, onClose = { open = false })
                }
            }
            rule.waitUntil(10_000L) {
                rule.onAllNodesWithContentDescription("Imagem visualizada").fetchSemanticsNodes().isNotEmpty()
            }
            rule.onNodeWithText("72 × 128 px").assertExists()
            rule.onNodeWithContentDescription("Maximizar janela").performClick()
            rule.onNodeWithContentDescription("Restaurar janela").performClick()
            rule.onNodeWithContentDescription("Ajustar imagem à janela").performClick()
            rule.onNodeWithContentDescription("Fechar visualizador").performClick()
            rule.onNodeWithText("Quadro salvo").assertDoesNotExist()
            assertArrayEquals(original, file.readBytes())
        } finally { file.delete() }
    }
}
