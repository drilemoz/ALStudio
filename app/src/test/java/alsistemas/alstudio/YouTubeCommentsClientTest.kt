package alsistemas.alstudio

import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class YouTubeCommentsClientTest {
    private val channel = "UC" + "a".repeat(22)
    private val other = "UC" + "b".repeat(22)
    private val video = "abcdefghijk"
    private fun item(id: String, owner: String = channel, v: String = video, replies: String = "0") =
        """{"snippet":{"channelId":"$owner","videoId":"$v","totalReplyCount":$replies,"topLevelComment":{"id":"$id","snippet":{"authorDisplayName":"Autor","textDisplay":"Texto","publishedAt":"2026-12-07T01:00:00Z"}}}}"""
    @Test fun isolatesAndDeduplicates() = runBlocking {
        val response = JSONObject("""{"nextPageToken":"more","items":[${item("abc")},${item("abc")},${item("other",other)},${item("wrong",v="12345678901")},${item("missing",replies="null")}]}""")
        val client = YouTubeCommentsClient { _, url -> assertTrue(url.contains("videoId=$video")); response }
        val page = client.page("fake",channel,video,null)
        assertEquals(listOf("abc","missing"),page.items.map { it.id })
        assertEquals(3,page.skipped)
        assertEquals("more",page.next)
        assertEquals(0L,page.items[0].replies)
        assertNull(page.items[0].likes)
        assertNull(page.items[1].replies)
    }
    @Test fun rejectsOversizedPage() = runBlocking {
        val response = JSONObject("""{"items":[${(1..51).joinToString(",") { item("id$it") }}]}""")
        val client = YouTubeCommentsClient { _,_ -> response }
        assertTrue(runCatching { client.page("fake",channel,null,null) }.isFailure)
    }
}
