package alsistemas.alstudio

import java.net.URLEncoder
import java.net.URI

internal data class YouTubeVideo(val id: String, val title: String, val publishedAt: String,
    val thumbnail: String?, val views: Long?, val likes: Long?, val comments: Long?,
    val description: String = "", val durationSeconds: Long? = null, val thumbnailFallback: String? = null)
internal data class YouTubeVideoRound(val channelId: String, val time: Long, val videos: List<YouTubeVideo>,
    val scanned: Int, val hasMore: Boolean)

internal object YouTubeVideoRules {
    const val MAX_DESCRIPTION_CHARS = 1000
    const val MAX_VIDEOS = 500
    const val MAX_ROUNDS = 10
    fun durationSeconds(raw: String): Long? = runCatching {
        java.time.Duration.parse(raw).takeIf { !it.isNegative && it.nano == 0 }?.seconds
    }.getOrNull()
    fun validId(id: String) = id.matches(Regex("[A-Za-z0-9_-]{11}"))
    fun validChannel(id: String) = id.matches(Regex("UC[A-Za-z0-9_-]{22}"))
    fun validPlaylist(id: String) = id.matches(Regex("[A-Za-z0-9_-]{1,100}"))
    fun url(resource: String, vararg params: Pair<String, String>): String {
        require(resource in setOf("channels", "playlistItems", "videos"))
        return "https://www.googleapis.com/youtube/v3/$resource?" + params.joinToString("&") {
            URLEncoder.encode(it.first, "UTF-8") + "=" + URLEncoder.encode(it.second, "UTF-8")
        }
    }
    fun thumbnail(raw: String): String? = runCatching {
        val u = URI(raw)
        raw.takeIf { u.scheme == "https" && u.host in setOf("i.ytimg.com", "i9.ytimg.com") && u.userInfo == null && u.port == -1 }
    }.getOrNull()
}
