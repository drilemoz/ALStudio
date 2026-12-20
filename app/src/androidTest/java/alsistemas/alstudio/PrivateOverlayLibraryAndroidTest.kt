package alsistemas.alstudio

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

/** Isolated catalog and directory: never remove real user files during the test. */
@RunWith(AndroidJUnit4::class)
class PrivateOverlayLibraryAndroidTest {
    @Test fun namesAndDeletionRespectReferences(): Unit = runBlocking {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val prefix = "overlay-test-${UUID.randomUUID()}"
        val root = File(base.cacheDir, prefix).apply { mkdirs() }
        val prefNames = mutableSetOf<String>()
        val context = object : ContextWrapper(base) {
            override fun getFilesDir(): File = root
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences {
                val key = "$prefix-$name"
                prefNames.add(key)
                return base.getSharedPreferences(key, mode)
            }
            override fun getApplicationContext(): Context = this
        }
        val file = File(root, "overlay_library_v1/${"a".repeat(64)}.png")
        file.parentFile!!.mkdirs()
        file.writeBytes(byteArrayOf(1, 2, 3))
        val uri = "content://${base.packageName}.diagnostics/overlay_library/${file.name}"
        val store = ProjectStore(context)
        val draft = ProjectDraftRecoveryStore(context)
        val backups = ProjectBackupStore(context)
        val refs = OverlayLibraryReferences(context, store, draft, backups)
        val project = VideoProject(title = "Teste biblioteca", overlays = listOf(Overlay(uri, true, 1000)))
        try {
            val pipStore = PipDefaultsStore(context)
            val automatic = PipDefaults(logoId = file.name, automatic = true, opacityPercent = 80)
            assertTrue(pipStore.save(automatic))
            assertEquals(automatic, PipDefaultsStore(context).load())
            assertTrue(refs.scan(emptyList()).getValue(file.name).any { it.source == "Configurações" })
            assertTrue(runCatching { PrivateOverlayLibrary.delete(context, file.name, refs, emptyList()) }.isFailure)
            assertTrue(pipStore.save(PipDefaults()))
            PrivateOverlayLibrary.rename(context, file.name, "  Marca  ")
            assertEquals("Marca", PrivateOverlayLibrary.displayName(context, file))
            assertEquals(OverlayLibraryMetadata(), PrivateOverlayLibrary.metadata(context, file.name))
            PrivateOverlayLibrary.setFavorite(context, file.name, true)
            PrivateOverlayLibrary.setCategory(context, file.name, "  Logos  ")
            PrivateOverlayLibrary.recordSelection(context, file.name)
            val organized = PrivateOverlayLibrary.metadata(context, file.name)
            assertTrue(organized.favorite)
            assertEquals("Logos", organized.category)
            assertTrue(organized.lastUsed > 0L)
            assertArrayEquals(byteArrayOf(1, 2, 3), file.readBytes())
            assertTrue(runCatching { PrivateOverlayLibrary.delete(context, file.name, refs, listOf(project)) }.isFailure)
            store.save(project)
            assertEquals(project.id, refs.scan(emptyList()).getValue(file.name).single().projectId)
            assertTrue(runCatching { PrivateOverlayLibrary.delete(context, file.name, refs, emptyList()) }.isFailure)
            assertTrue(backups.snapshot(project.id, force = true))
            store.delete(project.id)
            assertTrue(refs.scan(emptyList()).getValue(file.name).any { it.source == "Cadastro anterior" })
            assertTrue(refs.scan(emptyList()).getValue(file.name).any { it.source == "Backup local" })
            assertEquals(1, backups.deleteOrphanedSnapshots(emptySet()))
            draft.saveIfCurrent(draft.requestVersion(), project, null)
            assertTrue(runCatching { PrivateOverlayLibrary.delete(context, file.name, refs, emptyList()) }.isFailure)
            draft.clear()
            assertTrue(file.exists())
            // A fresh catalog write rotates away the preceding saved version.
            store.save(VideoProject(title = "Sem mídia"))
            val prefs = context.getSharedPreferences("projects", Context.MODE_PRIVATE)
            val raw = prefs.getString("projects", null)
            prefs.edit().putString("projects", "inválido").commit()
            assertTrue(runCatching { PrivateOverlayLibrary.delete(context, file.name, refs, emptyList()) }.isFailure)
            assertTrue(file.exists())
            prefs.edit().putString("projects", raw).commit()
            PrivateOverlayLibrary.delete(context, file.name, refs, emptyList())
            assertFalse(file.exists())
            assertEquals(OverlayLibraryMetadata(), PrivateOverlayLibrary.metadata(context, file.name))
            assertFalse(context.getSharedPreferences("overlay_library_names", 0).contains(file.name))
        } finally {
            root.deleteRecursively()
            prefNames.forEach { base.deleteSharedPreferences(it) }
        }
    }
}
