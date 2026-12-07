package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class SideBrandingTest {
    @Test fun portraitMarginsAreSymmetric() {
        val anchors = requireNotNull(SideBranding.anchors(ExportDestination.HORIZONTAL, VerticalFrameMode.BLUR, 9f/16f))
        assertEquals(1f, anchors.first + anchors.second, .0001f)
        assertTrue(anchors.first < .2f)
        assertNull(SideBranding.anchors(ExportDestination.HORIZONTAL, VerticalFrameMode.CENTER_CROP, 9f/16f))
        assertNull(SideBranding.anchors(ExportDestination.VERTICAL, VerticalFrameMode.FIT, 9f/16f))
        assertNull(SideBranding.anchors(ExportDestination.HORIZONTAL, VerticalFrameMode.FIT, 16f/9f))
    }
    @Test fun logoFitsMargin() {
        val scale = SideBranding.logoScale(.9f, 1f, 16f/9f, .3f)
        val (width, _) = OverlayEditorLogic.dimensions(scale, 1f, 16f/9f)
        assertTrue(width <= .24f + .0001f)
    }
}
