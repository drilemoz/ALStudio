package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class OperationProgressTest {
    @Test fun interruptedItemIsNeverReplayed() {
        val c = OperationCursor(1000).begin().finish(OperationResult.OK).begin().recover()
        assertEquals(2, c.next)
        assertEquals(1, c.ok)
        assertEquals(1, c.review)
        assertFalse(c.inFlight)
        assertEquals(c, c.recover())
    }
    @Test fun aPauseBetweenFilesDoesNotSkipAnything() {
        val c = OperationCursor(1000).begin().finish(OperationResult.OK)
        assertEquals(c, c.recover())
        assertEquals(1, c.begin().next)
    }
    @Test fun thousandTracksWithMixedResults() {
        var c = OperationCursor(1000)
        repeat(1000) { i ->
            c = c.begin()
            c = when {
                i % 20 == 0 -> c.recover()
                i % 10 == 0 -> c.finish(OperationResult.FAILED)
                else -> c.finish(OperationResult.OK)
            }
        }
        assertEquals(1000, c.next)
        assertEquals(900, c.ok)
        assertEquals(50, c.failed)
        assertEquals(50, c.review)
        assertFalse(c.inFlight)
    }
    @Test fun invalidCheckpointRejected() {
        assertTrue(runCatching { OperationCursor(10, next = 2) }.isFailure)
        assertTrue(runCatching { OperationCursor(1, next = 1, inFlight = true, ok = 1) }.isFailure)
        assertTrue(runCatching { OperationCursor(0).begin() }.isFailure)
    }
    @Test fun remainingTimeIsConservativeAndHandlesUnknowns() {
        assertEquals(3L, estimatedSeconds(11, 5))
        assertEquals(2L, estimatedSeconds(10, 5))
        assertEquals(0L, estimatedSeconds(0, 5))
        assertNull(estimatedSeconds(-1, 5))
        assertNull(estimatedSeconds(10, 0))
        assertEquals(Long.MAX_VALUE, estimatedSeconds(Long.MAX_VALUE, 1))
    }
}
