package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class PocketHandoffPolicyTest {
    @Test fun noSnapshotDoesNotSuggestAllVoices() {
        assertEquals(emptySet<String>(), PocketHandoffPolicy.newVoices(null, listOf("pt::a")))
    }
    @Test fun newIdsOnlyAndNoDuplicates() {
        assertEquals(setOf("pt::b", "pt::c"), PocketHandoffPolicy.newVoices(listOf("pt::a", "pt::removed"), listOf("pt::a", "pt::b", "pt::c", "pt::b")))
    }
    @Test fun emptySnapshotAllowsNewIds() {
        assertEquals(setOf("pt::a"), PocketHandoffPolicy.newVoices(emptyList(), listOf("pt::a")))
    }
    @Test fun replacedVoiceWithSameIdIsNotNew() {
        assertEquals(emptySet<String>(), PocketHandoffPolicy.newVoices(listOf("pt::a"), listOf("pt::a")))
    }
}
