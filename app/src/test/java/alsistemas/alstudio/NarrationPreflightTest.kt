package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class NarrationPreflightTest {
    @Test fun coverageIsUnionOfAudibleResolvedIntervals() {
        val tracks = listOf(
            NarrationPreflight.Track(0, 40, 1f, true),
            NarrationPreflight.Track(20, 40, 1f, true),
            NarrationPreflight.Track(90, 20, .5f, true),
            NarrationPreflight.Track(60, 20, 0f, true),
            NarrationPreflight.Track(70, 20, 1f, false))
        val result = NarrationPreflight.inspect(100, 6, tracks)
        assertEquals(70L, result.coveredMs)
        assertEquals(70, result.coveragePercent)
        assertEquals(3, result.activeCount)
        assertEquals(3, result.inactiveCount)
        assertEquals(1, result.clippedCount)
    }
    @Test fun resetPreservesProjectAndMode() {
        val session = NarrationGuideSession("test").advance(false, true, false).copy(guided = false)
        assertEquals(NarrationGuideSession("test", guided = false), session.resetReview())
    }
}
