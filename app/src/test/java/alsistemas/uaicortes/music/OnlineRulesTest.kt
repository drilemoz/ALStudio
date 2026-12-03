package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class OnlineRulesTest {
    private val c = OnlineCandidate("rec","release","Tempo Perdido","Legião Urbana","Dois","1986","3",100,300000)
    @Test fun knownTags() { assertEquals("recording:\"Tempo Perdido\" AND artist:\"Legião Urbana\"", OnlineRules.query("x.mp3","Tempo Perdido","Legião Urbana",false,false)) }
    @Test fun filenameParts() { assertEquals("recording:\"Tempo Perdido\" AND artist:\"Legião Urbana\"", OnlineRules.query("Legião Urbana - Tempo Perdido.mp3","","",true,true)) }
    @Test fun filenameTokens() { val q=OnlineRules.query("legiao_urbana_tempo_perdido_128kbps.mp3","","",true,true); assertTrue(q.contains("artist:\"legiao\"")); assertTrue(!q.contains("128")); assertTrue(q.contains("recording:\"tempo\"")) }
    @Test fun quotesEscaped() { assertEquals("recording:\"a\\\"b\\\\c\"", OnlineRules.query("x.mp3","a\"b\\c","",false,true)) }
    @Test fun fillOnly() { val patch=OnlineRules.suggested(c,TagPatch(title="Old",artist="Legião Urbana"),true); assertEquals("",patch.title); assertEquals("Dois",patch.album); assertEquals("",patch.genre); assertEquals("1986",patch.year) }
    @Test fun conflictingAlbum() { val patch=OnlineRules.suggested(c,TagPatch(album="Outra edição"),true); assertEquals("",patch.year); assertEquals("",patch.track); assertEquals("",patch.album) }
    @Test fun replaceExplicit() { val patch=OnlineRules.suggested(c,TagPatch(title="Old",album="Outro"),false); assertEquals("Tempo Perdido",patch.title); assertEquals("Dois",patch.album); assertEquals("1986",patch.year) }
    @Test fun absentNotInvented() { val patch=OnlineRules.suggested(c.copy(year="",track="",album=""),TagPatch(),true); assertEquals("",patch.year); assertEquals("",patch.track); assertEquals("",patch.album) }
    @Test fun uniqueMatch() { assertEquals(c, conservativeMatch(listOf(c),"Tempo Perdido","Legiao Urbana","Dois",299000)) }
    @Test fun ambiguousMatch() { assertEquals(null, conservativeMatch(listOf(c,c.copy(releaseId="other")),"Tempo Perdido","Legião Urbana","Dois",300000)) }
    @Test fun missingOrDurationMismatch() { assertEquals(null,conservativeMatch(listOf(c),"Tempo Perdido","Legião Urbana","",300000)); assertEquals(null,conservativeMatch(listOf(c),"Tempo Perdido","Legião Urbana","Dois",310000)); assertEquals(null,conservativeMatch(listOf(c.copy(score=80)),"Tempo Perdido","Legião Urbana","Dois",300000)) }
    @Test fun validatedFields() { assertEquals("1986",OnlineRules.year("1986-07-10")); assertEquals("",OnlineRules.year("unknown")); assertEquals("",OnlineRules.track("A1")); assertEquals("",OnlineRules.track("0")); assertEquals("6",OnlineRules.track("6")); assertTrue(OnlineRules.validId("76df3287-6cda-33eb-8e9a-044b5e15ffdd")); assertTrue(!OnlineRules.validId("../../file")) }
}
