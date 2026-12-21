package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ExportIntegrityTest {
    @Test fun allowsSmallTimestampDifferences() {
        ExportIntegrity.checkLength(10_000L,9_900L,9_820L)
        ExportIntegrity.checkLength(100L,80L,0L)
        ExportIntegrity.checkLength(60_000L,60_000L,0L)
    }
    @Test fun detectsIncompleteVideoEvenWhenAudioContinues() {
        assertTrue(runCatching { ExportIntegrity.checkLength(24_000L,24_000L,17_000L) }.isFailure)
        assertTrue(runCatching { ExportIntegrity.checkLength(24_000L,8_000L,0L) }.isFailure)
        assertTrue(runCatching { ExportIntegrity.checkLength(1_000_000L,998_000L,0L) }.isFailure)
    }
}
