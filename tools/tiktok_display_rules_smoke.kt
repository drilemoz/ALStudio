package alsistemas.alstudio
fun main() {
    check(TikTokDisplayRules.username("@UaiNaoPareceReal") == "uainaoparecereal")
    check(TikTokDisplayRules.username("https://www.tiktok.com/@test/") == "test")
    for (s in listOf("https://evil.com/@test", "https://tiktok.com.evil.com/@test", "https://www.tiktok.com/@test/video/123", "https://x@www.tiktok.com/@test", "https://tiktok.com/@test?a=1", "@test.", "@")) check(TikTokDisplayRules.username(s) == null)
    check(TikTokDisplayRules.count("0") == 0L && TikTokDisplayRules.count("-1") == null && TikTokDisplayRules.count("9223372036854775808") == null)
    check(TikTokDisplayRules.nextCursor(100,99) == 99L && TikTokDisplayRules.nextCursor(100,100) == null && TikTokDisplayRules.nextCursor(100,101) == null)
    check(runCatching { TikTokDisplayRules.token("a".repeat(20)+"\r\ninvalid") }.isFailure)
    check(TikTokDisplayRules.token("act."+"a".repeat(30)).startsWith("act."))
    println("OK: regras TikTok")
}
