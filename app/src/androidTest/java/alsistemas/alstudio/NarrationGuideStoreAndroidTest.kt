package alsistemas.alstudio

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class NarrationGuideStoreAndroidTest {
    @Test fun persistsAcrossInstancesAndSeparatesProjects() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val id = UUID.randomUUID().toString()
        val other = UUID.randomUUID().toString()
        val prefs = context.getSharedPreferences("narration_guide_progress_v1", Context.MODE_PRIVATE)
        try {
            val progress = NarrationGuideSession(id).advance(false, true, false).advance(true, true, false)
            assertTrue(NarrationGuideStore(context).save(progress))
            assertEquals(progress, NarrationGuideStore(context).load(id))
            assertNull(NarrationGuideStore(context).load(other))
            assertTrue(prefs.edit().putString(id, "invalid").commit())
            assertTrue(runCatching { NarrationGuideStore(context).load(id) }.isFailure)
        } finally { prefs.edit().remove(id).remove(other).commit() }
    }
}
