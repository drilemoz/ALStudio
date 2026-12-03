package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class OrganizationRulesTest {
    private val song = OrganizationRules.Values("Música", "Artista", "Álbum", "2020", "2/12", "Rock", "original.MP3")
    private fun pattern(folder: String = OrganizationRules.DEFAULT_FOLDER, name: String = OrganizationRules.DEFAULT_NAME) = OrganizationRules.compile(folder, name)
    @Test fun defaultOrganization() {
        assertEquals(listOf("Artista", "2020 - Álbum"), pattern().folderPath(song))
        assertEquals("02 - Música.MP3", pattern().filename(song))
    }
    @Test fun missingFields() {
        val missing = song.copy(artist = "", album = "", year = "", track = "", title = "", genre = "")
        assertEquals(listOf("Artistas desconhecidos", "Sem álbum"), pattern().folderPath(missing))
        assertEquals("original.MP3", pattern().filename(missing))
        assertEquals(emptyList<String>(), pattern("[{ano}]/[{genero}]").folderPath(missing))
    }
    @Test fun customFoldersAndNames() {
        val p = pattern("Coleção/{genero}/{artista}/{album}", "[{ano} - ]{original}[ - {faixa}]")
        assertEquals(listOf("Coleção", "Rock", "Artista", "Álbum"), p.folderPath(song))
        assertEquals("2020 - original - 02.MP3", p.filename(song))
        assertEquals("Personalizado.MP3", p.filename(song, "Personalizado.mp3"))
        assertEquals(emptyList<String>(), pattern("", "{titulo}").folderPath(song))
    }
    @Test fun optionalGroups() {
        val p = pattern("[{ano} - {genero}]/{album}", "[{artista} - {faixa} - ]{titulo}")
        assertEquals(listOf("Álbum"), p.folderPath(song.copy(genre = "")))
        assertEquals("Música.MP3", p.filename(song.copy(track = "")))
        assertEquals(listOf("2020 - Rock", "Álbum"), p.folderPath(song))
    }
    @Test fun invalidPatterns() {
        listOf("../{album}", "/{album}", "{album}/", "{album}//{ano}", "{unknown}", "[{ano}", "[[{ano}]]", "{album}}", "[literal]", "a\\b", "a:b", (1..9).joinToString("/") { "p" }).forEach { assertTrue(it, runCatching { pattern(it) }.isFailure) }
        listOf("", "{titulo}/a", "{titulo}\\a", "{titulo", "{unknown}", "]", "a".repeat(301)).forEach { assertTrue(it, runCatching { pattern("", it) }.isFailure) }
    }
    @Test fun metadataCannotCreatePaths() {
        val evil = song.copy(artist = "../Pasta\\Outra", title = "{album}/a:b?c", album = "..")
        val dirs = pattern().folderPath(evil)
        assertEquals(listOf("Pasta Outra", "2020 - Sem álbum"), dirs)
        assertEquals("02 - {album} a b c.MP3", pattern().filename(evil))
        assertTrue((dirs + pattern().filename(evil)).all(OrganizationRules::isSafeComponent))
    }
    @Test fun byteLimitsAndReservedNames() {
        val long = song.copy(title = "🎵".repeat(200), artist = "é".repeat(500), album = "CON")
        val p = pattern("{artista}/{album}", "{titulo}")
        assertEquals("_CON", p.folderPath(long).last())
        val filename = p.filename(long)
        assertTrue(filename.endsWith(".MP3")); assertTrue(filename.toByteArray(Charsets.UTF_8).size <= 240)
        assertFalse(filename.contains('\uFFFD')); assertTrue(p.folderPath(long).first().toByteArray(Charsets.UTF_8).size <= 240)
        assertEquals("_NUL.MP3", OrganizationRules.safeFilename(song.original, "NUL"))
    }
    @Test fun collisions() {
        val paths = listOf(listOf("Álbum", "Faixa.MP3"), listOf("A\u0301lbum", "faixa.mp3"), listOf("Outro", "faixa.mp3"))
        assertEquals(setOf(OrganizationRules.conflictKey(paths.first())), OrganizationRules.conflicts(paths))
        val fileAsFolder = listOf(listOf("a.mp3"), listOf("A.MP3", "b.mp3"))
        assertEquals(2, OrganizationRules.conflicts(fileAsFolder).size)
    }
    @Test fun presetsAndLargeLibrary() {
        OrganizationRules.presets.forEach { (_, f, n) -> val p = pattern(f,n); assertTrue(p.filename(song).endsWith(".MP3")) }
        val p = pattern("{artista}/{album}", "{titulo}")
        val paths = (1..1000).map { i -> song.copy(title = "Música $i").let { p.folderPath(it) + p.filename(it) } }
        assertEquals(1000, paths.size); assertTrue(OrganizationRules.conflicts(paths).isEmpty())
    }
    @Test fun yearsAndExtensions() {
        assertEquals("1899 - Álbum", pattern().folderPath(song.copy(year="1899")).last())
        assertEquals("Álbum", pattern().folderPath(song.copy(year="0000")).last())
        assertEquals("Música.FLAC", pattern("", "{titulo}").filename(song.copy(original="a.FLAC")))
        assertEquals("Música", pattern("", "{titulo}").filename(song.copy(original="arquivo")))
    }
}
