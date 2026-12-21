package alsistemas.alstudio

import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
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
