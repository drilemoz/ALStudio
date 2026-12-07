package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class SubtitleManualSplitTest {
    @Test fun measuredSplitPreservesTimesAndColors() {
        val cue = SubtitleCue(text = "Uai que beleza", startMs = 0, endMs = 3000,
            speakerId = "a", wordTimings = listOf(SubtitleWordTiming(100, 500), SubtitleWordTiming(700, 1000), SubtitleWordTiming(1400, 2100)),
            wordColors = listOf(SubtitleWordColor(2, 42)))
        val result = SubtitleManualSplit.split(cue, 2)!!
        assertFalse(result.estimated)
        assertEquals("Uai que", result.first.text)
        assertEquals("beleza", result.second.text)
        assertEquals(1400L, result.first.endMs)
        assertEquals(result.first.endMs, result.second.startMs)
        assertEquals(cue.wordTimings, result.first.wordTimings + result.second.wordTimings)
        assertEquals(listOf(SubtitleWordColor(0, 42)), result.second.wordColors)
        assertEquals(cue.speakerId, result.second.speakerId)
        assertNotEquals(result.first.id, result.second.id)
    }
    @Test fun estimatedSplitAndInvalidBoundaries() {
        val cue = SubtitleCue(text = "Uma frase", startMs = 100, endMs = 2100)
        val result = SubtitleManualSplit.split(cue, 1)!!
        assertTrue(result.estimated)
        assertEquals(1100L, result.second.startMs)
        assertTrue(result.second.wordTimings.isEmpty())
        assertNull(SubtitleManualSplit.split(cue, 0))
        assertNull(SubtitleManualSplit.split(cue, 2))
    }
}
