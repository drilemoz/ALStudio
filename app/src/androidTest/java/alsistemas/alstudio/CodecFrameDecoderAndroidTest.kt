package alsistemas.alstudio

import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlinx.coroutines.CancellationException

@RunWith(AndroidJUnit4::class)
class CodecFrameDecoderAndroidTest {
    @Test fun decodesRealVideoWithoutRetriever() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val file = File.createTempFile("codec-frame-test", ".mp4", instrumentation.targetContext.cacheDir)
        try {
            instrumentation.context.assets.open("junction_293_red.mp4").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            val bitmap = CodecFrameDecoder.read(file, 750) {}
            try {
                assertEquals(180, bitmap.width)
                assertEquals(320, bitmap.height)
                val pixel = bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
                assertTrue(Color.red(pixel) > 150)
                assertTrue(Color.red(pixel) > Color.blue(pixel) + 50)
            } finally { bitmap.recycle() }
            assertTrue(runCatching {
                CodecFrameDecoder.read(file, 750) { throw CancellationException("cancelled") }
            }.exceptionOrNull() is CancellationException)
        } finally { file.delete() }
    }
}
