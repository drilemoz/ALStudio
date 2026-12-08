package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class PocketVoiceLocalTest {
    private fun wav(channels: Int, seconds: Int, value: Short): File {
        val rate = 8000
        val bytes = seconds * rate * channels * 2
        val b = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36 + bytes).put("WAVEfmt ".toByteArray()).putInt(16)
        b.putShort(1.toShort()).putShort(channels.toShort()).putInt(rate).putInt(rate * channels * 2)
        b.putShort((channels * 2).toShort()).putShort(16.toShort()).put("data".toByteArray()).putInt(bytes)
        repeat(bytes / 2) { b.putShort(value) }
        return File.createTempFile("pocket-test", ".wav").apply { writeBytes(b.array()) }
    }
    @Test fun stereoDownmix() {
        val file = wav(2, 3, 16384.toShort())
        try {
            val ref = PocketVoiceLocal.readReference(file)
            assertEquals(8000, ref.rate)
            assertEquals(24000, ref.samples.size)
            assertEquals(0.5f, ref.samples.first(), 0.0001f)
        } finally { file.delete() }
    }
    @Test fun signedPcmAndLastPartialBlock() {
        for (channels in 1..2) {
            val file = wav(channels, 3, (-16384).toShort())
            try {
                val ref = PocketVoiceLocal.readReference(file)
                assertEquals(24000, ref.samples.size)
                assertEquals(-0.5f, ref.samples.first(), 0.0001f)
                assertEquals(-0.5f, ref.samples.last(), 0.0001f)
            } finally { file.delete() }
        }
    }
    @Test fun rejectsSilenceAndShortAudio() {
        val silent = wav(1, 3, 0.toShort())
        val short = wav(1, 1, 1000.toShort())
        try {
            assertThrows(IllegalArgumentException::class.java) { PocketVoiceLocal.readReference(silent) }
            assertThrows(IllegalArgumentException::class.java) { PocketVoiceLocal.readReference(short) }
        } finally { silent.delete(); short.delete() }
    }
}
