package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ChannelCacheRulesTest {
    @Test fun failureExpiresAtBoundary() {
        assertTrue(ChannelCacheRules.fresh(60_999, 1_000, ChannelCacheRules.FAILURE_TTL_MS))
        assertFalse(ChannelCacheRules.fresh(61_000, 1_000, ChannelCacheRules.FAILURE_TTL_MS))
    }
    @Test fun analyticsExpiresAtBoundary() {
        assertTrue(ChannelCacheRules.fresh(120_999, 1_000, ChannelCacheRules.ANALYTICS_TTL_MS))
        assertFalse(ChannelCacheRules.fresh(121_000, 1_000, ChannelCacheRules.ANALYTICS_TTL_MS))
    }
    @Test fun invalidTimesAreRejected() {
        assertFalse(ChannelCacheRules.fresh(1, 2, 100))
        assertFalse(ChannelCacheRules.fresh(1, -1, 100))
        assertFalse(ChannelCacheRules.fresh(1, 1, 0))
    }
    @Test fun dimensionsAreIsolated() {
        assertNotEquals(ChannelCacheRules.imageKey("https://example.com/image", 128), ChannelCacheRules.imageKey("https://example.com/image", 640))
    }
}
