package alsistemas.alstudio

import java.net.URLEncoder
import java.text.Normalizer
import java.time.Instant
import java.util.Locale

internal data class ChannelComment(val id: String, val videoId: String, val author: String,
    val text: String, val publishedAt: String, val likes: Long?, val replies: Long?, val avatar: String? = null)
internal data class ChannelCommentPage(val items: List<ChannelComment>, val next: String?, val skipped: Int)
internal enum class ChannelCommentSort(val label: String) { RECENT("Recentes"), OLDEST("Antigos"), LIKES("Curtidas"), REPLIES("Respostas") }
internal object ChannelCommentRules {
    const val PAGE_SIZE = 50
    const val MAX_PAGES = 5
    fun validCommentId(id: String) = id.matches(Regex("[A-Za-z0-9_.-]{1,256}"))
    fun validToken(token: String) = token.length in 1..2048 && token.none { it.isISOControl() }
    fun matches(channel: String, video: String?, responseChannel: String, responseVideo: String): Boolean =
        YouTubeVideoRules.validChannel(channel) && channel == responseChannel && YouTubeVideoRules.validId(responseVideo) && (video == null || video == responseVideo)
    fun url(channel: String, video: String?, token: String?): String {
        require(YouTubeVideoRules.validChannel(channel))
        require(video == null || YouTubeVideoRules.validId(video))
        require(token == null || validToken(token))
        val params = mutableListOf("part" to "snippet", "maxResults" to PAGE_SIZE.toString(), "order" to "time", "textFormat" to "plainText", "moderationStatus" to "published",
            "fields" to "nextPageToken,items(snippet(channelId,videoId,totalReplyCount,topLevelComment(id,snippet(authorDisplayName,authorProfileImageUrl,textDisplay,publishedAt,likeCount))))")
        params += if (video == null) "allThreadsRelatedToChannelId" to channel else "videoId" to video
        token?.let { params += "pageToken" to it }
        return "https://www.googleapis.com/youtube/v3/commentThreads?" + params.joinToString("&") { (k,v) ->
            URLEncoder.encode(k, "UTF-8") + "=" + URLEncoder.encode(v, "UTF-8")
        }
    }
    private fun normalized(s: String) = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
    fun select(items: List<ChannelComment>, query: String, sort: ChannelCommentSort, noReplies: Boolean, titles: Map<String,String>, repliedHere: Set<String> = emptySet()): List<ChannelComment> {
        val q = normalized(query.trim())
        val metric: (ChannelComment) -> Long? = when (sort) {
            ChannelCommentSort.RECENT, ChannelCommentSort.OLDEST -> { c -> runCatching { Instant.parse(c.publishedAt).toEpochMilli() }.getOrNull() }
            ChannelCommentSort.LIKES -> { c -> c.likes }
            ChannelCommentSort.REPLIES -> { c -> c.replies }
        }
        return items.filter { c -> (!noReplies || (c.replies == 0L && c.id !in repliedHere)) &&
            (q.isEmpty() || listOf(c.author, c.text, c.videoId, titles[c.videoId].orEmpty()).any { normalized(it).contains(q) }) }
            .sortedWith(compareBy<ChannelComment> { metric(it) == null }.thenComparator { a,b ->
                if (sort == ChannelCommentSort.OLDEST) compareValues(metric(a),metric(b)) else compareValues(metric(b),metric(a))
            }.thenBy { it.id })
    }
}
