package alsistemas.alstudio

fun main() {
    val r = StatisticsCaptureRules
    check(r.exact("0") == 0L)
    check(r.exact("123456") == 123456L)
    for (x in listOf("1,2 mil", "1.234", "1k", "-1", " 12", "9223372036854775808", "１２", "")) check(r.exact(x) == null)
    check(r.validField("") && !r.validField("1,2 mil"))
    check(r.date("07/12/2026 20:48", Long.MAX_VALUE) != null)
    check(r.date("31/02/2026 12:00", Long.MAX_VALUE) == null)
    check(r.date("07/12/2026 20:48", 1L) == null)
    check(r.date("7/12/2026 20:48", Long.MAX_VALUE) == null)
    println("OK: inteiros exatos, valores abreviados, overflow e data válida/não futura")
}
