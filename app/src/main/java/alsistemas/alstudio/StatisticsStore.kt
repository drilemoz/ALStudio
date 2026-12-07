package alsistemas.alstudio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

internal enum class StatsPlatform(val label: String, val symbol: String, val color: Long) {
    YOUTUBE("YouTube", "▶", 0xFFFF3030), FACEBOOK("Facebook", "f", 0xFF1877F2),
    KWAI("Kwai", "K", 0xFFFF781B), CLAPPER("Clapper", "C", 0xFFED792B),
    TIKTOK("TikTok", "♪", 0xFF242424);
    val audienceLabel get() = if (this == YOUTUBE) "inscritos" else "seguidores"
}

/** Entrada manual cumulativa, não representa dado coletado por API. */
internal data class StatsSnapshot(val platform: StatsPlatform, val recordedAt: Long,
    val audience: Long?, val views: Long?)

internal class StatisticsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("statistics_manual_v1", Context.MODE_PRIVATE)
    fun load(): List<StatsSnapshot> {
        val array = JSONArray(prefs.getString("snapshots", "[]") ?: "[]")
        return List(array.length()) { index ->
            val row = array.getJSONObject(index)
            StatsSnapshot(StatsPlatform.valueOf(row.getString("platform")), row.getLong("recordedAt"),
                if (row.isNull("audience")) null else row.getLong("audience"),
                if (row.isNull("views")) null else row.getLong("views"))
        }.also { rows -> require(rows.all { it.recordedAt > 0 && (it.audience ?: 0) >= 0 &&
            (it.views ?: 0) >= 0 && (it.audience != null || it.views != null) }) }
    }
    fun append(snapshot: StatsSnapshot): List<StatsSnapshot> {
        require(snapshot.recordedAt > 0 && (snapshot.audience ?: 0) >= 0 && (snapshot.views ?: 0) >= 0 &&
            (snapshot.audience != null || snapshot.views != null))
        val rows = (load() + snapshot).groupBy { it.platform }.values.flatMap { list ->
            list.sortedBy { it.recordedAt }.takeLast(60)
        }.sortedBy { it.recordedAt }
        val array = JSONArray()
        rows.forEach { row -> array.put(JSONObject().put("platform", row.platform.name)
            .put("recordedAt", row.recordedAt).put("audience", row.audience ?: JSONObject.NULL)
            .put("views", row.views ?: JSONObject.NULL)) }
        check(prefs.edit().putString("snapshots", array.toString()).commit())
        return rows
    }
}
