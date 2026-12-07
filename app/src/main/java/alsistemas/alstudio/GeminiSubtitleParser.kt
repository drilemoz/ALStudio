package alsistemas.alstudio

import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

/** Parsing verificável das anotações `word_info` da Interactions API.
 * Não inventa horários quando a resposta não contém marcações por palavra.
 */
internal object GeminiSubtitleParser {
    private data class Word(val text: String,val startMs: Long,val endMs: Long,val speakerId: String?)
    private val abbreviations = setOf("sr.", "sra.", "dr.", "dra.", "prof.", "profa.", "etc.", "ex.")

    private fun endsPhrase(previous: Word, next: Word): Boolean {
        val pause = next.startMs - previous.endMs
        if (pause < 0) return false
        val token = previous.text.trimEnd('”', '»', '"', ')', '’')
        return when {
            token.endsWith('?') || token.endsWith('!') -> true
            token.endsWith("...") || token.endsWith('…') -> pause >= 180L
            token.endsWith('.') -> pause >= 100L && token.length > 2 &&
                token.lowercase() !in abbreviations && !token.dropLast(1).contains('.')
            else -> false
        }
    }

    private fun ms(value: String): Long? {
        if(!value.matches(Regex("[0-9]+(?:\\.[0-9]+)?s"))) return null
        return runCatching { BigDecimal(value.removeSuffix("s"))
            .multiply(BigDecimal(1000)).setScale(0,RoundingMode.HALF_UP).longValueExact() }.getOrNull()
    }

    fun parse(response: JSONObject, totalMs: Long, withSpeakerLabels: Boolean = true): List<SubtitleCue> {
        require(totalMs > 0)
        // Prefixo único por transcrição: Voz 1 de outro projeto não é a mesma pessoa.
        val sessionId = UUID.randomUUID().toString().replace("-", "")
        val words= mutableListOf<Word>()
        val steps=response.optJSONArray("steps")
        if(steps!=null) for(i in 0 until steps.length()) {
            val content=steps.optJSONObject(i)?.optJSONArray("content") ?: continue
            for(j in 0 until content.length()) {
                val annotations=content.optJSONObject(j)?.optJSONArray("annotations") ?: continue
                for(k in 0 until annotations.length()) {
                    val item=annotations.optJSONObject(k) ?: continue
                    if(item.optString("type") != "word_info") continue
                    val word=item.optString("text").trim()
                    val start=ms(item.optString("start_offset"))
                    val end=ms(item.optString("end_offset"))
                    if(word.isNotBlank() && SubtitleWordEffects.wordRanges(word).size==1 &&
                        start!=null && end!=null && end>start && start < totalMs && start>=0) {
                        val clipped=end.coerceAtMost(totalMs)
                        if(clipped > start) {
                            val raw = if (withSpeakerLabels) item.optString("speaker") else ""
                            val speakerId = GeminiDiarizationPolicy.provisionalId(sessionId, raw)
                            words += Word(word.take(70),start,clipped,speakerId)
                        }
                    }
                }
            }
        }
        require(words.isNotEmpty()) {
            "Gemini não devolveu horários por palavra. Nenhuma legenda foi aplicada."
        }
        require(words.size <= 10000) { "Gemini retornou palavras demais." }
        val sorted=words.sortedBy { it.startMs }
        val result=mutableListOf<SubtitleCue>()
        var buffer= mutableListOf<Word>()
        fun flush() {
            if(buffer.isEmpty()) return
            val visible=buffer.joinToString(" ") { it.text }
            val start=buffer.first().startMs
            val end=buffer.last().endMs
            if(end>start && visible.length<=170 && result.size<600) {
                result+=SubtitleCue(text=visible,startMs=start,endMs=end,sizeSp=DEFAULT_SUBTITLE_SIZE_SP,
                    backgroundColor=SubtitleStyles.NO_BACKGROUND,outlineWidth=2,
                    shadowOffsetDp=0,animation=SubtitleAnimations.KARAOKE,
                    wordTimings=buffer.map { SubtitleWordTiming(it.startMs,it.endMs) },
                    speakerId=buffer.first().speakerId)
            }
            buffer=mutableListOf()
        }
        for ((index, word) in sorted.withIndex()) {
            if (buffer.isNotEmpty()) {
                val previous = buffer.last()
                val next = sorted.getOrNull(index + 1)
                val pause = word.startMs - previous.endMs
                val span = word.endMs - buffer.first().startMs
                val length = buffer.sumOf { it.text.length + 1 } + word.text.length
                val endsHere = next == null || next.speakerId != word.speakerId ||
                    next.startMs - word.endMs > 750L || endsPhrase(word, next)
                // A última palavra pode completar a frase, sem sacrificar os limites rígidos.
                val keepTail = endsHere && buffer.size <= 7 && span <= 4200L && length <= 170
                if (word.speakerId != previous.speakerId || endsPhrase(previous, word) ||
                    pause > 750L || length > 170 ||
                    ((buffer.size >= 7 || span > 3600L) && !keepTail)) flush()
            }
            if (result.size >= 600) break
            buffer += word
        }
        flush()
        return result
    }
}
