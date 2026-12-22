package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test
import alsistemas.alstudio.SharedVideoEditorPolicy.Decision

class SharedVideoEditorPolicyTest {
    private fun decide(prepared: Boolean = false, target: String? = null,
        current: String? = null, exists: Boolean = false, screen: String = "home",
        action: String = "new", busy: Boolean = false, dirty: Boolean = false,
        recovery: Boolean = false) =
        SharedVideoEditorPolicy.decide(prepared, target, current, exists, screen, action, busy, dirty, recovery)

    @Test fun newProjectWaitsForNameAndGalleryRoute() {
        assertEquals(Decision.NEW, decide())
        assertEquals(Decision.WAIT, decide(prepared = true))
        assertEquals(Decision.IMPORT, decide(prepared = true, screen = "media"))
    }

    @Test fun neverDiscardsUnrelatedDraft() {
        assertEquals(Decision.RESOLVE_DRAFT, decide(current = "draft", dirty = true))
        assertEquals(Decision.RESOLVE_DRAFT, decide(target = "other", current = "draft", dirty = true, exists = true))
        assertEquals(Decision.EXISTING, decide(target = "draft", current = "draft", dirty = true))
    }

    @Test fun appendOnlyAfterMatchingProject() {
        assertEquals(Decision.MISSING, decide(target = "missing"))
        assertEquals(Decision.EXISTING, decide(target = "saved", exists = true))
        assertEquals(Decision.WAIT, decide(prepared = true, target = "saved", current = "other", screen = "media", action = "append"))
        assertEquals(Decision.IMPORT, decide(prepared = true, target = "saved", current = "saved", screen = "media", action = "append"))
    }

    @Test fun busyRecoveryAndExportAreProtected() {
        assertEquals(Decision.WAIT, decide(busy = true))
        assertEquals(Decision.WAIT, decide(recovery = true))
        assertEquals(Decision.WAIT, decide(screen = "export"))
    }
}
