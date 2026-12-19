package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class FrameDecodePolicyTest {
    @Test fun retriesStandardAndDescriptorOnAndroid12() {
        val attempts = FrameDecodePolicy.attempts(31)
        assertEquals(listOf("primary_argb", "primary_standard", "descriptor_argb", "descriptor_standard"),
            attempts.map { it.code })
    }

    @Test fun avoidsApi30OverloadOnOlderDevices() {
        assertEquals(listOf("primary_standard", "descriptor_standard"),
            FrameDecodePolicy.attempts(26).map { it.code })
    }

    @Test fun clampsOnlyOutsideKnownDurationAndKeepsMilliseconds() {
        assertEquals(5_125_000L, FrameDecodePolicy.timeUs(5125L, 7600L))
        assertEquals(7_599_000L, FrameDecodePolicy.timeUs(7600L, 7600L))
        assertEquals(0L, FrameDecodePolicy.timeUs(-1L, 7600L))
        assertEquals(5_125_000L, FrameDecodePolicy.timeUs(5125L, null))
        assertTrue(FrameDecodePolicy.timeUs(Long.MAX_VALUE, null) > 0L)
    }

    @Test fun identifiesStagesWithoutPersistingPaths() {
        FrameFailureKind.entries.forEach { kind ->
            val safe = DiagnosticPrivacy.safeFailure(FrameCaptureFailure(kind).message + " content://media/private")
            assertEquals("NO_MEDIA3_CODE reason=${kind.diagnostic}", safe)
            assertFalse(safe.contains("content://"))
        }
    }
}
