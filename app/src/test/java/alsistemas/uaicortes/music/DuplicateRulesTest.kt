package alsistemas.uaicortes.music
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream

class DuplicateRulesTest {
    private fun entry(id: String, title: String = "Canção", artist: String = "Artista", ms: Long = 180000, exact: String? = null, mp3: String? = null) = DuplicateEntry(id,title,artist,ms,exact,mp3)
    private val audio = ByteArray(300000) { (it % 251).toByte() }.apply { this[0]=255.toByte(); this[1]=251.toByte(); this[2]=144.toByte(); this[3]=0 }
    private fun id3(n: Int, v: Int = 3): ByteArray = byteArrayOf(73,68,51,v.toByte(),0,0,0,0,0,n.toByte()) + ByteArray(n) { 11 }
    private fun hash(bytes: ByteArray) = DuplicateRules.mp3Hash(ByteArrayInputStream(bytes))
    @Test fun sameFileDifferentNames() { val r=DuplicateRules.groups(listOf(entry("a",exact="x"),entry("b",title="Outra",exact="x"))); assertEquals(listOf(DuplicateGroup(DuplicateKind.EXACT,listOf("a","b"))),r) }
    @Test fun sameMp3DifferentTags() { assertEquals(hash(audio),hash(id3(15)+audio)); assertEquals(hash(audio),hash(id3(20,4)+audio)); assertEquals(hash(audio),hash(id3(20,2)+audio)) }
    @Test fun ignoresId3v1() { val tail=ByteArray(128).apply { this[0]=84;this[1]=65;this[2]=71 }; assertEquals(hash(audio),hash(audio+tail)) }
    @Test fun audioChangeDetected() { val changed=audio.copyOf().apply { this[150000]=(this[150000].toInt() xor 1).toByte() }; assertFalse(hash(audio)==hash(changed)) }
    @Test fun unsupportedHeadersRejected() { val bad=id3(15).apply {this[5]=1}; assertTrue(runCatching{hash(bad+audio)}.isFailure); assertTrue(runCatching{hash(ByteArray(300))}.isFailure); assertTrue(runCatching{hash(id3(100)+ByteArray(10))}.isFailure) }
    @Test fun metadataMatchesNormalized() { val r=DuplicateRules.groups(listOf(entry("a"),entry("b",title="CANCAO!",artist="ARTISTA",ms=181999))); assertEquals(DuplicateKind.POSSIBLE,r.single().kind) }
    @Test fun noGuessWithoutTagsOrDuration() { assertTrue(DuplicateRules.groups(listOf(entry("a",title=""),entry("b",title=""),entry("c",ms=0),entry("d",ms=0))).isEmpty()) }
    @Test fun differentDurationNotGrouped() { assertTrue(DuplicateRules.groups(listOf(entry("a"),entry("b",ms=183000))).isEmpty()) }
    @Test fun noChainGroupingDistantTracks() { val r=DuplicateRules.groups(listOf(entry("a"),entry("b",ms=182000),entry("c",ms=184000))); assertEquals(2,r.size); assertTrue(r.all{it.ids.size==2}) }
    @Test fun strongestEvidenceFirst() { val r=DuplicateRules.groups(listOf(entry("a",exact="x",mp3="z"),entry("b",exact="x",mp3="z"),entry("c",mp3="z"))); assertEquals(listOf(DuplicateKind.EXACT,DuplicateKind.MP3),r.map{it.kind}) }
    @Test fun pausedLibraryReadable() { assertTrue(DuplicateRules.canReadLibrary(false,false)); assertFalse(DuplicateRules.canReadLibrary(true,false)); assertFalse(DuplicateRules.canReadLibrary(false,true)); assertFalse(DuplicateRules.canReadLibrary(true,true)) }
    @Test fun thousandSongs() { val r=DuplicateRules.groups((0 until 1000).map{entry("$it",title="Faixa ${it/2}",mp3="${it/2}")}); assertEquals(500,r.size);assertTrue(r.all{it.kind==DuplicateKind.MP3 && it.ids.size==2}) }
}
