package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class PlaylistRulesTest {
    private fun track(n: Int) = SavedTrack("content://library/tree/1/document/$n", "Música $n")
    @Test fun mergeThousand() { val a=(1..1000).map(::track); assertEquals(a,PlaylistRules.merge(a,a.reversed())) }
    @Test fun rejectsRemote() { assertEquals(listOf(track(1)),PlaylistRules.merge(emptyList(),listOf(track(1),SavedTrack("https://example.org/a","remota")))) }
    @Test fun favoriteToggle() { val t=track(2); assertEquals(listOf(t),PlaylistRules.toggle(emptyList(),t)); assertTrue(PlaylistRules.toggle(listOf(t),t).isEmpty()) }
    @Test fun restorePosition() { val a=(1..1000).map(::track); val c=PlaybackCheckpoint(a,a[899].id,45000,true,2); assertEquals(c,PlaylistRules.restore(c){true}) }
    @Test fun restoreRevoked() { val a=listOf(track(1),track(2)); val c=PlaybackCheckpoint(a,a[0].id,45000,true,1); val r=PlaylistRules.restore(c){it==a[1].id}; assertEquals(a.drop(1),r.tracks); assertEquals(a[1].id,r.selectedId); assertEquals(0L,r.position) }
    @Test fun restoreEmpty() { val a=listOf(track(1)); val r=PlaylistRules.restore(PlaybackCheckpoint(a,a[0].id,9000,false,0)){false}; assertTrue(r.tracks.isEmpty()); assertEquals("",r.selectedId); assertEquals(0L,r.position) }
    @Test fun restoreCorruptModes() { val a=listOf(track(1)); val r=PlaylistRules.restore(PlaybackCheckpoint(a,a[0].id,-50,false,99)){true}; assertEquals(0,r.repeat); assertEquals(0L,r.position) }
    @Test fun nameValidation() { assertEquals("Rock",PlaylistRules.name(" Rock ")); assertTrue(runCatching { PlaylistRules.name("  ") }.isFailure); assertTrue(runCatching { PlaylistRules.name("a\nb") }.isFailure) }
    @Test fun nameUnique() { val a=listOf(SavedPlaylist("a","Rock")); assertTrue(runCatching { PlaylistRules.availableName("rock",a) }.isFailure); assertTrue(runCatching { PlaylistRules.availableName("Favoritos",a) }.isFailure); assertEquals("Rock",PlaylistRules.availableName("Rock",a,"a")) }
    @Test fun bounded() { assertTrue(runCatching { PlaylistRules.merge(emptyList(),(1..10001).map(::track)) }.isFailure) }
}
