package alsistemas.alstudio

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CompilationProjectAndroidTest {
    @Test fun outputFormatRoundTripAndLegacyDefaults() {
        val legacy = VideoProject(compilation = true)
        assertEquals(ExportDestination.HORIZONTAL, legacy.outputDestination)
        assertEquals(VerticalFrameMode.BLUR, legacy.outputFrameMode)
        val edited = legacy.copy(outputDestinationId = "VERTICAL", outputFrameModeId = "CENTER_CROP")
        val restored = VideoProject.read(edited.json())
        assertEquals(ExportDestination.VERTICAL, restored.outputDestination)
        assertEquals(VerticalFrameMode.CENTER_CROP, restored.outputFrameMode)
        assertEquals(ExportDestination.ORIGINAL, VideoProject().outputDestination)
        assertEquals(VerticalFrameMode.FIT, VideoProject().outputFrameMode)
    }
    @Test fun persistsCompilationAndDefaultsLegacyToFalse() {
        val json = VideoProject(compilation = true).json()
        assertTrue(VideoProject.read(json).compilation)
        json.remove("compilation")
        assertFalse(VideoProject.read(json).compilation)
    }
}
