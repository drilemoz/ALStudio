package alsistemas.alstudio

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProjectDraftRecoveryAndroidTest {
    @Test fun recoversLegacyBackupAndRejectsStaleWrite() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "editor_draft_test_${UUID.randomUUID()}.json"
        val base = File(context.filesDir, name)
        val store = ProjectDraftRecoveryStore(context, name)
        try {
            val project = VideoProject(title = "Compilação")
            val older = store.requestVersion()
            val current = store.requestVersion()
            store.saveIfCurrent(current, project, null)
            store.saveIfCurrent(older, project.copy(title = "Antigo"), null)
            assertTrue(base.renameTo(File(base.path + ".bak")))
            assertTrue(store.hasStoredDraft())
            assertEquals(project.title, store.load(emptyList())?.project?.title)
            assertTrue(base.exists())
            store.clear()
            store.saveIfCurrent(current, project, null)
            assertFalse(store.hasStoredDraft())
        } finally { store.clear() }
    }
}
