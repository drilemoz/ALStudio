package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class VoiceRecordingFormatTest {
    @Test fun durationBounds() {
        assertFalse(VoiceRecordingFormat.valid(47999))
        assertTrue(VoiceRecordingFormat.valid(48000))
        assertTrue(VoiceRecordingFormat.valid(480000))
        assertFalse(VoiceRecordingFormat.valid(480001))
    }
    @Test fun headerMatchesPcm16Mono() {
        val bytes = VoiceRecordingFormat.header(48000)
        val h = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(44, bytes.size)
        assertEquals("RIFF", String(bytes, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVEfmt ", String(bytes, 8, 8, Charsets.US_ASCII))
        assertEquals("data", String(bytes, 36, 4, Charsets.US_ASCII))
        assertEquals(96036, h.getInt(4))
        assertEquals(1, h.getShort(20).toInt())
        assertEquals(1, h.getShort(22).toInt())
        assertEquals(16000, h.getInt(24))
        assertEquals(32000, h.getInt(28))
        assertEquals(2, h.getShort(32).toInt())
        assertEquals(16, h.getShort(34).toInt())
        assertEquals(96000, h.getInt(40))
    }
}
