package alsistemas.alstudio

fun main() {
    val p = NarrationPreflight
    fun t(start: Long, duration: Long, volume: Float = 1f, uri: Boolean = true) = NarrationPreflight.Track(start, duration, volume, uri)
    val result = p.inspect(100, 8, listOf(t(0, 20), t(10, 30), t(90, 50), t(50, 20, 0f), t(100, 1), t(-1, 20), t(60, 10, uri = false)))
    check(result.activeCount == 3 && result.inactiveCount == 5 && result.clippedCount == 1 && result.coveredMs == 50L && result.coveragePercent == 50)
    check(p.inspect(0, 1, listOf(t(0, 5))).activeCount == 0)
    check(p.inspect(Long.MAX_VALUE, 2, listOf(t(0, Long.MAX_VALUE), t(Long.MAX_VALUE-2, 99))).coveredMs == Long.MAX_VALUE)
    check(p.inspect(10, 2, listOf(t(0, 10, Float.NaN), t(0, 10, Float.POSITIVE_INFINITY))).inactiveCount == 2)
    val random = kotlin.random.Random(403)
    repeat(500) {
        val tracks = List(random.nextInt(1, 121)) { t(random.nextLong(-10, 110), random.nextLong(-3, 101), if (random.nextBoolean()) 1f else 0f) }
        val expected = (0L until 100L).count { at -> tracks.any { it.volume > 0 && it.startMs >= 0 && it.durationMs > 0 && at >= it.startMs && at-it.startMs < it.durationMs } }.toLong()
        check(p.inspect(100, tracks.size, tracks).coveredMs == expected)
    }
    val session = NarrationGuideSession("proj").advance(false, true, false).copy(guided = false)
    val reset = session.resetReview()
    check(reset == NarrationGuideSession("proj", guided = false))
    check(NarrationGuideCodec.decode("proj", NarrationGuideCodec.encode(reset)) == reset)
    println("OK: diagnóstico, cobertura sem dupla contagem, limites, 500 simulações, reinício e codec")
}
