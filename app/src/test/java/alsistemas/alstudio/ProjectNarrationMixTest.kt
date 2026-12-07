package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ProjectNarrationMixTest {
    private val first = Clip(id = "a", uri = "a", title = "A", sourceDurationMs = 1000L)
    private val second = first.copy(id = "b")
    private val narration = AudioTrack("v", "Voice", startMs = 1100L, durationMs = 400L, volume = 1f, narration = true)
    private val base = VideoProject(clips = listOf(first, second), audioTracks = listOf(narration))

    @Test fun rampCrossesClipBoundaryAndRestoresBase() {
        val mix = ProjectNarrationMix(base)
        assertTrue(mix.active(first, 0L))
        assertTrue(mix.active(second, 1000L))
        assertEquals(.625f, mix.gain(1f, false, 1000L), .0001f)
        assertEquals(.25f, mix.gain(1f, false, 1200L), .0001f)
        assertEquals(.8f, mix.gain(.8f, false, 1800L), .0001f)
    }

    @Test fun ignoresOrdinaryMutedAndRemovedTracksAndSupportsOff() {
        for (project in listOf(base.copy(audioTracks = listOf(narration.copy(narration = false))),
            base.copy(audioTracks = listOf(narration.copy(volume = 0f))), base.copy(audioTracks = emptyList()),
            base.copy(narrationDuckingPercent = 100))) {
            val mix = ProjectNarrationMix(project)
            assertFalse(mix.active(second, 1000L))
            assertEquals(.8f, mix.gain(.8f, false, 1200L), .0001f)
        }
    }

    @Test fun settingsRoundTripAndOldTracksStayUnclassified() {
        val saved = base.copy(narrationDuckingPercent = 40)
        val restored = VideoProject.read(saved.json())
        assertEquals(40, restored.narrationDuckingPercent)
        assertTrue(restored.audioTracks.single().narration)
        val old = saved.json().apply {
            remove("narrationDuckingPercent")
            getJSONArray("audioTracks").getJSONObject(0).remove("narration")
        }
        val legacy = VideoProject.read(old)
        assertEquals(25, legacy.narrationDuckingPercent)
        assertFalse(legacy.audioTracks.single().narration)
    }
}
