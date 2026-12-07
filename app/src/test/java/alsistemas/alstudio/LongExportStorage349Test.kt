package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class LongExportStorage349Test {
    @Test fun reservesTemporaryAndPublishedCopiesForLongProjects() {
        for (minutes in listOf(5, 10, 20, 30)) {
            for (resolution in listOf(720, 1080)) for (preset in ExportBitratePreset.values()) {
                val duration = minutes * 60000L
                val bytes = duration * (VideoExportQuality.videoBitrateBps(resolution, preset).toLong() + 192000L) / 8000L
                assertEquals(2 * bytes + 96 * 1048576L,
                    VideoExportQuality.minimumFreeBytes(duration, resolution, true, preset))
                assertEquals(bytes + 96 * 1048576L, VideoExportQuality.publicationFreeBytes(bytes))
            }
        }
    }
    @Test fun reservesWithoutOverflow() {
        assertEquals(Long.MAX_VALUE, VideoExportQuality.publicationFreeBytes(Long.MAX_VALUE))
        assertEquals(2L, VideoExportQuality.roundedMiB(1048577L))
        assertEquals(8796093022208L, VideoExportQuality.roundedMiB(Long.MAX_VALUE))
    }
}
