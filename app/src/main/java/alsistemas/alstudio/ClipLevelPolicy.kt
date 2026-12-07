package alsistemas.alstudio

import kotlin.math.sqrt

/** Active RMS matching; attenuation only, with a bounded project target. */
internal object ClipLevelPolicy {
    fun activeRms(levels: List<Float>): Double? {
        var count = 0
        var sum = 0.0
        for (level in levels) {
            if (!level.isFinite() || level < 0.025f || level > 1f) continue
            count++
            sum += level.toDouble() * level
        }
        return if (count < 4) null else sqrt(sum / count)
    }

    fun gain(levels: List<Float>): Float = activeRms(levels)?.let { gainFor(it, 0.14) } ?: 1f

    private fun gainFor(rms: Double, target: Double): Float =
        (target / rms).coerceIn(0.25, 1.0).toFloat()

    /** Median across eligible clips avoids one unusually quiet source setting the whole mix. */
    fun projectGains(measured: Map<Int, Double>): Map<Int, Float> {
        val valid = measured.filterValues { it.isFinite() && it in 0.025..1.0 }
        if (valid.isEmpty()) return emptyMap()
        val sorted = valid.values.sorted()
        val mid = sorted.size / 2
        val median = if (sorted.size % 2 == 0) (sorted[mid - 1] + sorted[mid]) / 2 else sorted[mid]
        val target = median.coerceIn(0.08, 0.14)
        return valid.mapValues { gainFor(it.value, target) }.filterValues { it < 1f }
    }
}
