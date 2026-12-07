package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class TimelineViewportTest {
    @Test fun fullViewKeepsAllClips() {
        assertEquals(0L..100_000L, TimelineViewport.window(0, 400f, 400f, 100_000L))
    }
    @Test fun scrollingKeepsMarginAndLimitsComposition() {
        val window = TimelineViewport.window(800, 400f, 6400f, 160_000L)
        assertEquals(10_000L..50_000L, window)
        assertTrue(TimelineViewport.intersects(9_000L, 2_000L, window))
        assertFalse(TimelineViewport.intersects(0L, 1_000L, window))
        assertFalse(TimelineViewport.intersects(60_000L, 1_000L, window))
        assertEquals(window, TimelineViewport.window(1199, 400f, 6400f, 160_000L))
    }
    @Test fun endAndEmptyDurationAreClamped() {
        assertEquals(140_000L..160_000L, TimelineViewport.window(6000,400f,6400f,160_000L))
        assertEquals(0L..0L, TimelineViewport.window(0,0f,0f,0L))
    }
}
