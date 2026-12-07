package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class LongTimelineNavigationTest {
    @Test fun boundariesUseEditedDurations() {
        val durations = listOf(8_000L, 16_000L, 10_000L)
        assertEquals(listOf(0L, 8_000L, 24_000L), LongTimelineNavigation.starts(durations))
        assertEquals(8_000L, LongTimelineNavigation.previous(durations, 24_000L))
        assertEquals(24_000L, LongTimelineNavigation.next(durations, 8_000L))
        assertEquals(34_000L, LongTimelineNavigation.next(durations, 24_000L))
        assertEquals(0L, LongTimelineNavigation.previous(durations, 0L))
    }
    @Test fun centerClampsToViewport() {
        assertEquals(0, LongTimelineNavigation.centerOffset(0L, 120_000L, 16, 4500))
        assertEquals(2250, LongTimelineNavigation.centerOffset(60_000L, 120_000L, 16, 4500))
        assertEquals(4500, LongTimelineNavigation.centerOffset(120_000L, 120_000L, 16, 4500))
        assertEquals(0, LongTimelineNavigation.centerOffset(60_000L, 120_000L, 1, 0))
    }
}
