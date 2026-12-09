package alsistemas.alstudio

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal object VoiceRecordingFormat {
    const val RATE = 16000
    const val MIN_SAMPLES = RATE * 3
    const val MAX_SAMPLES = RATE * 30
    fun valid(samples: Int) = samples in MIN_SAMPLES..MAX_SAMPLES
    fun header(samples: Int): ByteArray {
        require(samples in 0..MAX_SAMPLES)
        val bytes = samples * 2
        return ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII)); putInt(36 + bytes)
            put("WAVEfmt ".toByteArray(Charsets.US_ASCII)); putInt(16)
            putShort(1); putShort(1); putInt(RATE); putInt(RATE * 2)
            putShort(2); putShort(16); put("data".toByteArray(Charsets.US_ASCII)); putInt(bytes)
        }.array()
    }
}

