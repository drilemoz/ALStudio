package alsistemas.alstudio

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class YouTubeMetricsAndroidTest {
    @Test fun parseAndHideSubscribers() {
        val channel = YouTubeConnection("UC" + "a".repeat(22), "Canal")
        val data = JSONObject("""{"statistics":{"hiddenSubscriberCount":false,"subscriberCount":"1200","viewCount":"1234567890","videoCount":"0"}}""")
        val m = YouTubeMetricsParser.parse(channel, data, 100)
        assertEquals(1200L, m.subscribers!!); assertEquals(1234567890L, m.views!!); assertEquals(0L, m.videos!!)
        data.getJSONObject("statistics").put("hiddenSubscriberCount", true)
        assertNull(YouTubeMetricsParser.parse(channel, data, 100).subscribers)
        data.getJSONObject("statistics").remove("viewCount")
        assertNull(YouTubeMetricsParser.parse(channel, data, 100).views)
    }
    @Test fun separateHistoryAndExpiry() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val file = "yt_metrics_test_${UUID.randomUUID()}"
        val prefs = base.getSharedPreferences(file, Context.MODE_PRIVATE)
        val context = object : ContextWrapper(base) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = prefs
        }
        try {
            val store = YouTubeMetricsStore(context)
            val id = "UC" + "a".repeat(22)
            val time = System.currentTimeMillis()
            store.append("brand1", id, YouTubeMetrics(id, "Canal", time, 100, 200, 3))
            assertEquals(1, store.load("brand1", id).size)
            assertTrue(store.load("brand2", id).isEmpty())
            assertTrue(store.load("brand1", "different").isEmpty())
            assertTrue(store.load("brand1", id, time + YouTubeHistoryRules.MAX_AGE_MS).isEmpty())
            assertEquals("[]", prefs.getString("rows", null))
        } finally { base.deleteSharedPreferences(file) }
    }
}
