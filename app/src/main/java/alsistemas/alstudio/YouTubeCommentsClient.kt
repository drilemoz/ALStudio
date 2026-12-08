package alsistemas.alstudio

import org.json.JSONObject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Public top-level comments only; no OAuth, no writes or automatic polling. */
internal class YouTubeCommentsClient(private val request: (String, String) -> JSONObject) {
    constructor(api: YouTubeApiClient) : this(api::get)
    suspend fun page(key: String, channelId: String, videoId: String?, token: String?): ChannelCommentPage {
        currentCoroutineContext().ensureActive()
        val response = request(key, ChannelCommentRules.url(channelId, videoId, token))
        currentCoroutineContext().ensureActive()
        val items = response.getJSONArray("items")
        check(items.length() <= ChannelCommentRules.PAGE_SIZE) { "Página de comentários inválida." }
        val result = linkedMapOf<String, ChannelComment>()
        var skipped = 0
        for (i in 0 until items.length()) {
            val thread = items.optJSONObject(i)?.optJSONObject("snippet")
            val top = thread?.optJSONObject("topLevelComment")
            val snippet = top?.optJSONObject("snippet")
            val id = top?.optString("id").orEmpty()
            val owner = thread?.optString("channelId").orEmpty()
            val video = thread?.optString("videoId").orEmpty()
            if (snippet == null || !ChannelCommentRules.validCommentId(id) || !ChannelCommentRules.matches(channelId, videoId, owner, video) || result.containsKey(id)) {
                skipped++; continue
            }
            fun string(name: String) = snippet.opt(name) as? String ?: ""
            result[id] = ChannelComment(id, video, string("authorDisplayName").take(200), string("textDisplay").take(10_000),
                string("publishedAt"), YouTubeHistoryRules.count(snippet.optString("likeCount")), YouTubeHistoryRules.count(thread?.optString("totalReplyCount")), YouTubeApiRules.avatar(string("authorProfileImageUrl")))
        }
        val next = (response.opt("nextPageToken") as? String)?.takeIf { it.isNotEmpty() }
        check(next == null || ChannelCommentRules.validToken(next)) { "Paginação inválida." }
        return ChannelCommentPage(result.values.toList(), next, skipped)
    }
}
