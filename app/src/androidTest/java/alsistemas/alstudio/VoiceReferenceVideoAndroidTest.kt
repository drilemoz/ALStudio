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
class VoiceReferenceVideoAndroidTest {
    private suspend fun withFixture(asset: String, suffix: String = ".mp4", action: suspend (Context, android.net.Uri, File) -> Unit) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val folder = File(context.cacheDir, "voice_recordings").apply { mkdirs() }
        val source = File.createTempFile("video-test-", suffix, folder)
        val target = File.createTempFile("video-output-", ".wav", folder)
        try {
            InstrumentationRegistry.getInstrumentation().context.assets.open(asset).use { input -> source.outputStream().use { input.copyTo(it) } }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.diagnostics", source)
            action(context, uri, target)
        } finally { source.delete(); target.delete() }
    }
    @Test fun extractsAudioOnly() = runBlocking {
        withFixture("voice_reference_473/with_audio.mp4") { context, uri, target ->
            val ms = VoiceReferenceImport.convert(context, uri, target, fromVideo = true)
            assertTrue(ms in 3800..4300)
            val data = ByteBuffer.wrap(target.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(16000, data.getInt(24)); assertEquals(1, data.getShort(22).toInt()); assertEquals(16, data.getShort(34).toInt())
            assertEquals(target.length() - 44, data.getInt(40).toLong())
        }
    }
    @Test fun rejectsMissingAudioSilenceAndLongVideo() = runBlocking {
        for (name in listOf("no_audio", "silent", "too_long")) {
            withFixture("voice_reference_473/$name.mp4") { context, uri, target ->
                assertTrue(name, runCatching { VoiceReferenceImport.convert(context, uri, target, fromVideo = true) }.isFailure)
                assertEquals(0L, target.length())
            }
        }
    }
    @Test fun rejectsWrongPickerType() = runBlocking {
        withFixture("voice_reference_473/with_audio.mp4") { context, uri, target ->
            assertTrue(runCatching { VoiceReferenceImport.convert(context, uri, target) }.isFailure)
        }
        withFixture("voice_reference_472/sample.mp3", ".mp3") { context, uri, target ->
            assertTrue(runCatching { VoiceReferenceImport.convert(context, uri, target, fromVideo = true) }.isFailure)
        }
    }
}
