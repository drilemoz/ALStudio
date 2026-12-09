package alsistemas.alstudio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

/** Bounded mono PCM accumulator and deterministic conversion, independent of Android codecs. */
internal class VoiceReferencePcm(private val rate: Int) {
    init { require(rate in 8000..96000) { "Taxa de áudio incompatível." } }
    private val mono = ShortArray(rate * 30)
    private var count = 0
    fun append(buffer: ByteBuffer, channels: Int, encoding: Int) {
        require(channels in 1..8) { "Quantidade de canais incompatível." }
        val bytes = when (encoding) { 8 -> 1; 16 -> 2; 32 -> 4; else -> error("PCM incompatível.") }
        buffer.order(ByteOrder.nativeOrder())
        require(buffer.remaining() % (channels * bytes) == 0) { "PCM incompleto." }
        val frames = buffer.remaining() / (channels * bytes)
        require(frames <= mono.size - count) { "Use um áudio de até 30 segundos." }
        repeat(frames) {
            var sum = 0
            repeat(channels) {
                sum += when (encoding) {
                    8 -> ((buffer.get().toInt() and 255) - 128) * 256
                    16 -> buffer.short.toInt()
                    else -> { val f = buffer.float; require(f.isFinite()) { "PCM inválido." }; (f.coerceIn(-1f, 1f) * 32767).toInt() }
                }
            }
            mono[count++] = (sum / channels).toShort()
        }
    }
    fun writeWav(file: File, checkActive: () -> Unit = {}): Int {
        val targetRate = VoiceRecordingFormat.RATE
        val samples = (count.toLong() * targetRate / rate).toInt()
        require(VoiceRecordingFormat.valid(samples)) { "Use um áudio de 3 a 30 segundos." }
        val output = ByteBuffer.allocate(samples * 2).order(ByteOrder.LITTLE_ENDIAN)
        var audible = false
        repeat(samples) { i ->
            if (i % 4096 == 0) checkActive()
            val start = i.toLong() * rate
            val index = (start / targetRate).toInt()
            val value = if (rate > targetRate) {
                // Weighted box filter reduces aliasing during downsampling.
                val end = start + rate
                var pos = start
                var total = 0L
                while (pos < end) {
                    val source = (pos / targetRate).toInt().coerceAtMost(count - 1)
                    val next = minOf(end, (pos / targetRate + 1) * targetRate)
                    total += mono[source].toLong() * (next - pos)
                    pos = next
                }
                (total / rate).toInt()
            } else {
                val fraction = start % targetRate
                ((mono[index].toLong() * (targetRate - fraction) + mono[minOf(index + 1, count - 1)].toLong() * fraction) / targetRate).toInt()
            }
            if (abs(value) > 32) audible = true
            output.putShort(value.toShort())
        }
        require(audible) { "O áudio está silencioso após conversão." }
        checkActive()
        file.outputStream().use { it.write(VoiceRecordingFormat.header(samples)); it.write(output.array()); it.fd.sync() }
        return samples * 1000 / targetRate
    }
}
