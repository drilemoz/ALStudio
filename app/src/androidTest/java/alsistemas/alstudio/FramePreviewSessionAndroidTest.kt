package alsistemas.alstudio

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29)
class FramePreviewSessionAndroidTest {
    @Test fun previewKeepsPrivateOriginalAndSaveRetainsFullResolution() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val session = FramePreviewSession(app)
        val name = "alstudio-preview-test-${UUID.randomUUID()}.png"
        val target = FrameCaptureTarget("test", 0)
        val job = FrameSnapshotJob(VideoProject(), 0, 720, target, true)
        val bitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.rgb(10, 90, 180))
        var published: Uri? = null
        try {
            val preview = session.cacheFrame(bitmap, job)
            assertEquals(1080, preview.width)
            assertEquals(1920, preview.height)
            assertTrue(maxOf(preview.bitmap.width, preview.bitmap.height) <= 960)
            assertEquals(Color.rgb(10, 90, 180), preview.bitmap.getPixel(0, 0))
            assertTrue(bitmap.isRecycled)
            app.contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Images.Media._ID),
                "${MediaStore.Images.Media.DISPLAY_NAME}=?", arrayOf(name), null)?.use {
                assertEquals(0, it.count)
            }
            published = session.save(name, FrameTreatment())
            val image = app.contentResolver.openInputStream(requireNotNull(published))?.use {
                BitmapFactory.decodeStream(it)
            } ?: error("PNG não encontrado")
            try {
                assertEquals(1080, image.width)
                assertEquals(1920, image.height)
                assertEquals(Color.rgb(10, 90, 180), image.getPixel(0, 0))
            } finally { image.recycle() }
            preview.bitmap.recycle()
        } finally {
            session.close()
            published?.let { app.contentResolver.delete(it, null, null) }
        }
        assertTrue(runCatching { session.save(name, FrameTreatment()) }.isFailure)
    }

    @Test fun discardedSessionDoesNotPublish() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val session = FramePreviewSession(app)
        session.close()
        val bitmap = Bitmap.createBitmap(40, 20, Bitmap.Config.ARGB_8888)
        val job = FrameSnapshotJob(VideoProject(), 0, 720, FrameCaptureTarget("test", 0), true)
        assertTrue(runCatching { session.cacheFrame(bitmap, job) }.isFailure)
        assertTrue(bitmap.isRecycled)
    }
}
