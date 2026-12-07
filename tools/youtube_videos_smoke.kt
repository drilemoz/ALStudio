package alsistemas.alstudio

fun main() {
    check(YouTubeVideoRules.validId("abcDEF12_-3"))
    check(!YouTubeVideoRules.validId("abc?evil=true"))
    check(YouTubeVideoRules.validChannel("UC" + "a".repeat(22)))
    check(!YouTubeVideoRules.validChannel("UCshort"))
    check(YouTubeVideoRules.validPlaylist("UU" + "a".repeat(22)))
    check(YouTubeVideoRules.url("playlistItems", "pageToken" to "a&b+c=").endsWith("pageToken=a%26b%2Bc%3D"))
    check(runCatching { YouTubeVideoRules.url("other") }.isFailure)
    check(YouTubeVideoRules.thumbnail("https://i.ytimg.com/vi/abc/default.jpg") != null)
    for (u in listOf("http://i.ytimg.com/vi/a", "https://i.ytimg.com.evil.test/a", "https://evil@i.ytimg.com/a", "https://i.ytimg.com:444/a")) check(YouTubeVideoRules.thumbnail(u) == null)
    check(YouTubeVideoRules.MAX_VIDEOS == 500 && YouTubeVideoRules.MAX_ROUNDS == 10)
    check(YouTubeHistoryRules.count("0") == 0L && YouTubeHistoryRules.count("null") == null)
    val now = 2 * YouTubeHistoryRules.MAX_AGE_MS
    check(!YouTubeHistoryRules.fresh(now - YouTubeHistoryRules.MAX_AGE_MS, now))
    println("OK: identificadores, URL, miniaturas, limites e expiração")
}
