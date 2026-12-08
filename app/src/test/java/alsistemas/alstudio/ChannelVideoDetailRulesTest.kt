package alsistemas.alstudio

import org.junit.Test

class ChannelVideoDetailRulesTest {
@Test fun observationsAndLinks() {
    val now = 2_000_000_000_000L
    val channel = "UC" + "a".repeat(22)
    val other = "UC" + "b".repeat(22)
    val video = YouTubeVideo("abcdefghijk", "Vídeo", "", null, 0, null, 2)
    val different = video.copy(id = "12345678901")
    fun round(time: Long, videos: List<YouTubeVideo> = listOf(video), owner: String = channel) = YouTubeVideoRound(owner, time, videos, videos.size, false)
    val a = round(now-1000); val b = round(now-2000, listOf(video.copy(views=12)))
    fun obs(r: YouTubeVideoRound) = ChannelVideoDetailRules.observation(r,channel,video.id,now)
    check(obs(a)?.video == video)
    check(obs(a)?.video?.views == 0L && obs(a)?.video?.likes == null)
    check(obs(round(now+1)) == null)
    check(obs(round(now-YouTubeHistoryRules.MAX_AGE_MS)) == null)
    check(obs(round(now-YouTubeHistoryRules.MAX_AGE_MS+1)) != null)
    check(obs(round(now-1, owner=other)) == null)
    check(obs(round(now-1, listOf(different))) == null)
    check(obs(round(now-1, listOf(video,video))) == null)
    check(ChannelVideoDetailRules.observation(a, "bad", video.id, now)==null)
    check(ChannelVideoDetailRules.observation(a, channel, "bad", now)==null)
    fun history(vararg rounds: YouTubeVideoRound) = ChannelVideoDetailRules.history(rounds.toList(),channel,video.id,now)
    check(history(b,a).map { it.time } == listOf(a.time,b.time))
    check(history(a,a,b).size == 2)
    check(history(a,round(a.time,listOf(video.copy(views=5))),b).map{it.time} == listOf(b.time))
    check(history(a,round(now-1,owner=other),round(now-3,listOf(different))).size == 1)
    check(history(round(now+1),round(now-YouTubeHistoryRules.MAX_AGE_MS)).isEmpty())
    check(history(*List(20) { round(now-it.toLong()) }.toTypedArray()).size == 10)
    check(ChannelVideoDetailRules.watchUrl(video.id)=="https://www.youtube.com/watch?v=abcdefghijk")
    check(ChannelVideoDetailRules.watchUrl("abc&x=evil!")==null)
    println("OK: 18 verificações de vínculo, histórico, validade, valores ausentes e link")
}
}
