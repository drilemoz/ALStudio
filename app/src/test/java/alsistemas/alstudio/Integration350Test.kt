package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Integration350Test {
    @Test fun previewReservesOneFileAndExportTwo() {
        for (duration in listOf(5_000L, 300_000L, 600_000L, 1_800_000L)) {
            for (resolution in listOf(360, 480, 720, 1080)) {
                for (preset in ExportBitratePreset.values()) {
                    val preview = VideoExportQuality.minimumFreeBytes(duration, resolution, true, preset, false)
                    val export = VideoExportQuality.minimumFreeBytes(duration, resolution, true, preset)
                    assertEquals(export, 2 * preview - VideoExportQuality.MIN_WORKING_SPACE_BYTES)
                    assertTrue(VideoExportQuality.minimumFreeBytes(duration, resolution, false, preset, false) < preview)
                }
            }
        }
    }
    @Test fun previewReserveSaturates() {
        assertEquals(Long.MAX_VALUE, VideoExportQuality.minimumFreeBytes(Long.MAX_VALUE, 1080, true, ExportBitratePreset.MAXIMUM, false))
    }
}
