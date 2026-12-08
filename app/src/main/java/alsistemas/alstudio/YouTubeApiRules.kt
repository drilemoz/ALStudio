package alsistemas.alstudio

import java.net.URI
import java.net.URLEncoder

internal data class YouTubeChannelFilter(val parameter: String, val value: String)
internal object YouTubeApiRules {
    fun key(value: String): String = value.trim().also {
        require(it.matches(Regex("[A-Za-z0-9_-]{20,200}"))) { "Cole uma chave de API Google válida, sem espaços." }
    }
    fun channel(value: String): YouTubeChannelFilter? {
        val raw = value.trim()
        if (raw.matches(Regex("UC[A-Za-z0-9_-]{22}"))) return YouTubeChannelFilter("id", raw)
        if (raw.startsWith('@') && raw.length in 2..101 && raw.drop(1).all { it.isLetterOrDigit() || it in "._-" }) return YouTubeChannelFilter("forHandle", raw)
        val clean = cleanSharedUrl(raw) ?: return null
        if (!StatsProfileRules.validUrl(StatsPlatform.YOUTUBE, clean)) return null
        val uri = URI(clean)
        if (uri.host.lowercase() !in setOf("youtube.com", "www.youtube.com", "m.youtube.com")) return null
        val parts = uri.path.trim('/').split('/')
        return when {
            parts.size == 1 && parts[0].startsWith('@') -> channel(parts[0])
            parts.size == 2 && parts[0] == "channel" -> channel(parts[1])?.takeIf { it.parameter == "id" }
            parts.size == 2 && parts[0] == "user" && parts[1].matches(Regex("[A-Za-z0-9_-]{1,100}")) -> YouTubeChannelFilter("forUsername", parts[1])
            else -> null
        }
    }
    private fun cleanSharedUrl(value: String): String? = runCatching {
        val uri = URI(value)
        require(uri.scheme.equals("https", true) && uri.userInfo == null && uri.port == -1)
        require(uri.host?.lowercase() in setOf("youtube.com", "www.youtube.com", "m.youtube.com"))
        // Only discard known tracking parameters, never arbitrary query content.
        require(uri.rawQuery == null || uri.rawQuery.split('&').all { it.substringBefore('=') in setOf("si", "feature", "utm_source", "utm_medium", "utm_campaign", "utm_content", "utm_term") })
        value.substringBefore('#').substringBefore('?')
    }.getOrNull()
    fun profileUrl(value: String): String {
        val raw = value.trim()
        val filter = channel(raw) ?: return raw
        return when {
            raw.startsWith('@') -> "https://www.youtube.com/${filter.value}"
            raw == filter.value && filter.parameter == "id" -> "https://www.youtube.com/channel/${filter.value}"
            else -> cleanSharedUrl(raw) ?: raw
        }
    }
    fun avatar(raw: String): String? = runCatching {
        val uri = URI(raw)
        raw.takeIf { it.length <= 2048 && uri.scheme == "https" && uri.host in setOf("yt3.ggpht.com", "yt3.googleusercontent.com", "lh3.googleusercontent.com") && uri.userInfo == null && uri.port == -1 && uri.rawFragment == null }
    }.getOrNull()
    fun requestUrl(filter: YouTubeChannelFilter, metrics: Boolean = false): String {
        require(filter.parameter in setOf("id", "forHandle", "forUsername"))
        val parts = if (metrics) "snippet,statistics" else "snippet"
        val fields = if (metrics) "items(id,snippet(title,thumbnails(default(url),medium(url),high(url))),statistics(subscriberCount,hiddenSubscriberCount,viewCount,videoCount))" else "items(id,snippet(title,thumbnails(default(url),medium(url),high(url))))"
        return "https://www.googleapis.com/youtube/v3/channels?part=$parts&fields=$fields&${filter.parameter}=" + URLEncoder.encode(filter.value, "UTF-8")
    }
}
