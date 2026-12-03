package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class ReferenceRulesTest {
    private fun id(n: Int) = "content://library/tree/1/document/$n"
    private fun track(n: Int) = SavedTrack(id(n), "Música $n", "Artista", "Álbum")
    @Test fun keepsMetadataAndOrder() {
        val before = listOf(track(1), track(2), track(3))
        assertEquals(listOf(track(1), track(2).copy(id=id(9)), track(3)), ReferenceRules.tracks(before,id(2),id(9)))
    }
    @Test fun updatesEveryPlaylistAndFavorites() {
        val lists = listOf(SavedPlaylist("favorites","Favoritos",listOf(track(1))),SavedPlaylist("rock","Rock",listOf(track(1),track(2))))
        val next=ReferenceRules.playlists(lists,id(1),id(9))
        assertEquals(listOf("favorites","rock"),next.map { it.id })
        assertTrue(next.all { it.tracks.first().id==id(9) })
    }
    @Test fun leavesUnrelatedListsUntouched() {
        val before=listOf(track(1),track(2)); assertEquals(before,ReferenceRules.tracks(before,id(5),id(9)))
    }
    @Test fun deduplicatesDestination() {
        val next=ReferenceRules.tracks(listOf(track(9),track(1),track(2)),id(1),id(9))
        assertEquals(listOf(id(9),id(2)),next.map { it.id })
    }
    @Test fun preservesPlaybackCursorOnThousandTracks() {
        val a=(1..1000).map(::track); val c=PlaybackCheckpoint(a,id(900),45000,true,2)
        val next=ReferenceRules.checkpoint(c,id(900),id(2000))
        assertEquals(1000,next.tracks.size); assertEquals(id(2000),next.selectedId); assertEquals(45000L,next.position)
        assertTrue(next.shuffle); assertEquals(2,next.repeat); assertEquals(track(900).title,next.tracks[899].title)
    }
    @Test fun repeatedMovesAndUndo() {
        val original=listOf(track(1)); val moved=ReferenceRules.tracks(original,id(1),id(2)); val again=ReferenceRules.tracks(moved,id(2),id(3))
        assertEquals(original,ReferenceRules.tracks(again,id(3),id(1)))
    }
    @Test fun idempotentReceipt() {
        val a=ReferenceRules.tracks(listOf(track(1)),id(1),id(9)); assertEquals(a,ReferenceRules.tracks(a,id(1),id(9)))
    }
    @Test fun alternateSafGrants() {
        val alt="content://library/tree/other/document/1"; val key={ s:String -> s.substringAfterLast('/') }
        val a=listOf(track(1).copy(id=alt),track(2)); val c=PlaybackCheckpoint(a,alt,5000,false,0)
        val next=ReferenceRules.checkpoint(c,id(1),id(2),key)
        assertEquals(listOf(id(2)),next.tracks.map { it.id }); assertEquals(id(2),next.selectedId); assertEquals(5000L,next.position)
    }
    @Test fun invalidRemoteTargetRejected() {
        assertTrue(runCatching { ReferenceRules.tracks(listOf(track(1)),id(1),"https://example.org") }.isFailure)
    }
    @Test fun noChangeWhenSourceEqualsTarget() {
        val a=listOf(track(1)); assertEquals(a,ReferenceRules.tracks(a,id(1),id(1)))
    }
}
