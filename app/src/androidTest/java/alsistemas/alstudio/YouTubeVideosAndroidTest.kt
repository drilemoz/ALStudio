package alsistemas.alstudio

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class YouTubeVideosAndroidTest {
    private val channel = "UC" + "a".repeat(22)
    @Test fun paginateAndRejectForeignVideos() = runBlocking {
        val first = "abcdefghijk"; val second = "12345678901"
        var calls = 0
        val client = YouTubeVideosClient { _, url ->
            calls++
            when {
                "/channels?" in url -> JSONObject("""{"items":[{"id":"$channel","contentDetails":{"relatedPlaylists":{"uploads":"UUtest"}}}]}""")
                "/playlistItems?" in url && "pageToken=" !in url -> JSONObject("""{"nextPageToken":"abc","items":[{"contentDetails":{"videoId":"$first"}}]}""")
                "/playlistItems?" in url -> JSONObject("""{"items":[{"contentDetails":{"videoId":"$first"}},{"contentDetails":{"videoId":"$second"}}]}""")
                "/videos?" in url -> JSONObject("""{"items":[{"id":"$first","snippet":{"channelId":"$channel","title":"Teste","description":"Descrição oficial"},"contentDetails":{"duration":"PT1M2S"},"status":{"privacyStatus":"public"},"statistics":{"viewCount":"12","likeCount":"0"}},{"id":"$second","snippet":{"channelId":"different"},"status":{"privacyStatus":"public"}}]}""")
                else -> error("Unexpected URL")
            }
        }
        val result = client.collect("unused", channel) {}
        assertEquals(4, calls); assertEquals(2, result.scanned); assertFalse(result.hasMore)
        assertEquals(1, result.videos.size); assertEquals(12L, result.videos.single().views!!)
        assertEquals(0L, result.videos.single().likes!!); assertNull(result.videos.single().comments)
        assertEquals("Descrição oficial", result.videos.single().description)
        assertEquals(62L, result.videos.single().durationSeconds!!)
    }
    @Test fun isolateAndClearHistory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = YouTubeVideosStore(context)
        val brand = UUID.randomUUID().toString()
        val round = YouTubeVideoRound(channel, System.currentTimeMillis(), listOf(YouTubeVideo("abcdefghijk", "Teste", "", null, 2, null, 0)), 1, false)
        try {
            store.append(brand, channel, round)
            assertEquals(listOf(round), store.load(brand, channel))
            val enriched = round.copy(time = round.time - 1, videos = listOf(round.videos.single().copy(description = "Descrição", durationSeconds = 62)))
            store.append(brand, channel, enriched)
            assertEquals(listOf(enriched, round), store.load(brand, channel))
            assertTrue(store.load(brand, "UC" + "b".repeat(22)).isEmpty())
            store.clear(brand); assertTrue(store.load(brand, channel).isEmpty())
        } finally { store.clear(brand) }
    }
}
