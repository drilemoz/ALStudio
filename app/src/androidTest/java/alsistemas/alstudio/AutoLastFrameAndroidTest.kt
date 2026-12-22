package alsistemas.alstudio

import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.content.ContentUris
import android.provider.MediaStore
import java.util.UUID
import kotlinx.coroutines.runBlocking
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.filters.SdkSuppress
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29)
class AutoLastFrameAndroidTest {
    @Test fun firstImportCapturesProtectedVideoBeforeEditorAndDoesNotDuplicate(): Unit = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val source = File.createTempFile("first-take-", ".mp4", context.cacheDir)
        val title = "FrameTest" + UUID.randomUUID().toString().replace("-", "").take(20)
        val project = VideoProject(title = title)
        val previousSetting = AutoLastFrame.enabled(context)
        val images = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        fun published(): List<Uri> {
            val result = mutableListOf<Uri>()
            context.contentResolver.query(images, arrayOf(MediaStore.Images.Media._ID),
                "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?", arrayOf("$title%"), null)?.use { cursor ->
                while (cursor.moveToNext()) result.add(ContentUris.withAppendedId(images,cursor.getLong(0)))
            }
            return result
        }
        try {
            instrumentation.context.assets.open("export_smoke_16x9.mp4").use { input ->
                source.outputStream().use { input.copyTo(it) }
            }
            val protected = ProjectMediaCopies.copy(context, Uri.fromFile(source), project.id, ProjectMediaCopies.Kind.VIDEO)
            val clip = Clip(uri=protected.toString(), title="Primeiro vídeo", sourceDurationMs=1600L)
            val draft = project.copy(clips=listOf(clip))
            val progress = mutableListOf<Boolean>()
            AutoLastFrame.setEnabled(context,true)
            val result = AutoLastFrame.captureBeforeEditor(context,draft,listOf(clip)) { progress.add(it) }
            assertEquals(listOf(true,false),progress)
            assertEquals(AutoLastFrame.Result(1,0),result)
            assertEquals("Último quadro capturado e salvo",result.message())
            assertEquals(1,published().size)
            assertEquals(AutoLastFrame.Result(0,0),AutoLastFrame.captureBeforeEditor(context,draft,listOf(clip)))
            assertEquals(1,published().size)
            AutoLastFrame.setEnabled(context,false)
            val another = clip.copy(id=UUID.randomUUID().toString())
            assertEquals(AutoLastFrame.Result(0,0), AutoLastFrame.captureBeforeEditor(context,
                draft.copy(clips=listOf(another)),listOf(another)))
            assertEquals(1,published().size)
        } finally {
            AutoLastFrame.setEnabled(context,previousSetting)
            published().forEach { context.contentResolver.delete(it,null,null) }
            File(context.filesDir,"project_media_v1/${project.id}").deleteRecursively()
            source.delete()
        }
    }

    @Test fun savesSourceSizePngAndCleansUp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val source = File.createTempFile("last-frame-", ".mp4", context.cacheDir)
        try {
            instrumentation.context.assets.open("export_smoke_16x9.mp4").use { input ->
                source.outputStream().use { input.copyTo(it) }
            }
            val clip = Clip(uri=Uri.fromFile(source).toString(),title="Teste",sourceDurationMs=1600L)
            val uri = AutoLastFrame.save(context,"ALStudio teste",1,clip)
            try {
                assertEquals("image/png",context.contentResolver.getType(uri))
                val bitmap = requireNotNull(context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                })
                try {
                    assertEquals(320,bitmap.width)
                    assertEquals(180,bitmap.height)
                    // Fixture 320×180, 24 frames. Verify content as well as dimensions.
                    val reader = MediaMetadataRetriever()
                    try {
                        reader.setDataSource(source.absolutePath)
                        val last = requireNotNull(reader.getFrameAtIndex(23))
                        try {
                            val actual = IntArray(320*180)
                            val expected = IntArray(actual.size)
                            bitmap.getPixels(actual,0,320,0,0,320,180)
                            last.getPixels(expected,0,320,0,0,320,180)
                            assertArrayEquals(expected,actual)
                        } finally { last.recycle() }
                    } finally { reader.release() }
                } finally { bitmap.recycle() }
            } finally { context.contentResolver.delete(uri,null,null) }
        } finally { source.delete() }
    }
}
