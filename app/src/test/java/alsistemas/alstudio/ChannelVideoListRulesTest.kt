package alsistemas.alstudio

import org.junit.Test

class ChannelVideoListRulesTest {
    @Test fun selectionAndPagination() {
        val now = java.time.Instant.parse("2026-12-08T00:00:00Z").toEpochMilli()
        val a = YouTubeVideo("abcdefghijk", "Café mineiro", "2026-12-07T00:00:00Z", null, 0, null, 0, "Pão de queijo", 60)
        val b = YouTubeVideo("12345678901", "Outro", "2026-11-20T00:00:00Z", null, 15, 2, 3, "", 3601)
        val c = YouTubeVideo("ABCDEFGHIJK", "Sem dados", "", null, null, null, null)
        val rows = listOf(c,a,b)
        fun select(q: String = "", s: ChannelVideoSort = ChannelVideoSort.RECENT, f: ChannelVideoFilter = ChannelVideoFilter.ALL) = ChannelVideoListRules.select(rows,q,s,f,now)
        check(select("CAFE") == listOf(a)); check(select("pao") == listOf(a)); check(select("12345678901") == listOf(b))
        check(select() == listOf(a,b,c)); check(select(s=ChannelVideoSort.OLDEST) == listOf(b,a,c))
        check(select(s=ChannelVideoSort.VIEWS) == listOf(b,a,c)); check(select(s=ChannelVideoSort.DURATION) == listOf(b,a,c))
        check(select(f=ChannelVideoFilter.NO_COMMENTS) == listOf(a)); check(select(f=ChannelVideoFilter.WITH_COMMENTS) == listOf(b)); check(select(f=ChannelVideoFilter.UNKNOWN_COMMENTS) == listOf(c))
        check(select(f=ChannelVideoFilter.LAST_7) == listOf(a)); check(select(f=ChannelVideoFilter.LAST_28) == listOf(a,b))
        check(select("not found").isEmpty()); check(ChannelVideoListRules.pageCount(0)==1); check(ChannelVideoListRules.pageCount(500)==25)
        val many = List(41) { a.copy(id=it.toString()) }; check(ChannelVideoListRules.page(many,0).size==20); check(ChannelVideoListRules.page(many,2).size==1); check(ChannelVideoListRules.page(many,99).size==1); check(ChannelVideoListRules.page(many,-1).size==20)
        check(ChannelVideoListRules.durationLabel(null)=="—"); check(ChannelVideoListRules.durationLabel(0)=="0:00"); check(ChannelVideoListRules.durationLabel(3601)=="1:00:01")
        check(YouTubeVideoRules.durationSeconds("PT1H2M3S")==3723L); check(YouTubeVideoRules.durationSeconds("P1D")==86400L); check(YouTubeVideoRules.durationSeconds("PT0S")==0L); check(YouTubeVideoRules.durationSeconds("PT-1S")==null); check(YouTubeVideoRules.durationSeconds("bad")==null)

    }
}
