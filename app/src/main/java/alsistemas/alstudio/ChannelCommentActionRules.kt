package alsistemas.alstudio

import java.net.URLEncoder

internal object ChannelCommentActionRules {
    const val SCOPE = "https://www.googleapis.com/auth/youtube.force-ssl"
    private const val BASE = "https://www.googleapis.com/youtube/v3/"
    fun replyText(text: String): Boolean = text.isNotBlank() && text.length <= 10000 && text.none { it.isISOControl() && it != '\n' && it != '\t' }
    fun owns(channel: String, ids: List<String>): Boolean = YouTubeVideoRules.validChannel(channel) && ids == listOf(channel)
    fun target(channel: String, id: String, actualChannel: String, actualId: String, parent: String): Boolean =
        YouTubeVideoRules.validChannel(channel) && ChannelCommentRules.validCommentId(id) && channel == actualChannel && id == actualId && parent.isEmpty()
    private fun url(path: String, vararg params: Pair<String,String>) = BASE + path + "?" + params.joinToString("&") { (k,v) -> "$k=${URLEncoder.encode(v, "UTF-8")}" }
    fun replies(id: String, token: String?): String {
        require(ChannelCommentRules.validCommentId(id) && (token == null || ChannelCommentRules.validToken(token)))
        val params = mutableListOf("part" to "snippet", "parentId" to id, "maxResults" to "50", "textFormat" to "plainText", "fields" to "nextPageToken,items(id,snippet(channelId,parentId,authorDisplayName,authorChannelId,textDisplay,publishedAt))")
        token?.let { params += "pageToken" to it }
        return url("comments", *params.toTypedArray())
    }
    fun mine() = url("channels", "part" to "id", "mine" to "true", "maxResults" to "50", "fields" to "nextPageToken,items(id)")
    fun comment(id: String): String {
        require(ChannelCommentRules.validCommentId(id))
        return url("comments", "part" to "snippet", "id" to id, "fields" to "items(id,snippet(channelId,parentId))")
    }
    fun insert() = url("comments", "part" to "snippet")
    fun reject(id: String): String {
        require(ChannelCommentRules.validCommentId(id))
        return url("comments/setModerationStatus", "id" to id, "moderationStatus" to "rejected", "banAuthor" to "false")
    }
}
