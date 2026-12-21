package alsistemas.alstudio

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class GeminiRequestHintTest {
    @Test fun errorCategoryNeverPublishesRawServerText() {
        val raw = JSONObject("""{"error":{"status":"INVALID_ARGUMENT","message":"Invalid audio.uri: private transcript and api-key"}}""")
        val hint = GeminiRequestHint.from(raw)
        assertEquals(GeminiRequestHint.MEDIA_REFERENCE, hint)
        val issue = SubtitleCloudIssue.from(SubtitleCloudPhase.TRANSCRIBE,
            GeminiHttpException(400, "private transcript and api-key", requestHint = hint))
        assertTrue(issue.diagnostic().contains("hint=media_reference"))
        assertFalse(issue.diagnostic().contains("private"))
        assertFalse(issue.message().contains("api-key"))
        val fault = GeminiRecoveryFault.from(SubtitleCloudException(issue))
        assertEquals(hint, fault.requestHint)
        assertNull(GeminiModelRecovery.alternate(GeminiRecoveryRoute.TRANSCRIBE,
            GeminiTranscriptionRequest.MODEL, fault))
    }
    @Test fun distinguishesInvalidLanguageAndGenericRequest() {
        assertEquals(GeminiRequestHint.LANGUAGE, GeminiRequestHint.from(
            JSONObject("""{"error":{"status":"INVALID_ARGUMENT","message":"Unsupported language_codes"}}""")))
        assertEquals(GeminiRequestHint.INVALID_ARGUMENT, GeminiRequestHint.from(
            JSONObject("""{"error":{"status":"INVALID_ARGUMENT","message":"Unknown"}}""")))
    }
}
