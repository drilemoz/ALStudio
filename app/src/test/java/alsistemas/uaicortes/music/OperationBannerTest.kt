package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class OperationBannerTest {
    @Test fun terminalOperationsHiddenEverywhere() {
        for (phase in listOf(OperationPhase.IDLE,OperationPhase.COMPLETE,OperationPhase.CANCELLED)) {
            assertFalse(phase.showBanner(false,false)); assertFalse(phase.showBanner(false,true))
        }
    }
    @Test fun pausedQueueAvailableOutsidePlayer() {
        assertTrue(OperationPhase.PAUSED.showBanner(true,false))
        assertFalse(OperationPhase.PAUSED.showBanner(true,true))
        assertFalse(OperationPhase.PAUSED.showBanner(false,false))
    }
    @Test fun runningAndBlockedRemainVisible() {
        for (phase in listOf(OperationPhase.RUNNING,OperationPhase.BLOCKED)) {
            assertTrue(phase.showBanner(false,false)); assertTrue(phase.showBanner(false,true))
        }
    }
}
