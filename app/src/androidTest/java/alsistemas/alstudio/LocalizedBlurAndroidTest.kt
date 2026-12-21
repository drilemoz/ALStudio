package alsistemas.alstudio

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONObject

@RunWith(AndroidJUnit4::class)
class LocalizedBlurAndroidTest {
    @Test fun previewChangesOnlySelectedPixelsAndPreservesSource() {
        val source = Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888)
        for(y in 0 until 200) for(x in 0 until 200)
            source.setPixel(x,y,if((x+y)%2==0) Color.WHITE else Color.BLACK)
        val region = LocalizedBlur(.25f,.25f,.75f,.75f,.9f)
        val output = LocalizedBlurPreview.render(source,region)
        try {
            assertEquals(Color.WHITE,source.getPixel(100,100))
            assertNotEquals(source.getPixel(100,100),output.getPixel(100,100))
            assertEquals(source.getPixel(10,10),output.getPixel(10,10))
            assertEquals(source.getPixel(190,190),output.getPixel(190,190))
            assertEquals(source.width,output.width)
            assertEquals(source.height,output.height)
        } finally { output.recycle();source.recycle() }
    }
    @Test fun persistsClipAndLegacyDefaultsToNone() {
        val original = Clip(uri="test",title="test",sourceDurationMs=1000,
            localizedBlur=LocalizedBlur(.1f,.2f,.3f,.4f))
        assertEquals(original.localizedBlur,Clip.read(original.json()).localizedBlur)
        val old=JSONObject(original.json().toString()).apply { remove("localizedBlur") }
        assertNull(Clip.read(old).localizedBlur)
    }
}
