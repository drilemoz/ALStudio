package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class QualityRulesTest {
    private val full=QualityInput("a",false,false,"Album","1990","Pop","1/10",true,true,true)
    @Test fun complete() { val r=QualityRules.report(listOf(full)); assertEquals(100,r.percent); assertEquals(0,r.reviewCount); assertEquals(4,r.assessed) }
    @Test fun optionalDoesNotReduceScore() { val r=QualityRules.report(listOf(full.copy(year="",genre="",track=""))); assertEquals(100,r.percent); assertEquals(0,r.reviewCount); QualityIssue.optional.forEach { assertEquals(1,r.count(it)) } }
    @Test fun titleAndArtistFlags() { val r=QualityRules.report(listOf(full.copy(titleMissing=true,artistMissing=true))); assertEquals(50,r.percent); assertEquals(1,r.reviewCount); assertTrue(r.matches("a","Sem título")); assertTrue(r.matches("a","Sem artista")) }
    @Test fun coverUnknownNotMissing() { val r=QualityRules.report(listOf(full.copy(cover=null))); assertEquals(100,r.percent); assertEquals(3,r.assessed); assertEquals(0,r.count(QualityIssue.COVER)); assertEquals(1,r.count(QualityIssue.COVER_UNKNOWN)) }
    @Test fun missingCover() { val r=QualityRules.report(listOf(full.copy(cover=false))); assertEquals(75,r.percent); assertTrue(r.matches("a",QualityIssue.REVIEW)) }
    @Test fun emptyReport() { val r=QualityRules.report(emptyList()); assertEquals(null,r.percent); assertEquals(0,r.reviewCount); assertFalse(r.matches("a",QualityIssue.REVIEW)) }
    @Test fun patternDivergencesSeparate() { val r=QualityRules.report(listOf(full.copy(nameMatches=false,folderMatches=false))); assertEquals(100,r.percent); assertEquals(1,r.count(QualityIssue.NAME)); assertEquals(1,r.count(QualityIssue.FOLDER)); assertFalse(r.matches("a",QualityIssue.REVIEW)) }
    @Test fun unknownPath() { val r=QualityRules.report(listOf(full.copy(nameMatches=null,folderMatches=null))); assertEquals(0,r.count(QualityIssue.NAME)); assertEquals(0,r.count(QualityIssue.FOLDER)); assertEquals(1,r.count(QualityIssue.FOLDER_UNKNOWN)) }
    @Test fun relativePaths() { assertEquals(listOf("Artista","Álbum"),QualityRules.relativeFolders("primary:Music","primary:Music/Artista/Álbum/faixa.m4a")); assertEquals(emptyList<String>(),QualityRules.relativeFolders("SD:","SD:faixa.mp3")); assertEquals(null,QualityRules.relativeFolders("primary:Music","primary:Music2/faixa.mp3")); assertEquals(null,QualityRules.relativeFolders("SD:","SD:../faixa.mp3")) }
    @Test fun invalidTrack() { for (track in listOf("0","abc","-2","")) assertEquals(1,QualityRules.report(listOf(full.copy(track=track))).count(QualityIssue.TRACK)) }
    @Test fun thousandTracks() { val r=QualityRules.report((1..1000).map { full.copy(id="$it",track="",album=if(it<=100) "" else "Album",cover=if(it<=50) false else true) }); assertEquals(1000,r.total); assertEquals(100,r.reviewCount); assertEquals(1000,r.count(QualityIssue.TRACK)); assertEquals(96,r.percent); assertTrue(r.matches("100",QualityIssue.REVIEW)); assertFalse(r.matches("101",QualityIssue.REVIEW)) }
    @Test fun refreshedIndex() { val before=QualityRules.report(listOf(full.copy(artistMissing=true))); val after=QualityRules.report(listOf(full)); assertEquals(1,before.reviewCount); assertEquals(0,after.reviewCount); assertFalse(after.matches("a",QualityIssue.REVIEW)) }
    @Test fun placeholdersAreSuggestions() {
        val r=QualityRules.report(listOf(full.copy(title="  UNKNOWN Artist ",artist="Artista")))
        assertEquals(1,r.count(QualityIssue.PLACEHOLDER)); assertEquals(1,r.count(QualityIssue.TEXT_FORMAT))
        assertEquals(100,r.percent); assertEquals(1,r.priorityCount); assertEquals(1,r.tagReviewCount)
        assertTrue(r.matches("a",QualityIssue.PRIORITY)); assertFalse(r.matches("a",QualityIssue.REVIEW))
    }
    @Test fun legitimateTextNotFlagged() {
        val r=QualityRules.report(listOf(full.copy(title="Unknown Pleasures",artist="Joy Division")))
        assertEquals(0,r.count(QualityIssue.PLACEHOLDER)); assertEquals(0,r.count(QualityIssue.TEXT_FORMAT))
    }
    @Test fun inconsistentTrackTotals() {
        for (track in listOf("12/10","2/0","1/x","2/3/4","1/999999999999999"))
            assertEquals(1,QualityRules.report(listOf(full.copy(track=track))).count(QualityIssue.TRACK_FORMAT))
        for (track in listOf("01/10","1"," 2/3 ",""))
            assertEquals(0,QualityRules.report(listOf(full.copy(track=track))).count(QualityIssue.TRACK_FORMAT))
    }
    @Test fun coverSelectionSeparateFromTags() {
        val r=QualityRules.report(listOf(full.copy(id="a",cover=false),full.copy(id="b",cover=null),full.copy(id="c",genre="")))
        assertEquals(setOf("a"),r.ids(QualityIssue.COVER.label)); assertEquals(setOf("c"),r.ids(QualityIssue.TAG_REVIEW))
        assertEquals(setOf("a"),r.ids(QualityIssue.PRIORITY)); assertEquals(1,r.unverifiedCovers)
    }
    @Test fun duplicateCandidatesByDurationAndNormalizedTags() {
        val a=full.copy(title="Canção",artist="João",duration=180000)
        val r=QualityRules.report(listOf(a,a.copy(id="b",title="CANCAO!",artist="JOAO",duration=182000),a.copy(id="c",duration=185000),a.copy(id="d",artist="Outro")))
        assertEquals(setOf("a","b"),r.ids(QualityIssue.POSSIBLE_DUPLICATE.label)); assertEquals(100,r.percent)
    }
    @Test fun noCandidatesFromFallbackOrUnknownDuration() {
        val a=full.copy(title="Canção",artist="João",duration=180000)
        val r=QualityRules.report(listOf(a,a.copy(id="b",titleMissing=true),a.copy(id="c",artistMissing=true),a.copy(id="d",duration=0),a.copy(id="e",title="Unknown"),a.copy(id="f",title="Unknown")))
        assertEquals(0,r.count(QualityIssue.POSSIBLE_DUPLICATE))
    }
    @Test fun noSelfDuplicate() {
        val a=full.copy(title="Canção",artist="João",duration=180000)
        assertEquals(0,QualityRules.report(listOf(a,a)).count(QualityIssue.POSSIBLE_DUPLICATE))
    }
    @Test fun manyCandidatesWithoutGroupExpansion() {
        val rows=(0 until 5000).map { full.copy(id="$it",title="Faixa",artist="Artista",duration=180000L+it) }
        val r=QualityRules.report(rows); assertEquals(5000,r.count(QualityIssue.POSSIBLE_DUPLICATE)); assertEquals(0,r.priorityCount)
    }
    @Test fun refreshedCandidatesDisappear() {
        val a=full.copy(title="Canção",artist="João",duration=180000)
        val r=QualityRules.report(listOf(a,a.copy(id="b",title="Outra")))
        assertTrue(r.ids(QualityIssue.POSSIBLE_DUPLICATE.label).isEmpty()); assertTrue(QualityIssue.isFilter(QualityIssue.TAG_REVIEW))
    }
}
