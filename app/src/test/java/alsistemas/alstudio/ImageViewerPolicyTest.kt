package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ImageViewerPolicyTest {
    @Test fun sampleSizeLimitsTheDecodedEdgeWithoutChangingOriginal() {
        assertEquals(1, ImageViewerPolicy.sampleSize(720, 1280))
        assertEquals(1, ImageViewerPolicy.sampleSize(2048, 1000))
        assertEquals(2, ImageViewerPolicy.sampleSize(2049, 1000))
        assertEquals(8, ImageViewerPolicy.sampleSize(10000, 8000))
        assertEquals(2, ImageViewerPolicy.sampleSize(1080, 3840))
        assertTrue(runCatching { ImageViewerPolicy.sampleSize(0, 100) }.isFailure)
    }

    @Test fun zoomAndDragStayWithinBounds() {
        assertEquals(1f, ImageViewerPolicy.zoom(.2f), 0f)
        assertEquals(5f, ImageViewerPolicy.zoom(8f), 0f)
        assertEquals(1f, ImageViewerPolicy.zoom(Float.NaN), 0f)
        assertEquals(50f, ImageViewerPolicy.clampOffset(100f, 300f, 200f), .01f)
        assertEquals(-50f, ImageViewerPolicy.clampOffset(-100f, 300f, 200f), .01f)
        assertEquals(0f, ImageViewerPolicy.clampOffset(100f, 200f, 300f), .01f)
        assertEquals(100f, ImageViewerPolicy.clampImagePan(300f, 200f, 400f), .01f)
        assertEquals(0f, ImageViewerPolicy.clampImagePan(20f, 200f, 100f), .01f)
    }
}
