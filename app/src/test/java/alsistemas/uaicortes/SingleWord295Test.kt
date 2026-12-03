package alsistemas.uaicortes

import org.junit.Assert.*
import org.junit.Test

class SingleWord295Test {
    private val caption = SubtitleCue(text = "Quando a saudade", startMs = 100L, endMs = 950L,
        animation = SubtitleAnimations.SINGLE_WORD, animationSpeed = 2f,
        wordTimings = listOf(SubtitleWordTiming(160L, 270L),
            SubtitleWordTiming(300L, 380L), SubtitleWordTiming(500L, 890L)))

    @Test fun showsOnlyCurrentWordAndRespectsSilenceAndBoundaries() {
        val frame: (Long) -> String = { SubtitleAnimations.frame(caption, it).text }
        assertEquals("", frame(100L))
        assertEquals("Quando", frame(160L))
        assertEquals("Quando", frame(270L))
        assertEquals("Quando", frame(299L))
        assertEquals("a", frame(499L))
        val longGap = caption.copy(wordTimings = caption.wordTimings.dropLast(1) + SubtitleWordTiming(501L, 890L))
        assertNull(SubtitleWordEffects.singleWordIndex(longGap, 380L))
        assertEquals("a", frame(300L))
        assertEquals("saudade", frame(889L))
        assertEquals("", frame(890L))
        assertTrue(SubtitleWordEffects.hasIndividualTimes(caption))
        assertNull(SubtitleAnimations.frame(caption, 300L).highlighted)
    }

    @Test fun missingTimesFallbackIsDeterministicWithoutChangingLegacyModes() {
        val cue = caption.copy(wordTimings = emptyList())
        assertFalse(SubtitleWordEffects.hasIndividualTimes(cue))
        assertEquals("Quando", SubtitleAnimations.frame(cue, 100L).text)
        assertEquals("saudade", SubtitleAnimations.frame(cue, 949L).text)
        assertEquals("", SubtitleAnimations.frame(cue, 950L).text)
        assertEquals("Quando a saudade", SubtitleAnimations.frame(
            caption.copy(animation = SubtitleAnimations.KARAOKE_BADGE), 300L).text)
        assertEquals(SubtitleAnimations.SINGLE_WORD, SubtitleAnimations.normalize("single_word"))
    }

    @Test fun singleWordPresetUsesPinkAndUppercase() {
        val preset = SubtitleStudioPresets.recommended.single { it.animation == SubtitleAnimations.SINGLE_WORD }
        assertEquals("upper", preset.textCase)
        assertEquals(16, preset.sizeSp)
        assertEquals(3, preset.outlineWidth)
        assertEquals(SubtitleAppearancePolicy.ROSA_HIGHLIGHT, preset.background)
    }
}
