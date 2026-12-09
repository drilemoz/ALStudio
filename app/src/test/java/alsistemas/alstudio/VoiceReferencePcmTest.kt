package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class VoiceReferencePcmTest {
    private fun input(frames: Int, channels: Int = 1, signal: Int = 1000) =
        ByteBuffer.allocate(frames * channels * 2).order(ByteOrder.nativeOrder()).apply {
            repeat(frames) { repeat(channels) { putShort((signal * (it + 1)).toShort()) } }
            flip()
        }
    private fun withFile(block: (File) -> Unit) {
        val file = File.createTempFile("voice-ref", ".wav")
        try { block(file) } finally { file.delete() }
    }
    @Test fun downmixAndResample() = withFile { file ->
        val pcm = VoiceReferencePcm(48000)
        pcm.append(input(144000, 2), 2, 16)
        assertEquals(3000, pcm.writeWav(file))
        assertEquals(96044L, file.length())
        val wav = ByteBuffer.wrap(file.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(16000, wav.getInt(24)); assertEquals(1, wav.getShort(22).toInt()); assertEquals(1500, wav.getShort(44).toInt())
    }
    @Test fun upsample() = withFile { file ->
        val pcm = VoiceReferencePcm(8000); pcm.append(input(24000), 1, 16)
        assertEquals(3000, pcm.writeWav(file)); assertEquals(96044L, file.length())
    }
    @Test fun rejectsShortSilentAndLong() = withFile { file ->
        val short = VoiceReferencePcm(16000); short.append(input(47999), 1, 16)
        assertTrue(runCatching { short.writeWav(file) }.isFailure)
        val silent = VoiceReferencePcm(16000); silent.append(input(48000, signal = 0), 1, 16)
        assertTrue(runCatching { silent.writeWav(file) }.isFailure)
        val long = VoiceReferencePcm(16000)
        assertTrue(runCatching { long.append(input(480001), 1, 16) }.isFailure)
    }
    @Test fun exactMaximumAndCancellation() = withFile { file ->
        val pcm = VoiceReferencePcm(16000); pcm.append(input(480000), 1, 16)
        assertTrue(runCatching { pcm.writeWav(file) { error("cancelled") } }.isFailure)
        assertEquals(0L, file.length()); assertEquals(30000, pcm.writeWav(file))
        assertEquals(960044L, file.length())
    }
}
