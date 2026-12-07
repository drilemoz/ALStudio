package alsistemas.alstudio

fun main() {
    val consecutive = (0 until 120).map { NarrationExportLanes.Span(it, it * 30000L, it * 30000L + 25000L) }
    check(NarrationExportLanes.pack(consecutive.reversed()) == listOf(consecutive))
    check(NarrationExportLanes.pack(emptyList()).isEmpty())
    val random = kotlin.random.Random(396)
    repeat(100) {
        val input = (0 until 120).map { i ->
            val start = random.nextLong(0, 100000)
            NarrationExportLanes.Span(i, start, start + random.nextLong(1, 15000))
        }
        val lanes = NarrationExportLanes.pack(input)
        check(lanes.flatten().sortedBy { it.index } == input)
        check(lanes.all { lane -> lane.zipWithNext().all { (a,b) -> a.end <= b.start } })
        val peak = input.maxOf { s -> input.count { it.start <= s.start && it.end > s.start } }
        check(lanes.size == peak)
    }
    val windows = NarrationDucking.windows(consecutive.map { NarrationDucking.Window(it.start, it.end) }, 3600000)
    for (i in 0..10000) {
        val start = random.nextLong(0, 3600000)
        val end = start + random.nextLong(1, 60000)
        check(NarrationDucking.intersects(windows, start, end) == windows.any {
            it.start - NarrationDucking.ATTACK_MS < end && it.end > start - NarrationDucking.RELEASE_MS
        })
    }
    check(!NarrationDucking.intersects(emptyList(), 0, 1000))
    check(!NarrationDucking.intersects(windows, 1000, 1000))
    println("OK: 120 capítulos/60 minutos em uma sequência; 100 lotes aleatórios e 10001 consultas de envelope equivalentes")
}
