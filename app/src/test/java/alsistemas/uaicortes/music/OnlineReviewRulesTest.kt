package alsistemas.uaicortes.music
import org.junit.Assert.*
import org.junit.Test
import alsistemas.uaicortes.music.OnlineReviewRules.Group
class OnlineReviewRulesTest {
    private val old = TagPatch("Crying in the Rain", "a-ha", "East of the Sun, West of the Moon", "1990", track="1/11")
    private val exact = OnlineCandidate("rec", "76df3287-6cda-33eb-8e9a-044b5e15ffdd",old.title,old.artist,old.album,"1990","1",95,267000,releaseType="Album")
    private val live = exact.copy(releaseId="86df3287-6cda-33eb-8e9a-044b5e15ffdd",album="Homecoming",year="2008",track="7",score=100,duration=294000,releaseType="Live")
    @Test fun albumAndDurationBeatScore() { assertEquals(exact,OnlineReviewRules.ranked(listOf(live,exact),old,267000).first()) }
    @Test fun uniquePriority() { assertEquals(exact,OnlineReviewRules.priority(listOf(live,exact),old,267000)) }
    @Test fun ambiguous() { assertNull(OnlineReviewRules.priority(listOf(exact,exact.copy(releaseId=live.releaseId)),old,267000)) }
    @Test fun wrongYear() { assertNull(OnlineReviewRules.priority(listOf(exact.copy(year="2008")),old,267000)) }
    @Test fun wrongTrack() { assertNull(OnlineReviewRules.priority(listOf(exact.copy(track="7")),old,267000)) }
    @Test fun missingTags() { assertNull(OnlineReviewRules.priority(listOf(exact),old.copy(title=""),267000)); assertNull(OnlineReviewRules.priority(listOf(exact),old.copy(album=""),267000)) }
    @Test fun unknownDuration() { assertNull(OnlineReviewRules.priority(listOf(exact),old,0)); assertNull(OnlineReviewRules.priority(listOf(exact.copy(duration=0)),old,267000)) }
    @Test fun lowScoreOrInvalidId() { assertNull(OnlineReviewRules.priority(listOf(exact.copy(score=89)),old,267000)); assertNull(OnlineReviewRules.priority(listOf(exact.copy(releaseId="bad")),old,267000)) }
    @Test fun groups() { assertEquals(Group.PRIORITY,OnlineReviewRules.group(listOf(exact),old,267000,true)); assertEquals(Group.REVIEW,OnlineReviewRules.group(listOf(exact),old,267000,false)); assertEquals(Group.EMPTY,OnlineReviewRules.group(emptyList(),old,267000,true)); assertEquals(Group.LOW,OnlineReviewRules.group(listOf(live),old,267000,true)) }
    @Test fun editionLabels() { assertEquals("",OnlineReviewRules.editionLabel("")); assertEquals("Ao vivo",OnlineReviewRules.editionLabel("Live")); assertEquals("Coletânea",OnlineReviewRules.editionLabel("Compilation")) }
    @Test fun duplicateCandidate() { assertEquals(exact,OnlineReviewRules.priority(listOf(exact,exact),old,267000)); assertEquals(1,OnlineReviewRules.ranked(listOf(exact,exact),old,267000).size) }
    @Test fun largeBatch() { val results=(1..1000).map { OnlineReviewRules.group(if(it%2==0) listOf(exact,live) else listOf(live),old,267000,true) }; assertEquals(500,results.count { it==Group.PRIORITY }); assertEquals(500,results.count { it==Group.LOW }) }
    @Test fun fullEvidence() { val a=OnlineReviewRules.assess(exact,old,267000); assertEquals(100,a.points); assertFalse(a.critical) }
    @Test fun missingEvidence() { val a=OnlineReviewRules.assess(exact,TagPatch(),0); assertEquals(0,a.points); assertTrue(a.weak) }
    @Test fun criticalConflicts() { assertTrue(OnlineReviewRules.assess(live,old,267000).critical); assertTrue(OnlineReviewRules.assess(exact.copy(artist="Outro"),old,267000).critical) }
    @Test fun durationTolerance() { assertEquals(100,OnlineReviewRules.assess(exact,old,270000).points); assertEquals(90,OnlineReviewRules.assess(exact,old,275000).points); assertTrue(OnlineReviewRules.assess(exact,old,278000).critical) }
    @Test fun lowServiceCompetitorStillAmbiguous() { val other=exact.copy(releaseId=live.releaseId,score=70); assertNull(OnlineReviewRules.priority(listOf(exact,other),old,267000)); assertEquals(Group.AMBIGUOUS,OnlineReviewRules.group(listOf(exact,other),old,267000,true)) }
    @Test fun noPunctuationOnlyIdentity() { assertNull(OnlineReviewRules.priority(listOf(exact.copy(title="!!!")),old.copy(title="???"),267000)) }
    @Test fun editionConflictVisible() { val a=OnlineReviewRules.assess(exact.copy(album="Outro",year="2000",track="7"),old,267000); assertEquals(70,a.points); assertEquals(3,a.evidence.count { it.conflict }); assertFalse(a.critical) }
    @Test fun partialMetadataReview() { assertEquals(Group.REVIEW,OnlineReviewRules.group(listOf(exact),old.copy(album="",year="",track=""),267000,true)) }
    @Test fun scoreDoesNotOverrideCriticalMismatch() { val mismatch=exact.copy(artist="Outro",score=100); assertEquals(exact,OnlineReviewRules.ranked(listOf(mismatch,exact),old,267000).first()) }
    @Test fun fiveThousandRows() { val groups=(1..5000).map { OnlineReviewRules.group(listOf(exact,live),old,267000,true) }; assertEquals(5000,groups.count { it==Group.PRIORITY }) }
}
