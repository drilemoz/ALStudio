package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class TrimClockTest {
    @Test fun preciseTime() {
        for (v in listOf(0L, 1L, 249L, 250L, 5100L, 59999L, 60001L, 3600123L))
            assertEquals(v, parseTrimClock(trimClock(v)))
        assertEquals(5125L, parseTrimClock("5,125"))
        assertEquals(5010L, parseTrimClock("00:05.01"))
        for (s in listOf("", "-1", "00:60", "1,2345", "1:", "abc")) assertNull(parseTrimClock(s))
    }
}
