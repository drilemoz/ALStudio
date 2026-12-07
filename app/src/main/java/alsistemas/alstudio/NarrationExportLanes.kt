package alsistemas.alstudio

/** Pack non-overlapping narration windows into the minimum number of audio lanes.
 * Indices refer to the already validated export windows; source cuts and gains are untouched. */
internal object NarrationExportLanes {
    data class Span(val index: Int, val start: Long, val end: Long)
    private data class LaneEnd(val lane: Int, val end: Long)

    fun pack(spans: List<Span>): List<List<Span>> {
        require(spans.all { it.start >= 0L && it.end > it.start })
        val lanes = mutableListOf<MutableList<Span>>()
        val available = java.util.PriorityQueue(compareBy<LaneEnd> { it.end }.thenBy { it.lane })
        for (span in spans.sortedWith(compareBy<Span> { it.start }.thenBy { it.index })) {
            val lane = if (available.peek()?.let { it.end <= span.start } == true) {
                available.remove().lane
            } else {
                lanes.add(mutableListOf())
                lanes.lastIndex
            }
            lanes[lane].add(span)
            available.add(LaneEnd(lane, span.end))
        }
        return lanes
    }
}
