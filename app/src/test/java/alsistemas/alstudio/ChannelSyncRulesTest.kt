package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ChannelSyncRulesTest {
    private val now = 10_000_000L
    private val minute = ChannelSyncRules.MINUTE
    @Test fun manualModeNeverAutoFetches() {
        assertFalse(ChannelSyncRules.due(0, now, null, null))
        assertFalse(ChannelSyncRules.due(1, now, null, null))
    }
    @Test fun cacheAndAttemptsBothThrottle() {
        for (interval in listOf(15, 30, 60, 360)) {
            val t = now - interval * minute
            assertTrue(ChannelSyncRules.due(interval, now, null, null))
            assertTrue(ChannelSyncRules.due(interval, now, t, t))
            assertFalse(ChannelSyncRules.due(interval, now, t + 1, t))
            assertFalse(ChannelSyncRules.due(interval, now, t, t + 1))
        }
    }
    @Test fun clockRollbackDoesNotCauseRetryStorm() {
        assertFalse(ChannelSyncRules.due(15, now, now + 1, null))
        assertFalse(ChannelSyncRules.due(15, now, null, now + 1))
    }
    @Test fun manualRefreshRespectsOneMinute() {
        assertTrue(ChannelSyncRules.manualDue(now, null, null))
        assertTrue(ChannelSyncRules.manualDue(now, now - minute, now - minute))
        assertFalse(ChannelSyncRules.manualDue(now, now - minute + 1, null))
        assertFalse(ChannelSyncRules.manualDue(now, null, now - minute + 1))
        assertFalse(ChannelSyncRules.manualDue(now, null, now + 1))
    }
}
