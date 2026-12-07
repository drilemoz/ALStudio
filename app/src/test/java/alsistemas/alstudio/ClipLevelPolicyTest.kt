package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class ClipLevelPolicyTest {
    @Test fun silenceAndQuietStayUnchanged() {
        assertEquals(1f, ClipLevelPolicy.gain(List(144) { 0f }), 0f)
        assertEquals(1f, ClipLevelPolicy.gain(List(144) { 0.07f }), 0f)
    }
    @Test fun loudClipsAreAttenuatedWithoutExcess() {
        assertEquals(0.5f, ClipLevelPolicy.gain(List(144) { 0.28f }), 0.001f)
        assertEquals(0.25f, ClipLevelPolicy.gain(List(144) { 1f }), 0.001f)
    }
    @Test fun silenceDoesNotLowerActiveRms() {
        assertEquals(0.5f, ClipLevelPolicy.gain(List(100) { 0f } + List(44) { 0.28f }), 0.001f)
        assertEquals(1f, ClipLevelPolicy.gain(listOf(Float.NaN, Float.POSITIVE_INFINITY, 0.9f)), 0f)
    }
}
