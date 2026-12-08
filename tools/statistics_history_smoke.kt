package alsistemas.alstudio

fun main() {
    fun p(t: Long, v: Long?) = StatsHistoryPoint(t, v)
    val r = StatisticsHistoryRules
    val growth = r.compare(listOf(p(30, 150), p(10, 100), p(20, null)))!!
    check(growth.difference == 50L && growth.percent.toString() == "50.00")
    check(r.compare(listOf(p(1, 100), p(2, 50)))!!.percent.toString() == "-50.00")
    check(r.compare(listOf(p(1, 0), p(2, 9)))!!.percent == null)
    check(r.compare(listOf(p(1, 10), p(1, 10))) == null)
    check(r.compare(listOf(p(1, 10), p(2, 20), p(2, 21))) == null)
    check(r.compare(listOf(p(1, 10), p(2, 20), p(2, 20)))!!.difference == 10L)
    check(r.compare(listOf(p(1, Long.MAX_VALUE), p(2, 0)))!!.difference == -Long.MAX_VALUE)
    check(r.compare(listOf(p(1, 0), p(2, Long.MAX_VALUE)))!!.difference == Long.MAX_VALUE)
    check(r.compare(listOf(p(1, 3), p(2, 4)))!!.percent.toString() == "33.33")
    check(r.compare(listOf(p(1, 10), p(2, -1))) == null)
    val now = 30L * 86_400_000L
    check(r.inWindow(now - 7L * 86_400_000L, now, 7))
    check(!r.inWindow(now - 7L * 86_400_000L - 1, now, 7))
    check(!r.inWindow(now + 1, now, null))
    check(r.inWindow(1, now, null))
    println("OK: 14 verificações de histórico")
}
