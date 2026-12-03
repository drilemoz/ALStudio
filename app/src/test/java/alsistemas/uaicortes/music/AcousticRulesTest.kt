package alsistemas.uaicortes.music
import org.junit.Assert.*
import org.junit.Test

class AcousticRulesTest {
    @Test fun fullDuration() { assertEquals(302,AcousticRules.seconds(301800)); assertEquals(120,AcousticRules.MAX_SECONDS) }
    @Test fun minDuration() { assertTrue(runCatching { AcousticRules.seconds(2000) }.isFailure) }
    @Test fun invalidDuration() { assertTrue(runCatching { AcousticRules.seconds(-1000) }.isFailure); assertTrue(runCatching { AcousticRules.seconds(Long.MAX_VALUE) }.isFailure) }
    @Test fun scoreBounds() { assertEquals(98,AcousticRules.score(.978)); assertEquals(100,AcousticRules.score(1.5)); assertEquals(0,AcousticRules.score(-1.0)); assertEquals(0,AcousticRules.score(Double.NaN)) }
    @Test fun keys() { assertTrue(AcousticRules.validKey("abc-123_X")); assertTrue(!AcousticRules.validKey("")); assertTrue(!AcousticRules.validKey("abc\n123")); assertTrue(!AcousticRules.validKey("abc:123")) }
    @Test fun fingerprint() { assertTrue(AcousticRules.validFingerprint("AQAB".repeat(20)+"-_")); assertTrue(!AcousticRules.validFingerprint("abc")); assertTrue(!AcousticRules.validFingerprint("AQAB".repeat(20)+" ")) }
    @Test fun oldPlanDefaultsToText() { assertEquals(AcousticRules.TEXT,AcousticRules.mode("")); assertEquals(AcousticRules.TEXT,AcousticRules.mode("other")); assertEquals(AcousticRules.AUDIO,AcousticRules.mode("audio")) }
    @Test fun acousticRequiresManualChoice() { val c=OnlineCandidate("rec","rel","T","A","B","2020","1",100,200000,AcousticRules.AUDIO); assertEquals(null,conservativeMatch(listOf(c),"T","A","B",200000)); assertEquals(c.copy(source=AcousticRules.TEXT),conservativeMatch(listOf(c.copy(source=AcousticRules.TEXT)),"T","A","B",200000)) }
}
