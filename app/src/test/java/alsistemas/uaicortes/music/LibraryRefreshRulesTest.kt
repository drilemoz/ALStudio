package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class LibraryRefreshRulesTest {
    private val today = "2026-11-28"
    @Test fun defaultManual() { assertEquals(LibraryRefreshMode.MANUAL, LibraryRefreshMode.from(null)); assertEquals(LibraryRefreshMode.MANUAL, LibraryRefreshMode.from("invalid")) }
    @Test fun manualSavedDoesNotScan() { assertFalse(shouldScanLibrary(LibraryRefreshMode.MANUAL,true,"2026-11-27",today,false)) }
    @Test fun missingIndexScans() { assertTrue(shouldScanLibrary(LibraryRefreshMode.MANUAL,false,null,today,false)) }
    @Test fun startupScans() { assertTrue(shouldScanLibrary(LibraryRefreshMode.STARTUP,true,today,today,false)) }
    @Test fun dailySameDay() { assertFalse(shouldScanLibrary(LibraryRefreshMode.DAILY,true,today,today,false)) }
    @Test fun dailyNextDay() { assertTrue(shouldScanLibrary(LibraryRefreshMode.DAILY,true,"2026-11-27",today,false)) }
    @Test fun activeNeverScans() { LibraryRefreshMode.entries.forEach { assertFalse(shouldScanLibrary(it,false,null,today,true)); assertFalse(shouldScanLibrary(it,true,null,today,true)) } }
    @Test fun nestedRoot() { assertTrue(documentWithinRoot("primary:Music","primary:Music/Artist/song.mp3")); assertFalse(documentWithinRoot("primary:Music","primary:Music2/song.mp3")) }
    @Test fun volumeRoot() { assertTrue(documentWithinRoot("ABCD:","ABCD:Music/song.m4a")); assertFalse(documentWithinRoot("ABCD:","ABCDE:Music/song.m4a")) }
    @Test fun excludesRootAndEmpty() { assertFalse(documentWithinRoot("primary:Music","primary:Music")); assertFalse(documentWithinRoot("","primary:Music/song.mp3")) }
}
