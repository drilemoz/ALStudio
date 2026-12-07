package alsistemas.alstudio

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CompilationProjectAndroidTest {
    @Test fun persistsCompilationAndDefaultsLegacyToFalse() {
        val json = VideoProject(compilation = true).json()
        assertTrue(VideoProject.read(json).compilation)
        json.remove("compilation")
        assertFalse(VideoProject.read(json).compilation)
    }
}
