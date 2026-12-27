package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class TrimSecondsTest {
    @Test fun formatsShortAndLongTimes() {
        assertEquals("0,00 s", trimSeconds(-5L))
        assertEquals("6,16 s", trimSeconds(6155L))
        assertEquals("1:00,00", trimSeconds(59_999L))
        assertEquals("1:05,20", trimSeconds(65_200L))
    }
}
