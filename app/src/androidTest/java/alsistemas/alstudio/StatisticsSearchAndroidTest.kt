package alsistemas.alstudio

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StatisticsSearchAndroidTest {
    @Test fun parsesGroundedResponseOnly() {
        val fixture = JSONObject("""{"candidates":[{"finishReason":"STOP","content":{"parts":[{"thought":true,"text":"hidden"},{"text":"Inscritos: indisponível"}]},"groundingMetadata":{"groundingChunks":[{"web":{"title":"Perfil","uri":"https://youtube.com/@uai"}},{"web":{"uri":"file:///data/local"}}]}}],"usageMetadata":{"totalTokenCount":123}}""")
        val result = StatsSearchPolicy.parse(fixture, StatsSearchPolicy.DEFAULT_MODEL, 100L)
        assertEquals("Inscritos: indisponível", result.text)
        assertEquals(1, result.sources.size)
        assertEquals(123L, result.tokens!!)
        fixture.getJSONArray("candidates").getJSONObject(0).remove("groundingMetadata")
        assertTrue(runCatching { StatsSearchPolicy.parse(fixture, StatsSearchPolicy.DEFAULT_MODEL, 100L) }.isFailure)
    }
    @Test fun buildsSearchRequestWithoutJsonMimeOrCredentials() {
        val body = StatsSearchPolicy.body(StatsProfile(StatsPlatform.YOUTUBE,"Uai","https://youtube.com/@uai"))
        assertTrue(body.getJSONArray("tools").getJSONObject(0).has("google_search"))
        assertFalse(body.getJSONObject("generationConfig").has("responseMimeType"))
        assertFalse(StatsSearchPolicy.safeUrl("https://user:pass@example.com"))
        assertFalse(StatsSearchPolicy.safeUrl("javascript:alert(1)"))
    }
    @Test fun urlContextRequiresSuccessfulReadOfRegisteredProfile() {
        val profile = StatsProfile(StatsPlatform.YOUTUBE, "Uai", "https://youtube.com/@uai")
        val body = StatsSearchPolicy.body(profile, StatsCollectionMode.URL)
        assertEquals(1, body.getJSONArray("tools").length())
        assertTrue(body.getJSONArray("tools").getJSONObject(0).has("url_context"))
        assertFalse(body.getJSONArray("tools").getJSONObject(0).has("google_search"))
        fun parse(url: String, status: String, snake: Boolean = false): StatsSearchResult {
            val entry = JSONObject().put(if (snake) "retrieved_url" else "retrievedUrl", url)
                .put(if (snake) "url_retrieval_status" else "urlRetrievalStatus", status)
            val fixture = JSONObject("""{"candidates":[{"finishReason":"STOP","content":{"parts":[{"text":"Inscritos: indisponível"}]}}]}""")
            fixture.getJSONArray("candidates").getJSONObject(0)
                .put(if (snake) "url_context_metadata" else "urlContextMetadata", JSONObject()
                    .put(if (snake) "url_metadata" else "urlMetadata", org.json.JSONArray().put(entry)))
            return StatsSearchPolicy.parse(fixture, StatsSearchPolicy.DEFAULT_MODEL, 100L, StatsCollectionMode.URL, profile)
        }
        val ok = "URL_RETRIEVAL_STATUS_SUCCESS"
        val result = parse(profile.url, ok)
        assertEquals(StatsCollectionMode.URL, result.mode)
        assertEquals(profile.url, result.sources.single().url)
        assertNull(result.suggestions)
        assertEquals(profile.url + "/", parse(profile.url + "/", ok, true).sources.single().url)
        assertTrue(runCatching { parse(profile.url, "URL_RETRIEVAL_STATUS_ERROR") }.isFailure)
        assertTrue(runCatching { parse("https://youtube.com/@other", ok) }.isFailure)
        assertTrue(runCatching { parse("https://user:pass@youtube.com/@uai", ok) }.isFailure)
        val noMetadata = JSONObject("""{"candidates":[{"finishReason":"STOP","content":{"parts":[{"text":"100 inscritos"}]}}]}""")
        assertTrue(runCatching { StatsSearchPolicy.parse(noMetadata, StatsSearchPolicy.DEFAULT_MODEL, 100L, StatsCollectionMode.URL, profile) }.isFailure)
    }
}
