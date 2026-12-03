package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class QueueRulesTest {
    @Test fun identificationHasItsOwnQueue() {
        assertTrue(QueueRules.accepts(true,"Identificar"))
        assertFalse(QueueRules.accepts(false,"Identificar"))
        for(mode in listOf("Copiar","Mover","Renomear","Metadados","Desfazer","Backup de tags","Restaurar tags")) {
            assertTrue(QueueRules.accepts(false,mode)); assertFalse(QueueRules.accepts(true,mode))
        }
    }
    @Test fun pausedFileQueueDoesNotBlockResearch() {
        assertTrue(QueueRules.canEnqueue(false,false,false))
        assertFalse(QueueRules.canEnqueue(false,true,false))
    }
    @Test fun activeOtherQueueBlocksNewWorkAndResume() {
        assertFalse(QueueRules.canEnqueue(false,false,true))
        assertFalse(QueueRules.canResume(false,true))
    }
    @Test fun localAnalysisBlocksStart() {
        assertFalse(QueueRules.canEnqueue(true,false,false))
        assertFalse(QueueRules.canResume(true,false))
    }
    @Test fun pausedResearchCanResumeWithoutReplayingFinishedItems() {
        val current = OperationCursor(641).begin().finish(OperationResult.OK).begin()
        val resumed = QueueRules.recover(current,true)
        assertEquals(1,resumed.next); assertEquals(1,resumed.ok); assertFalse(resumed.inFlight)
        assertEquals(1,resumed.begin().next)
    }
    @Test fun fileRecoveryNeverReplaysUncertainItem() {
        val recovered = QueueRules.recover(OperationCursor(641).begin(),false)
        assertEquals(1,recovered.next); assertEquals(1,recovered.review)
    }
    @Test fun queuesHaveIndependentCursors() {
        val files = OperationCursor(641)
        var research = OperationCursor(641)
        repeat(641) { research = research.begin().finish(OperationResult.OK) }
        assertEquals(641,research.ok); assertEquals(0,files.next); assertEquals(0,files.ok)
    }
    @Test fun emptyAndCompletedQueuesAreStable() {
        for(c in listOf(OperationCursor(0),OperationCursor(1).begin().finish(OperationResult.OK))) {
            assertEquals(c,QueueRules.recover(c,true)); assertEquals(c,QueueRules.recover(c,false))
        }
    }
}
