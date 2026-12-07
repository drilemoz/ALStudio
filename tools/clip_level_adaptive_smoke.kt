package alsistemas.alstudio

fun main() {
    check(ClipLevelPolicy.projectGains(emptyMap()).isEmpty())
    check(ClipLevelPolicy.projectGains(mapOf(0 to 0.07)).isEmpty())
    check(ClipLevelPolicy.projectGains(mapOf(0 to 0.08, 1 to 0.09, 2 to 0.36))[2] == 0.25f)
    check(ClipLevelPolicy.projectGains(mapOf(0 to 0.01, 1 to Double.NaN)).isEmpty())
    check(ClipLevelPolicy.gain(List(144) { 0.28f }) in 0.499f..0.501f)
    var tested = 0
    for (a in 1..100) for (b in 1..100) {
        val measured = mapOf(0 to a / 100.0, 1 to b / 100.0)
        val gains = ClipLevelPolicy.projectGains(measured)
        check(gains.values.all { it >= 0.25f && it < 1f })
        check(gains.keys.all { measured.getValue(it) >= 0.08 })
        tested++
    }
    println("OK: $tested pares de níveis e casos limites")
}
