package alsistemas.alstudio

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class SubtitleTranslationPolicyTest {
    private val cues = listOf(
        SubtitleCue(id = "a", text = "Привет!", startMs = 100L, endMs = 1200L,
            speakerId = "s", wordTimings = listOf(SubtitleWordTiming(100L, 1200L))),
        SubtitleCue(id = "b", text = "Дякую!", startMs = 1400L, endMs = 2100L))
    @Test fun distinctLanguagesAndTranslationKeepPhraseTiming() {
        val result = SubtitleTranslationPolicy.parse(cues, JSONObject(
            """{"languages":["ru","uk"],"translations":[{"n":2,"text":"Obrigado!"},{"n":1,"text":"Olá!"}]}"""
        ), "pt-BR")
        assertEquals("Russo / Ucraniano", SubtitleTranslationPolicy.label(result.languages))
        assertEquals(listOf("Olá!", "Obrigado!"), result.cues.map { it.text })
        assertEquals(cues.map { Triple(it.id, it.startMs, it.endMs) },
            result.cues.map { Triple(it.id, it.startMs, it.endMs) })
        assertEquals("s", result.cues.first().speakerId)
        assertTrue(result.cues.first().wordTimings.isEmpty())
    }
    @Test fun detectOnlyNeverMutatesText() {
        val parsed = SubtitleTranslationPolicy.parse(cues, JSONObject("""{"languages":["und"]}"""), null)
        assertEquals(cues, parsed.cues)
        assertEquals("Não identificado", SubtitleTranslationPolicy.label(parsed.languages))
    }
    @Test(expected = IllegalArgumentException::class)
    fun duplicateIndexRejectedAtomically() {
        SubtitleTranslationPolicy.parse(cues, JSONObject(
            """{"languages":["ru"],"translations":[{"n":1,"text":"Olá"},{"n":1,"text":"Oi"}]}"""
        ), "pt-BR")
    }
}
