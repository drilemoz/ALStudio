package alsistemas.alstudio

import org.json.JSONObject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal class YouTubeVideosClient(private val request: (String, String) -> JSONObject) {
    constructor(api: YouTubeApiClient) : this(api::get)
    // Caller supplies a verified stable channel ID. One channel call + at most ten pages and ten batches.
    suspend fun collect(key: String, channelId: String, progress: suspend (Int) -> Unit): YouTubeVideoRound {
        require(YouTubeVideoRules.validChannel(channelId))
        val start = System.currentTimeMillis()
        suspend fun get(resource: String, vararg params: Pair<String,String>): JSONObject {
            currentCoroutineContext().ensureActive()
            return request(key, YouTubeVideoRules.url(resource, *params))
        }
        val channel = get("channels", "part" to "contentDetails", "id" to channelId,
            "fields" to "items(id,contentDetails/relatedPlaylists/uploads)").getJSONArray("items")
        check(channel.length() == 1 && channel.getJSONObject(0).optString("id") == channelId) { "Canal não encontrado." }
        val playlist = channel.getJSONObject(0).getJSONObject("contentDetails").getJSONObject("relatedPlaylists").getString("uploads")
        check(YouTubeVideoRules.validPlaylist(playlist)) { "Playlist de envios inválida." }
        val ids = linkedSetOf<String>()
        var token: String? = null
        val seenTokens = hashSetOf<String>()
        repeat(10) {
            val params = mutableListOf("part" to "contentDetails", "playlistId" to playlist, "maxResults" to "50",
                "fields" to "nextPageToken,items(contentDetails/videoId)")
            token?.let { params += "pageToken" to it }
            val page = get("playlistItems", *params.toTypedArray())
            val items = page.getJSONArray("items")
            check(items.length() <= 50) { "Página de vídeos inválida." }
            for (i in 0 until items.length()) {
                val id = items.getJSONObject(i).optJSONObject("contentDetails")?.optString("videoId").orEmpty()
                if (YouTubeVideoRules.validId(id)) ids.add(id)
            }
            token = page.optString("nextPageToken", "").takeIf { it.isNotBlank() }
            if (token != null) check(seenTokens.add(token!!)) { "Paginação repetida pelo YouTube." }
            if (token == null) return collectDetails(key, channelId, start, ids.toList(), false, progress)
        }
        return collectDetails(key, channelId, start, ids.toList(), token != null, progress)
    }
    private suspend fun collectDetails(key: String, channelId: String, start: Long, ids: List<String>, hasMore: Boolean,
        progress: suspend (Int) -> Unit): YouTubeVideoRound {
        val result = linkedMapOf<String, YouTubeVideo>()
        for (batch in ids.chunked(50)) {
            currentCoroutineContext().ensureActive()
            val response = request(key, YouTubeVideoRules.url("videos", "part" to "snippet,statistics,status,contentDetails", "id" to batch.joinToString(","),
                "fields" to "items(id,snippet(channelId,title,description,publishedAt,thumbnails(default(url),medium(url))),statistics(viewCount,likeCount,commentCount),status/privacyStatus,contentDetails/duration)"))
            val items = response.getJSONArray("items")
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val id = item.optString("id")
                val snippet = item.optJSONObject("snippet") ?: continue
                if (id !in batch || snippet.optString("channelId") != channelId || item.optJSONObject("status")?.optString("privacyStatus") != "public") continue
                val stats = item.optJSONObject("statistics")
                fun number(name: String) = YouTubeHistoryRules.count(stats?.optString(name, ""))
                val thumbnails = snippet.optJSONObject("thumbnails")
                val standard = YouTubeVideoRules.thumbnail(thumbnails?.optJSONObject("default")?.optString("url").orEmpty())
                val medium = YouTubeVideoRules.thumbnail(thumbnails?.optJSONObject("medium")?.optString("url").orEmpty())
                result[id] = YouTubeVideo(id, snippet.optString("title").take(300), snippet.optString("publishedAt"),
                    medium ?: standard,
                    number("viewCount"), number("likeCount"), number("commentCount"),
                    snippet.optString("description").take(YouTubeVideoRules.MAX_DESCRIPTION_CHARS),
                    YouTubeVideoRules.durationSeconds(item.optJSONObject("contentDetails")?.optString("duration").orEmpty()),
                    standard?.takeIf { medium != null && it != medium })
            }
            progress(result.size)
        }
        currentCoroutineContext().ensureActive()
        return YouTubeVideoRound(channelId, start, ids.mapNotNull { result[it] }, ids.size, hasMore)
    }
}
