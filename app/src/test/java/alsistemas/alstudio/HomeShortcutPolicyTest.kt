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
    @Test fun gridIsOneRowWithoutRedundantCatalogTile() {
        assertEquals(defaults, policy.visible(defaults, emptySet()))
        assertEquals(emptyList<String>(), policy.visible(defaults, defaults.toSet()))
        assertEquals(defaults.drop(1), policy.visible(defaults, setOf("audio")))
        assertEquals(listOf("music", "audio", "voices", "video"), policy.visible(listOf("more", "music"), emptySet()))
    }
    @Test fun migratedPreferencesDropCreationModes() {
        assertEquals(listOf("music", "audio", "voices", "video"), policy.order(listOf("compilation", "music", "narration", "audio")))
        assertEquals(setOf("video"), policy.hidden(setOf("compilation", "narration", "video")))
    }
    @Test fun reorderingIsBoundedAndKeepsEveryTool() {
        assertEquals(defaults, policy.move(defaults, "audio", -1))
        assertEquals(defaults, policy.move(defaults, "more", 1))
        assertEquals(listOf("audio", "voices", "music", "video"), policy.move(defaults, "music", -1))
    }
}
