package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class LocalizedBlurTest {
    @Test fun normalizesReversedCornersAndClamps() {
        val value = requireNotNull(LocalizedBlur(1.1f,.8f,-.1f,.2f,2f).safe())
        assertEquals(0f,value.left,0f)
        assertEquals(1f,value.right,0f)
        assertEquals(.2f,value.top,0f)
        assertEquals(.8f,value.bottom,0f)
        assertEquals(1f,value.strength,0f)
    }
    @Test fun rejectsInvalidOrTinyArea() {
        assertNull(LocalizedBlur(Float.NaN,0f,1f,1f).safe())
        assertNull(LocalizedBlur(.5f,0f,.501f,1f).safe())
        assertNull(LocalizedBlur(0f,0f,1f,1f,Float.POSITIVE_INFINITY).safe())
    }
    @Test fun strengthIncreasesTapDistance() {
        assertTrue(LocalizedBlur(0f,0f,1f,1f,1f).sampleStep() >
            LocalizedBlur(0f,0f,1f,1f,.1f).sampleStep())
    }
}
