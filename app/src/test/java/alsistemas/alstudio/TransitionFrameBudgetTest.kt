package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransitionFrameBudgetTest {
    @Test fun ordinaryLandscapeIsUnchanged() {
        assertEquals(1920 to 1080, boundedTransitionFrameSize(1920 to 1080, 1080))
    }
    @Test fun wideAndTallFramesAreBounded() {
        assertEquals(2160 to 216, boundedTransitionFrameSize(10800 to 1080, 1080))
        assertEquals(216 to 2160, boundedTransitionFrameSize(1080 to 10800, 1080))
    }
    @Test fun neverUpscalesAndRespectsAbsoluteLimit() {
        assertEquals(120 to 60, boundedTransitionFrameSize(120 to 60, 720))
        assertTrue(boundedTransitionFrameSize(10000 to 10000, 3000).first <= 4096)
    }
}
