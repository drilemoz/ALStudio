package alsistemas.uaicortes.music
import org.junit.Assert.*
import org.junit.Test
class RulesTest {
    @Test fun safeNames(){ assertEquals("a b c.mp3",Rules.fileName("old.mp3","a/b:c.mp3")); assertEquals("Faixa.FLAC",Rules.fileName("old.FLAC","Faixa.flac")); assertEquals("old.mp3",Rules.fileName("old.mp3","..")) }
    @Test fun paths(){ assertEquals("1989 - As Quatro Estações",Rules.album("As Quatro Estações","1989-02-01")); assertEquals("Sem álbum",Rules.album("","")); assertEquals("Artistas desconhecidos",Rules.artist("")) }
    @Test fun formats(){ assertEquals("02 - Música",Rules.name("Música","Artista","2/12","Faixa - Música")); assertEquals("Artista - Música",Rules.name("Música","Artista","2","Artista - Música")); assertEquals("Música",Rules.name("Música","","","Música")) }
    @Test fun architectures(){ assertEquals("arm64-v8a",Rules.abi(listOf("arm64-v8a","armeabi-v7a"))); assertEquals("armeabi-v7a",Rules.abi(listOf("armeabi-v7a"))); assertEquals("universal",Rules.abi(listOf("x86_64"))) }
}
