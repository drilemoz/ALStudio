package alsistemas.alstudio

fun main() {
    val id = "UC" + "a".repeat(22)
    check(YouTubeApiRules.profileUrl("@example") == "https://www.youtube.com/@example")
    check(YouTubeApiRules.profileUrl(id) == "https://www.youtube.com/channel/$id")
    check(YouTubeApiRules.profileUrl("https://youtube.com/@example") == "https://youtube.com/@example")
    val url = YouTubeApiRules.requestUrl(YouTubeChannelFilter("id", id), true)
    check("part=snippet,statistics" in url && "subscriberCount,hiddenSubscriberCount,viewCount,videoCount" in url && "key=" !in url)
    check("statistics" !in YouTubeApiRules.requestUrl(YouTubeChannelFilter("id", id)))
    check(YouTubeHistoryRules.count("0") == 0L && YouTubeHistoryRules.count("1234567890123") == 1234567890123L)
    for (raw in listOf(null, "", "null", "-1", "1.2", "1k", "1e3", "9223372036854775808")) check(YouTubeHistoryRules.count(raw) == null)
    val now = 100L * 24 * 60 * 60 * 1000
    check(YouTubeHistoryRules.fresh(now, now))
    check(YouTubeHistoryRules.fresh(now - YouTubeHistoryRules.MAX_AGE_MS + 1, now))
    check(!YouTubeHistoryRules.fresh(now - YouTubeHistoryRules.MAX_AGE_MS, now))
    check(!YouTubeHistoryRules.fresh(now + 1, now) && !YouTubeHistoryRules.fresh(0, now))
    println("OK: URL de métricas, identificadores, números nulos/inválidos e expiração")
}
