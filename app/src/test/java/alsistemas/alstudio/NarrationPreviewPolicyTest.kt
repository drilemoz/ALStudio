package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class NarrationPreviewPolicyTest {
    @Test fun trackWindow() {
        val p = NarrationPreviewPolicy
        assertFalse(p.near(7999L, 10000L, 1000L))
        assertTrue(p.near(8000L, 10000L, 1000L))
        assertTrue(p.active(10000L, 10000L, 1000L))
        assertFalse(p.active(11000L, 10000L, 1000L))
        assertFalse(p.near(11000L, 10000L, 1000L))
        assertFalse(p.near(0L, -1L, 1000L))
    }
    @Test fun jumpsStayInProject() {
        assertEquals(0L, NarrationPreviewPolicy.jump(500L, 60000L, false))
        assertEquals(60000L, NarrationPreviewPolicy.jump(55000L, 60000L, true))
        assertEquals(Long.MAX_VALUE, NarrationPreviewPolicy.jump(Long.MAX_VALUE - 10, Long.MAX_VALUE, true))
    }
    @Test fun routeRestoresOnlyWithProject() {
        assertEquals("home", EditorNavigation.restoreRoute("narration_preview", false, "home", "new"))
        assertEquals("narration_mode", EditorNavigation.back("narration_preview", "home", "home", true))
    }
}
