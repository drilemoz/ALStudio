package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class YouTubeChaptersTest {
    @Test fun groupsShortClips() {
        assertEquals(listOf("00:00 A", "00:16 C", "00:32 E"),
            YouTubeChapters.generate(listOf("A.mp4", "B", "C", "D", "E", "F").map { it to 8000L }))
    }
    @Test fun rejectsShortProject() {
        assertTrue(YouTubeChapters.generate(List(3) { "A" to 8000L }).isEmpty())
    }
    @Test fun respectsTailAndSanitizesTitles() {
        assertEquals(listOf("00:00 A B", "00:10 Clipe 2", "00:20 C"),
            YouTubeChapters.generate(listOf("A\nB" to 10000L, "" to 10000L, "C" to 10000L, "D" to 1000L)))
    }
    @Test fun formatsHours() {
        assertEquals("1:00:00 B", YouTubeChapters.generate(listOf("A" to 3600000L, "B" to 10000L, "C" to 10000L))[1])
    }
    @Test fun manualChapterValidation() {
        val good = "00:00 A\n00:10 B\n00:20 C"
        assertNull(YouTubeChapters.validationError(good, 30000))
        assertNotNull(YouTubeChapters.validationError(good, 29999))
        assertNotNull(YouTubeChapters.validationError(good.replace("00:10", "00:09"), 30000))
        assertNotNull(YouTubeChapters.validationError(good.replace("00:00", "00:01"), 30000))
        assertNotNull(YouTubeChapters.validationError(good.replace("00:20", "00:10"), 30000))
        assertNull(YouTubeChapters.validationError("00:00 A\n1:00:00 B\n1:00:10 C", 3620000))
    }
}
