package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class EndingDefaultsTest {
    private val defaults = EndingDefaults(laugh = EndingLaughLibrary.Entry("audio", "Gargalhada", 5000L))
    private fun clip(ms: Long) = Clip(uri = "video", title = "Trecho", sourceDurationMs = ms)

    @Test fun fourChoices() {
        for (video in listOf(false, true)) for (laugh in listOf(false, true)) {
            val tail = if (video) listOf(clip(4000L)) else emptyList()
            val project = VideoProject(clips = listOf(clip(10000L)) + tail)
            val result = requireNotNull(defaults.applyLaugh(project, tail.size, laugh))
            assertEquals(project.clips, result.clips)
            assertEquals(if (video) 14000L else 10000L, result.durationMs)
            if (laugh) {
                val track = result.audioTracks.single()
                assertEquals(7000L, track.startMs)
                assertEquals(3000L, track.durationMs)
                assertEquals(.55f, track.volume, .001f)
            } else assertTrue(result.audioTracks.isEmpty())
        }
    }

    @Test fun shortContentAndLongOutro() {
        val project = VideoProject(clips = listOf(clip(900L), clip(8000L)))
        val track = requireNotNull(defaults.applyLaugh(project, 1, true)).audioTracks.single()
        assertEquals(0L, track.startMs)
        assertEquals(900L, track.durationMs)
        assertNull(EndingDefaults().applyLaugh(project, 1, true))
    }
}
