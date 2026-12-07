package alsistemas.alstudio

import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.InputStream
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt

/** RMS de blocos ativos de 20 ms, não uma medida LUFS. Somente PCM WAV de 16 bits. */
internal object NarrationLevelPolicy {
    const val MAX_TRACK_MS = 30L * 60 * 1000
    const val MAX_TOTAL_MS = 120L * 60 * 1000
    private const val TARGET = 0.10 // -20 dBFS RMS
    private const val PEAK_LIMIT = 0.89 // margem de pico próxima de -1 dBFS
    private const val GATE = 0.00562 // -45 dBFS RMS
    data class Level(val rms: Double, val peak: Double) {
        val db: Double get() = 20 * log10(rms)
    }
    data class Recommendation(val volume: Float, val limited: Boolean)

    fun recommend(level: Level): Recommendation {
        require(level.rms.isFinite() && level.peak.isFinite() && level.rms > 0 && level.peak > 0)
        val gain = minOf(1.0, TARGET / level.rms, PEAK_LIMIT / level.peak)
        return Recommendation(gain.toFloat(), level.rms * gain < TARGET * 0.95)
    }

    fun inspect(source: InputStream, startMs: Long, durationMs: Long,
                checkCancelled: () -> Unit = {}): Level {
        require(startMs >= 0 && startMs <= 6L * 60 * 60 * 1000 && durationMs in 1..MAX_TRACK_MS) {
            "Trecho fora dos limites de análise (30 min por faixa)."
        }
        val input = DataInputStream(BufferedInputStream(source, 32768))
        fun tag(): String = ByteArray(4).also { input.readFully(it) }.toString(Charsets.US_ASCII)
        fun u16(): Int = input.readUnsignedByte() or (input.readUnsignedByte() shl 8)
        fun u32(): Long = u16().toLong() or (u16().toLong() shl 16)
        fun skip(bytes: Long) {
            var remaining = bytes
            while (remaining > 0) {
                checkCancelled()
                val skipped = input.skip(remaining.coerceAtMost(1024L * 1024))
                if (skipped > 0) remaining -= skipped else { input.readByte(); remaining-- }
            }
        }
        require(tag() == "RIFF") { "Formato não suportado: use WAV PCM 16 bits." }
        val riffSize = u32()
        require(riffSize >= 4 && tag() == "WAVE") { "WAV inválido." }
        var remaining = riffSize - 4
        var channels = 0
        var rate = 0L
        while (remaining >= 8) {
            checkCancelled()
            val chunk = tag()
            val size = u32()
            val padded = size + (size and 1L)
            require(padded <= remaining - 8) { "WAV incompleto." }
            when (chunk) {
                "fmt " -> {
                    require(size >= 16) { "Cabeçalho WAV incompleto." }
                    val encoding = u16(); channels = u16(); rate = u32(); u32()
                    val align = u16(); val bits = u16()
                    require(encoding == 1 && bits == 16 && channels in 1..2 && rate in 8000..96000 && align == channels * 2) {
                        "Use WAV PCM 16 bits, mono ou estéreo, 8–96 kHz."
                    }
                    skip(padded - 16)
                }
                "data" -> {
                    require(channels > 0 && rate > 0) { "WAV sem formato válido." }
                    val frameBytes = channels * 2
                    val first = startMs * rate / 1000
                    val frames = minOf(durationMs * rate / 1000, size / frameBytes - first)
                    require(frames > 0) { "Trecho sem amostras." }
                    skip(first * frameBytes)
                    val blockFrames = (rate / 50).toInt()
                    val data = ByteArray(blockFrames * frameBytes)
                    var left = frames
                    var peak = 0.0
                    var activeSum = 0.0
                    var activeSamples = 0L
                    while (left > 0) {
                        checkCancelled()
                        val count = minOf(left, blockFrames.toLong()).toInt()
                        val samples = count * channels
                        input.readFully(data, 0, samples * 2)
                        var sum = 0.0
                        for (i in 0 until samples) {
                            val value = ((data[i * 2].toInt() and 255) or (data[i * 2 + 1].toInt() shl 8)).toShort().toDouble() / 32768
                            peak = maxOf(peak, abs(value)); sum += value * value
                        }
                        if (sum / samples >= GATE * GATE) { activeSum += sum; activeSamples += samples }
                        left -= count
                    }
                    require(activeSamples > 0) { "Sem sinal ativo suficiente para normalizar." }
                    return Level(sqrt(activeSum / activeSamples), peak)
                }
                else -> skip(padded)
            }
            remaining -= 8 + padded
        }
        error("WAV sem dados de áudio.")
    }
}
