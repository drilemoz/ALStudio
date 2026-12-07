package alsistemas.alstudio

import kotlin.math.sqrt

/** Conservative RMS matching: never amplifies silence or peaks. */
internal object ClipLevelPolicy {
    fun gain(levels: List<Float>): Float {
        val active = levels.filter { it.isFinite() && it >= 0.025f && it <= 1f }
        if (active.size < 4) return 1f
        val rms = sqrt(active.map { it.toDouble() * it }.average())
        return (0.14 / rms).coerceIn(0.25, 1.0).toFloat()
    }
}

