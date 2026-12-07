package alsistemas.alstudio

/** Estimativa por texto e duração, não reconhecimento de voz ou alinhamento medido. */
internal object FinalNarrationCaptions {
    const val MAX_TEXT = 4000
    const val MAX_TOTAL = 120_000
    const val MAX_CUES = 5000
    const val TARGET_CHARS = 64
    data class Line(val text: String, val start: Long, val end: Long)
    data class Source(val text: String, val start: Long, val duration: Long)

    fun plan(sources: List<Source>, projectDuration: Long): List<Line>? {
        if (sources.isEmpty() || sources.size > 120 || projectDuration <= 0 ||
            sources.any { it.text.isBlank() || it.text.length > MAX_TEXT || it.start < 0 ||
                it.start >= projectDuration || it.duration < 250 || it.duration > projectDuration - it.start } ||
            sources.sumOf { it.text.length } > MAX_TOTAL) return null
        val ordered = sources.sortedBy { it.start }
        if (ordered.zipWithNext().any { (a, b) -> a.start + a.duration > b.start }) return null
        val lines = mutableListOf<Line>()
        for (source in ordered) {
            val words = source.text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            val groups = mutableListOf<String>()
            var current = ""
            for (word in words) {
                if (current.isNotEmpty() && current.length + 1 + word.length > TARGET_CHARS) {
                    groups += current; current = ""
                }
                current = if (current.isEmpty()) word else "$current $word"
                if (current.length >= 24 && current.last() in ".!?…") {
                    groups += current; current = ""
                }
            }
            if (current.isNotEmpty()) groups += current
            if (groups.isEmpty() || lines.size + groups.size > MAX_CUES || source.duration < groups.size * 250L) return null
            // Minimum duration plus the remainder distributed by visible text length.
            val weights = groups.map { it.codePointCount(0, it.length).coerceAtLeast(1).toLong() }
            val total = weights.sum()
            val extra = source.duration - groups.size * 250L
            var elapsed = 0L
            var weight = 0L
            for (i in groups.indices) {
                weight += weights[i]
                // Avoid overflow even for an invalid, enormous project duration.
                val next = (i + 1) * 250L + (extra / total) * weight + (extra % total) * weight / total
                lines += Line(groups[i], source.start + elapsed, source.start + next)
                elapsed = next
            }
        }
        return lines
    }

    fun overlaps(a: List<Line>, b: List<Line>): Boolean {
        val x = a.sortedBy { it.start }; val y = b.sortedBy { it.start }
        var i = 0; var j = 0
        while (i < x.size && j < y.size) {
            if (x[i].end <= y[j].start) i++
            else if (y[j].end <= x[i].start) j++
            else return true
        }
        return false
    }
}
