package alsistemas.alstudio

fun main() {
    val channel = "UC" + "a".repeat(22)
    val other = "UC" + "b".repeat(22)
    val v = "abcdefghijk"
    val v2 = "12345678901"
    val r = ChannelCommentRules
    val all = r.url(channel, null, null)
    val single = r.url(channel, v, "a+b&c=")
    check(all.startsWith("https://www.googleapis.com/youtube/v3/commentThreads?"))
    check("allThreadsRelatedToChannelId=$channel" in all && "videoId=" !in all)
    check("videoId=$v" in single && "allThreadsRelatedToChannelId=" !in single)
    check("pageToken=a%2Bb%26c%3D" in single)
    check("moderationStatus=published" in all && "textFormat=plainText" in all && "order=time" in all)
    check(runCatching { r.url("bad", null, null) }.isFailure)
    check(runCatching { r.url(channel, "bad", null) }.isFailure)
    check(runCatching { r.url(channel, null, "\n") }.isFailure)
    check(!r.validToken("a".repeat(2049)))
    check(r.validCommentId("Ugx-test_1.2") && !r.validCommentId("x&y"))
    check(r.matches(channel, null, channel, v))
    check(!r.matches(channel, null, other, v))
    check(!r.matches(channel, v, channel, v2))
    check(!r.matches(channel, null, channel, ""))
    val a = ChannelComment("a", v, "João", "Ótimo vídeo", "2026-12-07T02:00:00Z", 2, 0)
    val b = ChannelComment("b", v2, "Maria", "Teste", "2026-12-07T01:00:00Z", 10, 2)
    val c = ChannelComment("c", v, "José", "Outro", "bad", null, null)
    val rows = listOf(b,c,a)
    val titles = mapOf(v to "Café")
    fun selected(q:String = "", sort:ChannelCommentSort = ChannelCommentSort.RECENT, noReplies:Boolean = false) = r.select(rows,q,sort,noReplies,titles).map { it.id }
    check(selected() == listOf("a","b","c"))
    check(selected("JOAO") == listOf("a"))
    check(selected("otimo VIDEO") == listOf("a"))
    check(selected("cafe") == listOf("a","c"))
    check(selected(v2) == listOf("b"))
    check(selected(sort=ChannelCommentSort.OLDEST) == listOf("b","a","c"))
    check(selected(sort=ChannelCommentSort.LIKES) == listOf("b","a","c"))
    check(selected(sort=ChannelCommentSort.REPLIES) == listOf("b","a","c"))
    check(selected(noReplies=true) == listOf("a"))
    check(selected("missing").isEmpty())
    check(r.PAGE_SIZE * r.MAX_PAGES == 250)
    println("OK: 25 verificações JVM de escopo, URL, paginação, ordenação, busca e métricas ausentes")
}
