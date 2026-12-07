package alsistemas.alstudio

import java.io.ByteArrayOutputStream
import java.io.ByteArrayInputStream
import kotlin.math.abs

private fun wave(samples: ShortArray, junk: Boolean = false): ByteArray {
    val out = ByteArrayOutputStream()
    fun tag(s: String) { out.write(s.toByteArray()) }
    fun short(v: Int) { out.write(v and 255); out.write(v ushr 8 and 255) }
    fun int(v: Int) { short(v and 65535); short(v ushr 16) }
    tag("RIFF"); int(36 + samples.size * 2 + if (junk) 10 else 0); tag("WAVE")
    if (junk) { tag("JUNK"); int(1); out.write(7); out.write(0) }
    tag("fmt "); int(16); short(1); short(1); int(8000); int(16000); short(2); short(16)
    tag("data"); int(samples.size * 2); samples.forEach { short(it.toInt()) }
    return out.toByteArray()
}
fun main() {
    fun inspect(samples: ShortArray, start: Long = 0, duration: Long = 1000) =
        NarrationLevelPolicy.inspect(ByteArrayInputStream(wave(samples, true)), start, duration)
    val samples = ShortArray(8000) { if (it < 4000) 0 else 16384 }
    val level = inspect(samples)
    check(abs(level.rms - 0.5) < 1e-6 && level.peak == 0.5)
    check(abs(NarrationLevelPolicy.recommend(level).volume - 0.2f) < 1e-6)
    check(runCatching { inspect(samples, 0, 500) }.isFailure)
    check(inspect(samples, 500, 500).rms == 0.5)
    val quiet = NarrationLevelPolicy.recommend(inspect(ShortArray(8000) { 1000 }))
    check(quiet.volume == 1f && quiet.limited)
    val peak = NarrationLevelPolicy.recommend(NarrationLevelPolicy.Level(.08, 1.0))
    check(abs(peak.volume - .89f) < 1e-6 && peak.limited)
    check(runCatching { NarrationLevelPolicy.inspect(ByteArrayInputStream(byteArrayOf(1,2)),0,100) }.isFailure)
    check(runCatching { NarrationLevelPolicy.inspect(ByteArrayInputStream(wave(samples).copyOf(100)),0,1000) }.isFailure)
    check(runCatching { NarrationLevelPolicy.inspect(ByteArrayInputStream(wave(samples)),0,1) { error("cancel") } }.isFailure)
    println("OK: RMS ativo, silêncio, recorte, pico, WAV inválido, truncamento e cancelamento")
}
