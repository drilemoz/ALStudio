package alsistemas.alstudio

fun main() {
    check(StatsProfileRules.validUrl(StatsPlatform.YOUTUBE, "https://www.youtube.com/@UaiNaoPareceReal"))
    check(StatsProfileRules.validUrl(StatsPlatform.FACEBOOK, "https://www.facebook.com/profile.php?id=12345"))
    check(StatsProfileRules.validUrl(StatsPlatform.TIKTOK, "https://www.tiktok.com/@example"))
    check(StatsProfileRules.validUrl(StatsPlatform.KWAI, "https://www.kwai.com/@example"))
    check(StatsProfileRules.validUrl(StatsPlatform.CLAPPER, "https://clapperapp.com/@example"))
    listOf("http://youtube.com/@test", "https://youtube.com.evil.example/@test", "https://evil.example/@test", "https://user:password@youtube.com/@test", "https://youtube.com/@test?token=secret", "https://youtube.com/@test#fragment", "https://youtube.com:443/@test", "https://youtube.com/").forEach {
        check(!StatsProfileRules.validUrl(StatsPlatform.YOUTUBE, it)) { it }
    }
    check(!StatsProfileRules.validUrl(StatsPlatform.FACEBOOK, "https://facebook.com/profile.php?id=123&token=secret"))
    check(!StatsProfileRules.validUrl(StatsPlatform.YOUTUBE, "https://facebook.com/example"))
    check(StatsProfileRules.sameProfileUrl("https://youtube.com/@Uai", "https://YOUTUBE.com/@Uai/"))
    check(!StatsProfileRules.sameProfileUrl("https://youtube.com/@Uai", "https://youtube.com/@Other"))
    check(!StatsProfileRules.sameProfileUrl("https://youtube.com/@Uai", "https://www.youtube.com/@Uai"))
    check(!StatsProfileRules.sameProfileUrl("https://facebook.com/profile.php?id=123", "https://facebook.com/profile.php?id=456"))
    val b = StatsBrand(StatsBrand.LEGACY_ID, "Meus canais")
    check(b.copy(name = "Uai").id == b.id)
    val child = StatsBrand("extra", "Outra", mapOf(StatsPlatform.YOUTUBE to StatsProfile(StatsPlatform.YOUTUBE,"Outra","https://youtube.com/@outra")), b.id)
    check(child.rootId == b.id && child.platforms == listOf(StatsPlatform.YOUTUBE))
    check(b.rootId == b.id && b.platforms.size == 5)
    check(StatsProfileRules.cleanSharedUrl(StatsPlatform.FACEBOOK,"https://facebook.com/profile.php?id=123&fbclid=tracking") == "https://facebook.com/profile.php?id=123")
    check(StatsProfileRules.cleanSharedUrl(StatsPlatform.TIKTOK,"https://tiktok.com/@test?utm_source=share") == "https://tiktok.com/@test")
    check(!StatsProfileRules.validUrl(StatsPlatform.FACEBOOK, StatsProfileRules.cleanSharedUrl(StatsPlatform.FACEBOOK,"https://facebook.com/profile.php?id=123&token=secret")))
    println("OK: domínios, HTTPS, parâmetros, marcas e links públicos")
}
