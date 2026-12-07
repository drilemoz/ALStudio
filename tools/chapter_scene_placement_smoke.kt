package alsistemas.alstudio

fun main() {
    val p = ChapterScenePlacement
    fun plan(w: List<Long>, d: List<Long>, c: Long = 0, blocked: List<ChapterScenePlacement.Range> = emptyList(), align: Boolean = true) = p.plan(w,d,c,blocked,align)
    val aligned = checkNotNull(plan(listOf(5000,5000,5000),listOf(2500,4000)))
    check(aligned.aligned && aligned.placements.map { it.start } == listOf(0L,5000L))
    val fallback = checkNotNull(plan(listOf(5000,5000),listOf(3500,4000),1000))
    check(!fallback.aligned && fallback.placements[1].start == 5000L)
    val crossing = checkNotNull(plan(listOf(2000,3000),listOf(3000)))
    check(crossing.placements.single().lastScene == 2)
    val blocked = checkNotNull(plan(listOf(4000,4000,4000),listOf(3000,2000),1000,
        listOf(ChapterScenePlacement.Range(1500,5000),ChapterScenePlacement.Range(4000,6000)), false))
    check(blocked.placements.map { it.start } == listOf(6000L,9500L))
    check(plan(listOf(4000), listOf(2000,2000)) == null)
    check(plan(listOf(4000), listOf(0)) == null)
    check(plan(listOf(4000), listOf(2000), 4000) == null)
    check(plan(listOf(Long.MAX_VALUE,1),listOf(1000)) == null)
    val long = checkNotNull(plan(List(200) { 10000L },List(120) { 3000L }))
    check(long.placements.size == 120 && long.placements.zipWithNext().all { (a,b) -> b.start >= a.end + 500 })
    println("OK: cenas, fallback, ocupação, cursor, travessia, limites e 120 capítulos")
}
