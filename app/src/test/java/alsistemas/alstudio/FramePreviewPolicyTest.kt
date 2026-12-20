package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FramePreviewPolicyTest {
    @Test fun samplesLargePortraitAndLandscapeWithoutReducingSmallImages() {
        assertEquals(1, FramePreviewPolicy.sampleSize(640, 360))
        assertEquals(1, FramePreviewPolicy.sampleSize(540, 960))
        assertEquals(2, FramePreviewPolicy.sampleSize(1080, 1920))
        assertEquals(2, FramePreviewPolicy.sampleSize(1920, 1080))
        assertEquals(4, FramePreviewPolicy.sampleSize(3840, 2160))
        for (edge in listOf(1, 960, 961, 1080, 1920, 1921, 8192, Int.MAX_VALUE)) {
            val sample = FramePreviewPolicy.sampleSize(edge, edge)
            assertTrue((edge.toLong() + sample - 1L) / sample <= FramePreviewPolicy.MAX_PREVIEW_EDGE)
            assertEquals(0, sample and (sample - 1))
        }
    }
}
