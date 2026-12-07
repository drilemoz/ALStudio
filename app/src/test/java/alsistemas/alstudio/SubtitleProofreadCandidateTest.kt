package alsistemas.alstudio

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleProofreadCandidateTest {
    @Test fun onlyTextThatCanBenefitFromProofreadingIsSent() {
        listOf("", "   ", "50, 60.", "...?!", "♪", "a".repeat(9001)).forEach {
            assertFalse(SubtitleProofreadPolicy.isAutomaticCandidate(it))
        }
        listOf("Não, sô!", "R$ 50", "É", "a".repeat(9000)).forEach {
            assertTrue(SubtitleProofreadPolicy.isAutomaticCandidate(it))
        }
    }
}
