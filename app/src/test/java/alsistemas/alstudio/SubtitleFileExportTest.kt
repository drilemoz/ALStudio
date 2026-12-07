package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class SubtitleFileExportTest {
    @Test fun srtOrdersAndFormatsMilliseconds() {
        val cues=listOf(
            SubtitleCue(id="b",text="Segundo",startMs=62_345,endMs=64_000),
            SubtitleCue(id="a",text="Primeiro",startMs=10,endMs=900))
        val actual=SubtitleFileExport.render(cues)
        assertTrue(actual.startsWith("1\n00:00:00,010 --> 00:00:00,900\nPrimeiro\n\n"))
        assertTrue(actual.contains("2\n00:01:02,345 --> 00:01:04,000\nSegundo"))
        assertEquals("Segundo",cues.first().text)
    }

    @Test fun removesRepeatedOrOtherSubtitleExtensions() {
        assertEquals("Piada", SubtitleFileExport.baseName("Piada.SRT.txt"))
        assertEquals("Piada.srt", SubtitleFileExport.Format.SRT.fileName("Piada.txt.srt"))
        assertEquals("Piada.txt", SubtitleFileExport.Format.TXT.fileName("Piada.SRT"))
        assertEquals("Meu vídeo.srt", SubtitleFileExport.Format.SRT.fileName(".srt"))
    }
    @Test fun invalidCuesAreSkipped() {
        val actual=SubtitleFileExport.render(listOf(SubtitleCue(text="Invalida", startMs=10,endMs=10)))
        assertEquals("",actual)
    }
    @Test fun rejectsOversizedUtf8Content() {
        val cues = listOf(SubtitleCue(id="a", text="é".repeat(600_000), startMs=0,endMs=100),
            SubtitleCue(id="b", text="é".repeat(600_000), startMs=100,endMs=200))
        assertTrue(runCatching { SubtitleFileExport.render(cues) }.exceptionOrNull() is IllegalArgumentException)
    }
    @Test fun skipsIntervalsThatEndBeforeOrAtZero() {
        assertEquals("", SubtitleFileExport.render(listOf(SubtitleCue(text="Inválida", startMs=-10,endMs=0))))
    }
    @Test fun bothFileTypesCarryReimportableTimesWithoutTheSameMime() {
        val cue = SubtitleCue(id="a", text="Primeira linha\n\nSegunda linha", startMs=7_610L, endMs=9_260L)
        val types = SubtitleFileExport.Format.entries
        assertEquals(listOf("application/x-subrip", "text/plain"), types.map { it.mimeType })
        assertEquals(listOf("A barata imortal.srt", "A barata imortal.txt"), types.map { it.fileName("A barata imortal") })
        assertEquals("Cena_ Ação.srt", SubtitleFileExport.Format.SRT.fileName("Cena: Ação.srt"))
        assertEquals("Meu vídeo.txt", SubtitleFileExport.Format.TXT.fileName("   "))
        val content = SubtitleFileExport.render(listOf(cue))
        val restored = EditFeatures.parseSrt(content).single()
        assertEquals(cue.startMs, restored.startMs)
        assertEquals(cue.endMs, restored.endMs)
        assertEquals("Primeira linha\nSegunda linha", restored.text)
        assertFalse(SubtitleFileExport.Format.SRT.hasExpectedExtension("ALStudio-legendas.srt.txt"))
        assertTrue(SubtitleFileExport.Format.SRT.hasExpectedExtension("Cópia (1).SRT"))
        assertTrue(SubtitleFileExport.Format.TXT.hasExpectedExtension("Cópia.txt"))
    }
}
