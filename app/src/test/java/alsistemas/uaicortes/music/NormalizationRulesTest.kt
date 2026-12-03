package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class NormalizationRulesTest {
    private fun row(id: String, artist: String = "Beyoncé", album: String = "Álbum", year: String = "2000", missing: Boolean = false, editable: Boolean = true) = NameInput(id, artist, album, year, missing, editable)
    private fun artists(vararg rows: NameInput) = NormalizationRules.groups(rows.toList()).filter { it.field == NameField.ARTIST }
    private fun albums(vararg rows: NameInput) = NormalizationRules.groups(rows.toList()).filter { it.field == NameField.ALBUM }
    @Test fun accentsAndCase() { val g=artists(row("1"),row("2","BEYONCE"),row("3")).single(); assertEquals("Beyoncé",g.suggested); assertEquals(listOf("2"),g.changes(g.suggested).map { it.id }) }
    @Test fun userMayChooseOtherSpelling() { val g=artists(row("1"),row("2","BEYONCE"),row("3")).single(); assertEquals(listOf("1","3"),g.changes("BEYONCE").map { it.id }) }
    @Test fun unicodeCanonicalAndWhitespace() { val g=artists(row("1","  Beyonce\u0301  "),row("2","Beyoncé")).single(); assertEquals(listOf("Beyoncé"),g.options); assertEquals(listOf("1"),g.changes(g.suggested).map { it.id }) }
    @Test fun oneDirtyValue() { val g=artists(row("1","  A\u00a0 B ")).single(); assertEquals("A B",g.suggested); assertEquals(1,g.changes(g.suggested).size) }
    @Test fun cleanSingleIgnored() { assertTrue(artists(row("1"),row("2")).isEmpty()) }
    @Test fun punctuationAndDifferentNamesAreNotMerged() { assertTrue(artists(row("1","AC/DC"),row("2","AC DC"),row("3","ACDC"),row("4","AC-DC")).isEmpty()) }
    @Test fun ignoresMissingAndGeneric() { assertTrue(artists(row("1","Beyonce",missing=true),row("2"),row("3","Unknown Artist"),row("4","unknown artist"),row("5","Sem Artista"),row("6","sem artista")).isEmpty()) }
    @Test fun ignoresControlAndEmpty() { assertTrue(artists(row("1","A\u0000"),row("2","a\u0000"),row("3"," "),row("4","!!!")).isEmpty()) }
    @Test fun albumsSeparatedByArtist() { assertTrue(albums(row("1","A","Álbum"),row("2","B","ALBUM")).isEmpty()) }
    @Test fun albumsSeparatedByYear() { assertTrue(albums(row("1",album="Álbum",year="2000"),row("2",album="ALBUM",year="2001"),row("3",album="album",year="")).isEmpty()) }
    @Test fun albumsAllowOrthographicArtistVariants() { val g=albums(row("1",album="Álbum"),row("2","BEYONCE","ALBUM")).single(); assertEquals("2000",g.year); assertEquals(2,g.members.size) }
    @Test fun unsupportedNeverChanged() { val g=artists(row("1"),row("2","BEYONCE",editable=false),row("3","BEYONCE",editable=false)).single(); assertEquals(1,g.eligible); assertEquals(listOf("1"),g.changes(g.suggested).map { it.id }); assertTrue(g.changes("Beyoncé").isEmpty()) }
    @Test fun refusesArbitraryTarget() { val g=artists(row("1"),row("2","BEYONCE")).single(); try { g.changes("Outro"); fail("Alvo fora do grupo") } catch (_: IllegalArgumentException) {} }
    @Test fun deduplicatesIds() { assertTrue(artists(row("1"),row("1","BEYONCE")).isEmpty()) }
    @Test fun deterministicOrder() { val rows=listOf(row("1","Beyonce"),row("2"),row("3","BEYONCE")); assertEquals(NormalizationRules.groups(rows),NormalizationRules.groups(rows.reversed())) }
    @Test fun fiveThousandTracks() { val rows=(1..5000).map { row("$it",if(it%2==0) "Beyoncé" else "BEYONCE",album=if(it%2==0) "Álbum" else "ALBUM") }; val groups=NormalizationRules.groups(rows); assertEquals(2,groups.size); assertEquals(2500,groups.first().changes(groups.first().suggested).size) }
}
