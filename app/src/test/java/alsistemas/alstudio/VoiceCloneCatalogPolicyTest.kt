package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class VoiceCloneCatalogPolicyTest {
    @Test fun searchesAccentInsensitiveAcrossNameAndEngine() {
        assertTrue(VoiceCloneCatalogPolicy.matches("João Mineiro", "Pocket TTS · português", "joao portugues"))
        assertTrue(VoiceCloneCatalogPolicy.matches("Ávó", "Servidor", "avo"))
        assertFalse(VoiceCloneCatalogPolicy.matches("João", "Local", "maria"))
        assertTrue(VoiceCloneCatalogPolicy.matches("João", "Local", "   "))
    }
    @Test fun validatesNamesBeforePersistence() {
        assertEquals("João", VoiceCloneCatalogPolicy.validName("  João  "))
        assertThrows(IllegalArgumentException::class.java) { VoiceCloneCatalogPolicy.validName("  ") }
        assertThrows(IllegalArgumentException::class.java) { VoiceCloneCatalogPolicy.validName("a".repeat(61)) }
        assertThrows(IllegalArgumentException::class.java) { VoiceCloneCatalogPolicy.validName("a\nb") }
    }
}
