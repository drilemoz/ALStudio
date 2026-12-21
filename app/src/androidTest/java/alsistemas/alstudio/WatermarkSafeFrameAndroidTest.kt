package alsistemas.alstudio

import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WatermarkSafeFrameAndroidTest {
    @Test fun actualBitmapUsesSafePlacementEvenForLongText() {
        val mark = TextWatermark.aiNotice().copy(text = "Texto comprido de IA ".repeat(4).take(80),
            sizeSp = 36, x = .9f, y = .95f)
        val cue = requireNotNull(mark.toSubtitle(1000L))
        val renderer = WatermarkFrameRenderer()
        for ((w,h) in listOf(720 to 1280, 1280 to 720)) {
            val bitmap = requireNotNull(renderer.render(cue,w,h))
            assertSame(bitmap, renderer.render(cue,w,h))
            val position = WatermarkFramePolicy.place(cue.x, cue.y, bitmap.width,bitmap.height,w,h)
            val half = bitmap.width * position.scale / (2f * w)
            assertTrue(position.centerX - half >= .0399f)
            assertTrue(position.centerX + half <= .9601f)
            assertTrue(position.bottomY <= .8501f)
            assertTrue(position.bottomY - bitmap.height * position.scale / h >= .0599f)
            var nontransparent = 0
            for (y in 0 until bitmap.height) for (x in 0 until bitmap.width)
                if (Color.alpha(bitmap.getPixel(x,y)) > 0) nontransparent++
            assertTrue("Text must actually be rendered", nontransparent > 0)
        }
    }
}
