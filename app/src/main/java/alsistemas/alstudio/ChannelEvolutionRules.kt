package alsistemas.alstudio

/** Describes observations only; never guesses the platform's update time. */
internal data class ChannelEvolutionSummary(val count: Int, val firstTime: Long, val lastTime: Long,
    val last: Long, val min: Long, val max: Long, val lastChangeTime: Long?) {
    val unchanged: Boolean get() = count >= 2 && min == max
}
internal object ChannelEvolutionRules {
    fun summarize(records: List<Pair<Long, Long>>): ChannelEvolutionSummary? {
        val sorted = records.sortedBy { it.first }
        if (sorted.isEmpty()) return null
        val lastChange = sorted.zipWithNext().lastOrNull { (a, b) -> a.second != b.second }?.second?.first
        return ChannelEvolutionSummary(sorted.size, sorted.first().first, sorted.last().first,
            sorted.last().second, sorted.minOf { it.second }, sorted.maxOf { it.second }, lastChange)
    }
}
