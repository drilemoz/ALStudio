package alsistemas.alstudio
import java.io.*
import java.nio.ByteBuffer
import java.nio.ByteOrder

private fun wav(signal: Short = 1000): ByteArray = ByteBuffer.allocate(44 + 64000).order(ByteOrder.LITTLE_ENDIAN).apply {
    put("RIFF".toByteArray()); putInt(64036); put("WAVEfmt ".toByteArray()); putInt(16)
    putShort(1); putShort(1); putInt(16000); putInt(32000); putShort(2); putShort(16)
    put("data".toByteArray()); putInt(64000); repeat(32000) { putShort(signal) }
}.array()

fun main() {
    val f = File.createTempFile("voice-test", ".wav")
    val bytes = wav()
    try {
        f.writeBytes(bytes)
        val result = ByteArrayOutputStream()
        check(VoiceTestWavCopy.copy(f, 100000, {}) { result } == bytes.size.toLong())
        check(result.toByteArray().contentEquals(bytes))
        var opened = false
        check(runCatching { VoiceTestWavCopy.copy(f, 100, {}) { opened = true; ByteArrayOutputStream() } }.isFailure && !opened)
        check(runCatching { VoiceTestWavCopy.copy(f, 100000, { error("cancel") }) { opened = true; ByteArrayOutputStream() } }.isFailure && !opened)
        check(runCatching { VoiceTestWavCopy.copy(f, 100000, {}) { error("provider unavailable") } }.isFailure)
        check(runCatching { VoiceTestWavCopy.copy(f, 100000, {}) { object : OutputStream() { override fun write(b: Int) { error("disk full") } } } }.isFailure)
        var writing = false
        check(runCatching { VoiceTestWavCopy.copy(f, 100000, { if (writing) error("cancel") }) { writing = true; ByteArrayOutputStream() } }.isFailure)
        check(f.exists() && f.readBytes().contentEquals(bytes))
        f.writeBytes(wav(0)); opened = false
        check(runCatching { VoiceTestWavCopy.copy(f, 100000, {}) { opened = true; ByteArrayOutputStream() } }.isFailure && !opened)
        f.writeBytes(bytes.copyOf(500)); opened = false
        check(runCatching { VoiceTestWavCopy.copy(f, 100000, {}) { opened = true; ByteArrayOutputStream() } }.isFailure && !opened)
        println("OK: 8 cenários de exportação WAV (cópia, limite, cancelamento prévio, provedor, falha de escrita, cancelamento durante cópia, silêncio, truncamento); origem preservada")
    } finally { f.delete() }
}
