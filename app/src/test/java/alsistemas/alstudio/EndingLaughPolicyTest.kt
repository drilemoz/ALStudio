package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class EndingLaughPolicyTest {
    private val project = VideoProject(clips = listOf(
        Clip(uri = "video1", title = "Parte 1", sourceDurationMs = 5000L),
        Clip(uri = "video2", title = "Parte 2", sourceDurationMs = 5000L)))
    private val uri = "content://alsistemas.alstudio.diagnostics/project_media/laugh_library_v1/audio/risada.mp3"

    @Test fun alignsToEndWithoutLengtheningVideo() {
        assertEquals(EndingLaughPolicy.Window(7000L, 3000L),
            EndingLaughPolicy.window(10000L, 5000L, EndingLaughPolicy.DEFAULT_MS))
        assertEquals(EndingLaughPolicy.Window(9000L, 1000L),
            EndingLaughPolicy.window(10000L, 1000L, 3000L))
        assertEquals(EndingLaughPolicy.Window(0L, 1000L),
            EndingLaughPolicy.window(1000L, 5000L, 3000L))
        assertNull(EndingLaughPolicy.window(0L, 5000L, 3000L))
        assertNull(EndingLaughPolicy.window(10000L, 200L, 3000L))
        assertNull(EndingLaughPolicy.window(10000L, 5000L, 200L))
    }

    @Test fun preservesProjectAndUsesExportableTrack() {
        val existing = project.copy(audioTracks = listOf(
            AudioTrack("content://music", "Trilha", 0L, 10000L)))
        val next = EndingLaughPolicy.attach(existing, uri, "risada.mp3", 6000L, 3000L, .55f)!!
        assertEquals(existing, next.copy(audioTracks = next.audioTracks.dropLast(1)))
        val track = next.audioTracks.last()
        assertEquals(7000L, track.startMs)
        assertEquals(3000L, track.durationMs)
        assertEquals(0L, track.sourceStartMs)
        assertEquals(.55f, track.volume, 0f)
        assertNull(track.clipId)
        assertEquals(project.durationMs, next.durationMs)
        assertTrue(ExportAudioPolicy.activeExtraTracks(next).any { it.id == track.id })
        assertEquals(track, AudioTrack.read(track.json()))
        assertEquals(next, EndingLaughPolicy.attach(next, uri, "risada.mp3", 6000L, 3000L, .55f))
    }

    @Test fun rejectsInvalidInputs() {
        assertNull(EndingLaughPolicy.attach(project, "", "risada", 6000L, 3000L, .55f))
        assertNull(EndingLaughPolicy.attach(project, uri, "risada", 6000L, 3000L, Float.NaN))
        assertNull(EndingLaughPolicy.attach(project, uri, "risada", 6000L, 3000L, 2f))
    }
}
