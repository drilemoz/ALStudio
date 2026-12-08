package alsistemas.alstudio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Temporary non-authorized API history, separate from manually supplied metrics. No backup. */
internal class YouTubeMetricsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("youtube_metrics_local_v1", Context.MODE_PRIVATE)
    companion object { private val lock = Any() }
    private data class Identity(val brandId: String, val time: Long, val channel: YouTubeConnection)
    private fun identities(now: Long): List<Identity> {
        val array = JSONArray(prefs.getString("identities", "[]") ?: "[]")
        val fresh = (0 until array.length()).mapNotNull { i ->
            val o = array.getJSONObject(i)
            val time = o.getLong("time")
            if (!YouTubeHistoryRules.fresh(time, now)) null else Identity(o.getString("brandId"), time,
                YouTubeConnection(o.getString("id"), o.getString("title"), YouTubeApiRules.avatar(o.optString("avatar"))))
        }
        if (fresh.size != array.length()) writeIdentities(fresh)
        return fresh
    }
    private fun writeIdentities(rows: List<Identity>) {
        val array = JSONArray()
        rows.forEach { (brandId, time, channel) -> array.put(JSONObject().put("brandId", brandId).put("time", time)
            .put("id", channel.id).put("title", channel.title).put("avatar", channel.avatarUrl ?: "")) }
        check(prefs.edit().putString("identities", array.toString()).commit())
    }
    fun identity(brandId: String, channelId: String?, now: Long = System.currentTimeMillis()): YouTubeConnection? = synchronized(lock) {
        identities(now).firstOrNull { it.brandId == brandId && it.channel.id == channelId }?.channel
    }
    fun saveIdentity(brandId: String, channel: YouTubeConnection) = synchronized(lock) {
        val now = System.currentTimeMillis()
        require(YouTubeApiRules.channel(channel.id)?.parameter == "id" && channel.title.isNotBlank())
        writeIdentities(identities(now).filter { it.brandId != brandId } + Identity(brandId, now, channel.copy(avatarUrl = YouTubeApiRules.avatar(channel.avatarUrl.orEmpty()))))
    }
    private data class Row(val brandId: String, val metrics: YouTubeMetrics)
    private fun write(rows: List<Row>) {
        val array = JSONArray()
        rows.forEach { (brand, m) -> array.put(JSONObject().put("brandId", brand).put("channelId", m.channelId)
            .put("title", m.title).put("recordedAt", m.recordedAt).put("subscribers", m.subscribers ?: JSONObject.NULL)
            .put("views", m.views ?: JSONObject.NULL).put("videos", m.videos ?: JSONObject.NULL)) }
        check(prefs.edit().putString("rows", array.toString()).commit()) { "Não foi possível salvar o histórico YouTube." }
    }
    private fun readFresh(now: Long): List<Row> {
        val array = JSONArray(prefs.getString("rows", "[]") ?: "[]")
        val fresh = (0 until array.length()).mapNotNull { index ->
            val o = array.getJSONObject(index)
            val time = o.getLong("recordedAt")
            if (!YouTubeHistoryRules.fresh(time, now)) null else {
                fun count(key: String) = YouTubeHistoryRules.count(o.optString(key, ""))
                Row(o.getString("brandId"), YouTubeMetrics(o.getString("channelId"), o.getString("title"), time,
                    count("subscribers"), count("views"), count("videos")))
            }
        }
        if (fresh.size != array.length()) write(fresh)
        return fresh
    }
    fun load(brandId: String, channelId: String?, now: Long = System.currentTimeMillis()): List<YouTubeMetrics> = synchronized(lock) {
        readFresh(now).filter { it.brandId == brandId && it.metrics.channelId == channelId }.map { it.metrics }.sortedBy { it.recordedAt }
    }
    fun append(brandId: String, channelId: String, metrics: YouTubeMetrics): List<YouTubeMetrics> = synchronized(lock) {
        val now = System.currentTimeMillis()
        require(metrics.channelId == channelId && YouTubeHistoryRules.fresh(metrics.recordedAt, now))
        val rows = readFresh(now)
        val brandRows = (rows.filter { it.brandId == brandId && it.metrics.channelId == channelId } + Row(brandId, metrics))
            .distinctBy { it.metrics.recordedAt }.sortedBy { it.metrics.recordedAt }.takeLast(60)
        write(rows.filter { it.brandId != brandId } + brandRows)
        brandRows.map { it.metrics }
    }
    fun clear(brandId: String) = synchronized(lock) { write(readFresh(System.currentTimeMillis()).filter { it.brandId != brandId }); writeIdentities(identities(System.currentTimeMillis()).filter { it.brandId != brandId }) }
    fun pruneExpired() = synchronized(lock) { readFresh(System.currentTimeMillis()); identities(System.currentTimeMillis()); Unit }
}
