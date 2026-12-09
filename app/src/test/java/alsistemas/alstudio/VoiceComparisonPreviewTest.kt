package alsistemas.alstudio

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceComparisonPreviewTest {
    @Test fun borrowedReferenceSurvivesClearReplacementAndClose() {
        val first = File.createTempFile("original-", ".wav")
        val second = File.createTempFile("original-", ".wav")
        try {
            val player = PocketVoicePreview(ownsFile = false)
            player.setFile(first); player.setFile(second)
            assertTrue(first.exists())
            player.clear(); assertTrue(second.exists())
            player.setFile(first); player.close(); assertTrue(first.exists())
        } finally { first.delete(); second.delete() }
    }
    @Test fun defaultOwnerDiscardsOnlyItsTemporaryFiles() {
        val first = File.createTempFile("clone-", ".wav")
        val second = File.createTempFile("clone-", ".wav")
        try {
            val player = PocketVoicePreview()
            player.setFile(first); player.setFile(second)
            assertFalse(first.exists())
            player.close(); assertFalse(second.exists())
        } finally { first.delete(); second.delete() }
    }
}
