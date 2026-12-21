package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class SubtitleReviewPlaybackPolicyTest {
    private val first = SubtitleCue(id = "first", text = "Привет", startMs = 100, endMs = 900)
    private val last = SubtitleCue(id = "last", text = "Пока", startMs = 2000, endMs = 2900)

    @Test fun windowsKeepExactBoundsOrClampContextToMedia() {
        assertEquals(SubtitleSpeechRange(100, 900), SubtitleReviewPlaybackPolicy.window(first, 3000, false))
        assertEquals(SubtitleSpeechRange(0, 1900), SubtitleReviewPlaybackPolicy.window(first, 3000, true))
        assertEquals(SubtitleSpeechRange(1000, 3000), SubtitleReviewPlaybackPolicy.window(last, 3000, true))
        assertNull(SubtitleReviewPlaybackPolicy.window(last, 2800, true))
        assertNull(SubtitleReviewPlaybackPolicy.window(first.copy(startMs = 900), 3000, false))
        assertNull(SubtitleReviewPlaybackPolicy.window(first.copy(startMs = -1), 3000, false))
    }

    @Test fun navigationStopsAtEdgesAndSkipsInvalidRanges() {
        val list = listOf(first, first.copy(id = "invalid", endMs = 100), last)
        assertEquals(last, SubtitleReviewPlaybackPolicy.adjacent(list, first.id, 1, 3000))
        assertEquals(first, SubtitleReviewPlaybackPolicy.adjacent(list, last.id, -1, 3000))
        assertNull(SubtitleReviewPlaybackPolicy.adjacent(list, first.id, -1, 3000))
        assertNull(SubtitleReviewPlaybackPolicy.adjacent(list, last.id, 1, 3000))
        assertNull(SubtitleReviewPlaybackPolicy.adjacent(list, "missing", 1, 3000))
        assertNull(SubtitleReviewPlaybackPolicy.adjacent(list, first.id, 0, 3000))
    }

    @Test fun bilingualPreviewNeverPairsSplitOrMergedTimes() {
        val translated = first.copy(text = "Olá")
        assertEquals(first.text, SubtitleReviewPlaybackPolicy.original(translated, listOf(first, last)))
        assertNull(SubtitleReviewPlaybackPolicy.original(translated.copy(endMs = 500), listOf(first)))
        assertNull(SubtitleReviewPlaybackPolicy.original(translated.copy(id = "split"), listOf(first)))
        assertNull(SubtitleReviewPlaybackPolicy.original(translated.copy(endMs = last.endMs), listOf(first, last)))
        assertNull(SubtitleReviewPlaybackPolicy.original(translated, null))
    }

    @Test fun speedCyclesWithoutUnsupportedValues() {
        assertEquals(.75f, SubtitleReviewPlaybackPolicy.nextSpeed(1f), 0f)
        assertEquals(.5f, SubtitleReviewPlaybackPolicy.nextSpeed(.75f), 0f)
        assertEquals(1f, SubtitleReviewPlaybackPolicy.nextSpeed(.5f), 0f)
    }
}
