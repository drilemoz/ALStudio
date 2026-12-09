package alsistemas.alstudio

import android.content.Context
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

@RunWith(AndroidJUnit4::class)
class VoiceReferenceImportAndroidTest {
    @Test fun androidDecodesWavMp3M4aAndAac() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val folder = File(context.cacheDir, "voice_recordings").apply { mkdirs() }
        for (extension in listOf("wav", "mp3", "m4a", "aac")) {
            val source = File.createTempFile("input-test-", ".$extension", folder)
            val target = File.createTempFile("output-test-", ".wav", folder)
            try {
                assets.open("voice_reference_472/sample.$extension").use { input -> source.outputStream().use { input.copyTo(it) } }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.diagnostics", source)
                val ms = VoiceReferenceImport.convert(context, uri, target)
                assertTrue("$extension: $ms", ms in 3800..4300)
                val data = ByteBuffer.wrap(target.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
                assertEquals(16000, data.getInt(24)); assertEquals(1, data.getShort(22).toInt()); assertEquals(16, data.getShort(34).toInt())
                assertEquals(target.length() - 44, data.getInt(40).toLong())
            } finally { source.delete(); target.delete() }
        }
    }
}
