package alsistemas.alstudio

import org.json.JSONObject

internal data class YouTubeMetrics(val channelId: String, val title: String, val recordedAt: Long,
    val subscribers: Long?, val views: Long?, val videos: Long?)

internal object YouTubeMetricsParser {
    fun parse(channel: YouTubeConnection, item: JSONObject, time: Long): YouTubeMetrics {
        val stats = item.optJSONObject("statistics") ?: error("Estatísticas não disponíveis para este canal.")
        fun number(key: String) = YouTubeHistoryRules.count(stats.optString(key, ""))
        // Do not display hidden counts, including a numeric placeholder from the server.
        val subscribers = if (stats.opt("hiddenSubscriberCount") == false) number("subscriberCount") else null
        val result = YouTubeMetrics(channel.id, channel.title, time, subscribers, number("viewCount"), number("videoCount"))
        check(result.subscribers != null || result.views != null || result.videos != null) { "Nenhuma métrica pública disponível." }
        return result
    }
}

