package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class LibraryCacheRulesTest {
    private val stamp = LibraryStamp("local:1", "Música.m4a", "audio/mp4", 4000, 12345)
    @Test fun sameFile() { assertTrue(stamp.matches(stamp,true,false)) }
    @Test fun forceRead() { assertFalse(stamp.matches(stamp,true,true)) }
    @Test fun changedDate() { assertFalse(stamp.copy(modified=12346).matches(stamp,true,false)) }
    @Test fun changedSize() { assertFalse(stamp.copy(size=4001).matches(stamp,true,false)) }
    @Test fun changedIdentity() { assertFalse(stamp.copy(uri="local:2").matches(stamp,true,false)) }
    @Test fun changedNameOrType() { assertFalse(stamp.copy(name="Outra.m4a").matches(stamp,true,false)); assertFalse(stamp.copy(mime="audio/mpeg").matches(stamp,true,false)) }
    @Test fun unknownStamp() { assertFalse(stamp.copy(size=0).reusable(true)); assertFalse(stamp.copy(modified=0).reusable(true)) }
    @Test fun remoteProvider() { assertFalse(stamp.matches(stamp,false,false)) }
    @Test fun thousandTracksIncremental() {
        val old=(1..1000).map { stamp.copy(uri="local:$it") }.associateBy { it.uri }
        val current=(2..1001).map { stamp.copy(uri="local:$it", modified=if(it==3) 54321 else stamp.modified) }
        assertEquals(998,current.count { row -> old[row.uri]?.let { row.matches(it,true,false) }==true })
        assertEquals(1000,current.size)
        assertFalse(current.any { it.uri=="local:1" })
    }
    @Test fun summary() { assertTrue(ScanStats(998,2,100,true).summary().contains("998 do cache · 2 lidas")) }
}
