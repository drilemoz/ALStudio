package alsistemas.alstudio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PocketOutputWavTest {
    private fun bytes(channels: Int = 1, value: Short = 1000, frames: Int = 8001): ByteArray {
        val size = frames * channels * 2
        val b = ByteBuffer.allocate(44 + size).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36 + size).put("WAVEfmt ".toByteArray()).putInt(16)
        b.putShort(1).putShort(channels.toShort()).putInt(8000).putInt(8000 * channels * 2)
        b.putShort((channels * 2).toShort()).putShort(16).put("data".toByteArray()).putInt(size)
        repeat(size / 2) { b.putShort(value) }
        return b.array()
    }
    private fun <T> inspect(bytes: ByteArray, block: (File) -> T): T {
        val f = File.createTempFile("pocket-output", ".wav")
        try { f.writeBytes(bytes); return block(f) } finally { f.delete() }
    }
    @Test fun acceptsMonoAndStereoAcrossBlocks() {
        for (ch in 1..2) inspect(bytes(ch, -1000, 9001)) { f ->
            val info = PocketOutputWav.inspect(f, 100000)
            assertEquals(ch, info.channels); assertEquals(9001L, info.frames); assertEquals(8000, info.rate)
        }
    }
    @Test fun rejectsSilentTruncatedInvalidFormatAndOversized() {
        val valid = bytes()
        val bad = valid.copyOf().apply { this[20] = 3 }
        for (b in listOf(bytes(value = 0), valid.copyOf(valid.size - 1), bad)) inspect(b) { f ->
            assertThrows(IllegalArgumentException::class.java) { PocketOutputWav.inspect(f, 100000) }
        }
        inspect(valid) { f -> assertThrows(IllegalArgumentException::class.java) { PocketOutputWav.inspect(f, 44) } }
    }
    @Test fun checksCancellation() {
        inspect(bytes()) { f -> assertThrows(IllegalStateException::class.java) {
            PocketOutputWav.inspect(f, 100000) { error("cancel") }
        } }
    }
}
