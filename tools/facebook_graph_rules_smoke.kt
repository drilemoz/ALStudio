package alsistemas.alstudio
fun main() {
    check(FacebookGraphRules.pageId(" 12345 ") == "12345")
    check(runCatching { FacebookGraphRules.pageId("123/insights") }.isFailure)
    check(runCatching { FacebookGraphRules.token("a".repeat(30) + "\r\nfoo") }.isFailure)
    check(FacebookGraphRules.token("a".repeat(30)) == "a".repeat(30))
    check(FacebookGraphRules.count("0") == 0L)
    check(FacebookGraphRules.count("null") == null)
    check(FacebookGraphRules.count("-1") == null)
    check(FacebookGraphRules.count("9999999999999999999") == null)
    check(FacebookGraphRules.period(7) == "week" && FacebookGraphRules.period(28) == "days_28")
    check(runCatching { FacebookGraphRules.period(90) }.isFailure)
    println("OK: regras Meta")
}
