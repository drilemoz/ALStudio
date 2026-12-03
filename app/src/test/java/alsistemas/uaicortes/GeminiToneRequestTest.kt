package alsistemas.uaicortes

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiToneRequestTest {
    private val cues = listOf(
        SubtitleCue(id = "a", text = "Um", startMs = 100, endMs = 400),
        SubtitleCue(id = "b", text = "Dois", startMs = 700, endMs = 900)
    )

    private fun response(rows: String): JSONObject {
        val content = JSONObject().put("parts", JSONArray().put(JSONObject().put("text", rows)))
        return JSONObject().put("candidates", JSONArray().put(JSONObject()
            .put("finishReason", "STOP").put("content", content)))
    }

    @Test fun mapsByIndexAndSkipsUncertainSpeech() {
        val result = GeminiToneRequest.parse(response("""[{"index":1,"tom":"Calma"},{"index":0,"tom":"Indefinido"}]"""), cues)
        assertEquals(mapOf("b" to "Calma"), result)
    }

    @Test fun rejectsDuplicateIndexAndUnsupportedStyle() {
        for (row in listOf("""{"index":0,"tom":"Calma"}""", """{"index":1,"tom":"Outro"}""")) {
            val result = runCatching { GeminiToneRequest.parse(response("""[{"index":0,"tom":"Calma"},$row]"""), cues) }
            assertTrue(result.isFailure)
        }
    }
}
