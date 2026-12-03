package alsistemas.uaicortes.music
import org.junit.Assert.*
import org.junit.Test
class AlbumCoverRulesTest {
    private fun track(id: String, artist: String = "Artista", album: String = "Álbum", year: String = "2020", editable: Boolean = true, missing: Boolean = false) = CoverTrack(id, artist, album, year, missing, editable, null)
    private val a = CoverReading(CoverState.IMAGE, "a")
    private val b = CoverReading(CoverState.IMAGE, "b")
    private val absent = CoverReading(CoverState.MISSING)
    @Test fun missingOnlyByDefault() {
        val album = AlbumCoverRules.report(listOf(track("1"),track("2"),track("3"),track("4")),mapOf("1" to a,"2" to b,"3" to absent)).single()
        assertTrue(album.inconsistent); assertEquals(1,album.missing); assertEquals(1,album.unverified)
        assertEquals(listOf("3"),album.targets("a",false).map { it.track.id })
        assertEquals(listOf("2","3"),album.targets("a",true).map { it.track.id })
    }
    @Test fun noSource() { val g=AlbumCoverRules.report(listOf(track("1")),mapOf("1" to absent)).single(); assertTrue(g.variants.isEmpty()) }
    @Test fun unknownAndUnsupportedNeverEdited() { val g=AlbumCoverRules.report(listOf(track("1"),track("2",editable=false),track("3")),mapOf("1" to a,"2" to absent)).single(); assertTrue(g.targets("a",true).isEmpty()) }
    @Test fun exactArtistAlbumAndYear() { val g=AlbumCoverRules.report(listOf(track("1"),track("2",artist="ARTISTA"),track("3",year=""),track("4",album="Album")),emptyMap()); assertEquals(4,g.size) }
    @Test fun excludeGenericAndMissing() { val g=AlbumCoverRules.report(listOf(track("1",artist="Unknown Artist"),track("2",album="Sem álbum"),track("3",missing=true),track("4",album=""),track("5")),emptyMap()); assertEquals(listOf("5"),g.single().members.map { it.track.id }) }
    @Test fun crossAlbumSameHash() { val g=AlbumCoverRules.report(listOf(track("1"),track("2",album="Outro"),track("3",album="Terceiro")),mapOf("1" to a,"2" to a,"3" to b)); assertEquals(2,g.count { it.shared }); assertTrue(g.all { !it.inconsistent }) }
    @Test fun sameAlbumDoesNotCountAsShared() { val g=AlbumCoverRules.report(listOf(track("1"),track("2")),mapOf("1" to a,"2" to a)).single(); assertFalse(g.shared); assertFalse(g.inconsistent) }
    @Test fun mostFrequentFirst() { val g=AlbumCoverRules.report(listOf(track("1"),track("2"),track("3")),mapOf("1" to a,"2" to b,"3" to b)).single(); assertEquals("b",g.variants.first().hash) }
    @Test fun distinctTrackIds() { val g=AlbumCoverRules.report(listOf(track("1"),track("1")),mapOf("1" to a)).single(); assertEquals(1,g.members.size) }
    @Test fun refuseForeignHash() { val g=AlbumCoverRules.report(listOf(track("1")),mapOf("1" to a)).single(); try { g.targets("foreign",true); fail("Capa externa aceita") } catch (_: IllegalArgumentException) {} }
    @Test fun hashIsSha256() { assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",AlbumCoverRules.hash("abc".toByteArray())) }
    @Test fun fiveThousandTracks() { val rows=(1..5000).map { track("$it",album="Álbum ${it/100}") }; val readings=rows.associate { it.id to if(it.id.toInt()%2==0) a else absent }; val g=AlbumCoverRules.report(rows,readings); assertEquals(2500,g.sumOf { it.missing }); assertEquals(5000,g.sumOf { it.members.size }); assertTrue(g.count { it.shared }>1) }
}
