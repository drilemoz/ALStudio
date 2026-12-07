package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NarrationExportLanesTest {
    @Test fun chapterLanesPreserveGapsAndOrder() {
        val spans = (0 until 120).map { NarrationExportLanes.Span(it, it * 30000L, it * 30000L + 25000L) }
        assertEquals(listOf(spans), NarrationExportLanes.pack(spans.reversed()))
    }
    @Test fun overlappingChaptersRetainParallelLanes() {
        val a = NarrationExportLanes.Span(0, 0, 1000)
        val b = NarrationExportLanes.Span(1, 500, 1500)
        val c = NarrationExportLanes.Span(2, 1000, 2000)
        assertEquals(listOf(listOf(a, c), listOf(b)), NarrationExportLanes.pack(listOf(c, b, a)))
    }
    @Test fun envelopeBoundsRemainExclusiveAtRampEdges() {
        val w = listOf(NarrationDucking.Window(1000, 2000))
        assertFalse(NarrationDucking.intersects(w, 0, 800))
        assertTrue(NarrationDucking.intersects(w, 0, 801))
        assertTrue(NarrationDucking.intersects(w, 2299, 2400))
        assertFalse(NarrationDucking.intersects(w, 2300, 2400))
    }
}
