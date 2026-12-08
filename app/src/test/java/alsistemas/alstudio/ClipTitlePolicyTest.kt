package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ClipTitlePolicyTest {
    @Test fun renamePreservesIdentitySourceTimingAndOtherClips() {
        val clip = Clip(id = "one", uri = "content://video/1", title = "Parte1.mp4", sourceDurationMs = 10000, startMs = 500, endMs = 8000)
        val other = clip.copy(id = "two", title = "Parte2.mp4")
        val project = VideoProject(clips = listOf(clip, other))
        val renamed = ClipTitlePolicy.rename(project, "one", "  Cena inicial  ")!!
        assertEquals(clip.copy(title = "Cena inicial"), renamed.clips.first())
        assertEquals(other, renamed.clips.last())
        assertEquals(renamed, project.copy(clips = listOf(clip.copy(title = "Cena inicial"), other)))
        assertEquals("Cena inicial", VideoProject.read(renamed.json()).clips.first().title)
    }
    @Test fun rejectsInvalidNamesAndMissingClip() {
        val project = VideoProject(clips = listOf(Clip(id = "one", uri = "content://video/1", title = "Original", sourceDurationMs = 1000)))
        assertNull(ClipTitlePolicy.rename(project, "one", " "))
        assertNull(ClipTitlePolicy.rename(project, "one", "a\nb"))
        assertNull(ClipTitlePolicy.rename(project, "one", "a".repeat(121)))
        assertNull(ClipTitlePolicy.rename(project, "missing", "Nome"))
    }
}
