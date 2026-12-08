package alsistemas.alstudio
fun main() {
    val v = YouTubeVideo("abcdefghijk", "Café mineiro 😂 #Humor #Comédia", "2026-12-07T00:00:00Z", null, 3318, 102, null)
    check(ChannelVideoListRules.compactTitle(v) == "Café mineiro 😂")
    check(v.title.endsWith("#Comédia"))
    check(ChannelVideoListRules.select(listOf(v), "#comedia", ChannelVideoSort.RECENT, ChannelVideoFilter.ALL, 0L) == listOf(v))
    check(ChannelVideoListRules.compactTitle(v.copy(title = "")) == v.id)
    check(ChannelVideoListRules.compactCount(null) == "—")
    check(ChannelVideoListRules.compactCount(0) == "0")
    check(ChannelVideoListRules.compactCount(999) == "999")
    check(ChannelVideoListRules.compactCount(3318) == "3,3 mil")
    check(ChannelVideoListRules.compactCount(999999) == "999,9 mil")
    check(ChannelVideoListRules.compactCount(1000000) == "1 mi")
    println("OK: 10 verificações de título, busca e números compactos")
}
