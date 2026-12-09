package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeShortcutPolicyTest {
    private val policy = HomeShortcutPolicy
    private val defaults = policy.defaults
    @Test fun sanitizedPreferencesRetainAllKnownIds() {
        assertEquals(listOf("music") + defaults.filter { it != "music" }, policy.order(listOf("music", "bad", "music")))
        assertEquals(setOf("music"), policy.hidden(setOf("bad", "more", "music")))
    }
    @Test fun gridRemainsBoundedAndMoreIsAlwaysAvailable() {
        assertEquals(defaults + "more", policy.visible(defaults, emptySet(), 2))
        assertEquals(defaults.take(3) + "more", policy.visible(defaults, emptySet(), 1))
        assertEquals(listOf("more"), policy.visible(defaults, defaults.toSet(), 2))
        assertEquals(defaults.drop(1).take(3) + "more", policy.visible(defaults, setOf("audio"), 1))
        assertEquals(1, policy.rows(0))
        assertEquals(2, policy.rows(9))
    }
    @Test fun reorderingIsBoundedAndKeepsEveryTool() {
        assertEquals(defaults, policy.move(defaults, "audio", -1))
        assertEquals(defaults, policy.move(defaults, "more", 1))
        assertEquals(listOf("audio", "voices", "narration", "video", "music", "compilation", "extract"), policy.move(defaults, "music", -1))
    }
}
