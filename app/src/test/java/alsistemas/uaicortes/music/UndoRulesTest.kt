package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class UndoRulesTest {
    private val h = "a".repeat(64)
    @Test fun onlyFileOperationsReversible() {
        assertTrue(listOf("Copiar","Mover","Renomear").all(UndoRules::reversible))
        assertFalse(listOf("Metadados","Identificar","Desfazer", "").any(UndoRules::reversible))
    }
    @Test fun validEntryIds() {
        assertTrue(UndoRules.validEntryId("12345678-1234-1234-1234-123456789abc-999"))
        assertFalse(UndoRules.validEntryId("../checkpoint")); assertFalse(UndoRules.validEntryId("12345678-1234-1234-1234-123456789abc--1"))
    }
    @Test fun nestedPath() { assertEquals(listOf("Artista","Álbum"),UndoRules.relativeFolders("primary:Music","primary:Music/Artista/Álbum")) }
    @Test fun originalRoot() { assertEquals(emptyList<String>(),UndoRules.relativeFolders("primary:Music","primary:Music")); assertEquals(listOf("Music"),UndoRules.relativeFolders("1234-5678:","1234-5678:Music")) }
    @Test fun parentPath() { assertEquals("primary:Music",UndoRules.parentId("primary:Music/a.mp3")); assertEquals("primary:",UndoRules.parentId("primary:a.mp3")) }
    @Test fun outsideGrantDenied() { assertTrue(runCatching { UndoRules.relativeFolders("primary:Music","primary:Music2") }.isFailure); assertTrue(runCatching { UndoRules.relativeFolders("primary:Music","1234:Music") }.isFailure) }
    @Test fun invalidPathDenied() { assertTrue(runCatching { UndoRules.relativeFolders("primary:Music","primary:Music/../Other") }.isFailure); assertTrue(runCatching { UndoRules.relativeFolders("primary:Music","primary:Music//Other") }.isFailure) }
    @Test fun matchingReceipt() { assertTrue(UndoRules.matches(100,123,h,100,123,h)) }
    @Test fun hashChanged() { assertFalse(UndoRules.matches(100,123,"b".repeat(64),100,123,h)) }
    @Test fun timeChangedOrUnavailable() { assertFalse(UndoRules.matches(100,124,h,100,123,h)); assertFalse(UndoRules.matches(100,0,h,100,0,h)) }
    @Test fun sizeChanged() { assertFalse(UndoRules.matches(101,123,h,100,123,h)); assertFalse(UndoRules.matches(-1,123,h,-1,123,h)) }
    @Test fun malformedHashRejected() { assertFalse(UndoRules.matches(100,123,"x",100,123,"x")); assertFalse(UndoRules.validHash("g".repeat(64))) }
}
