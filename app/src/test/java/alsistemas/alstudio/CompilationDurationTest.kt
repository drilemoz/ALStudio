package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class CompilationDurationTest {
    @Test fun displaysMinutesAndSeconds() {
        assertEquals("8 min 0 s", compilationDuration(30L * 16_000L))
        assertEquals("1 min 5 s", compilationDuration(65_999L))
        assertEquals("0 min 0 s", compilationDuration(-1L))
    }
}
