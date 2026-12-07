package alsistemas.alstudio

/** Envelope temporal local, com intervalos semiabertos e rampas lineares. */
internal object NarrationDucking {
    const val ATTACK_MS = 200L
    const val RELEASE_MS = 300L
    const val DEFAULT_PERCENT = 25
    data class Window(val start: Long, val end: Long)

    fun windows(input: List<Window>, duration: Long): List<Window> {
        if (duration <= 0L) return emptyList()
        val merged = mutableListOf<Window>()
        for (w in input.map { Window(it.start.coerceIn(0L, duration), it.end.coerceIn(0L, duration)) }
            .filter { it.end > it.start }.sortedBy { it.start }) {
            val last = merged.lastOrNull()
            if (last != null && w.start <= last.end)
                merged[merged.lastIndex] = Window(last.start, maxOf(last.end, w.end))
            else merged.add(w)
        }
        return merged
    }

    /** Windows are already merged and sorted. Binary search the first possible intersection. */
    fun intersects(windows: List<Window>, start: Long, end: Long): Boolean {
        if (end <= start) return false
        val lower = start - RELEASE_MS
        var lo = 0
        var hi = windows.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (windows[mid].end <= lower) lo = mid + 1 else hi = mid
        }
        return windows.getOrNull(lo)?.let { it.start - ATTACK_MS < end } ?: false
    }

    /** 0 = sem redução, 1 = redução total configurada. Busca apenas os vizinhos. */
    fun strength(windows: List<Window>, time: Long): Float {
        var lo = 0
        var hi = windows.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (windows[mid].start <= time) lo = mid + 1 else hi = mid
        }
        val previous = windows.getOrNull(lo - 1)
        if (previous != null && time < previous.end) return 1f
        val release = previous?.let { 1f - ((time - it.end).toFloat() / RELEASE_MS).coerceIn(0f, 1f) } ?: 0f
        val attack = windows.getOrNull(lo)?.let { 1f - ((it.start - time).toFloat() / ATTACK_MS).coerceIn(0f, 1f) } ?: 0f
        return maxOf(attack, release)
    }

    fun gain(base: Float, narration: Float, dubbing: Float, percent: Int, dubLimit: Float): Float {
        val ambient = base.coerceIn(0f, 1f)
        val narrationGain = ambient * (1f - narration * (1f - percent.coerceIn(0, 100) / 100f))
        val dubGain = ambient - (ambient - minOf(ambient, dubLimit)) * dubbing
        return minOf(narrationGain, dubGain)
    }
}
