package alsistemas.alstudio

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ExportOrphanCleanupTest {
    @Test fun removesOnlyOwnedArtifacts() {
        val cache = java.nio.file.Files.createTempDirectory("export-recovery").toFile()
        try {
            val id = "12345678-1234-1234-1234-123456789abc"
            val video = File(cache, "alstudio-export-$id.mp4").apply { writeText("partial") }
            val draft = File(cache, "alstudio-frame-draft-$id.png").apply { writeText("partial") }
            val otherDraft = File(cache, "alstudio-frame-draft-user.png").apply { writeText("keep") }
            val frames = File(cache, "alstudio-transition-frames-$id").apply { mkdir() }
            File(frames, "frame.png").writeText("partial")
            val other = File(cache, "alstudio-export-user.mp4").apply { writeText("keep") }
            val project = File(cache, "project.json").apply { writeText("keep") }
            ExportOrphanCleanup.clean(cache)
            assertFalse(draft.exists())
            assertTrue(otherDraft.exists())
            assertFalse(video.exists())
            assertFalse(frames.exists())
            assertTrue(other.exists())
            assertTrue(project.exists())
        } finally { cache.deleteRecursively() }
    }
}
