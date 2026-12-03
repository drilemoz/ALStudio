package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class MetadataTest {
    // Synthetic MPEG header followed by arbitrary bytes. Real audio is covered separately by manual integration tests.
    private val audio = byteArrayOf(0xff.toByte(), 0xfb.toByte(), 0x90.toByte(), 0x64, 1, 2, 3, 4, 5, 6, 7, 8)
    private fun rewrite(src: ByteArray, patch: TagPatch): ByteArray = ByteArrayOutputStream().also { Mp3Tags.rewrite(ByteArrayInputStream(src), it, patch) }.toByteArray()
    private fun size(n: Int, sync: Boolean): ByteArray = ByteArray(4) { i -> ((n ushr ((3-i)*if(sync) 7 else 8)) and if(sync) 127 else 255).toByte() }
    private fun frame(id: String, body: ByteArray, version: Int) = id.toByteArray(Charsets.US_ASCII) + size(body.size,version==4) + byteArrayOf(0,0) + body
    private fun tag(version: Int, body: ByteArray, flags: Int = 0) = byteArrayOf(73,68,51,version.toByte(),0,flags.toByte()) + size(body.size,true) + body + audio
    private fun payload(b: ByteArray): ByteArray { val n = (6..9).fold(0) { acc, i -> (acc shl 7) or (b[i].toInt() and 127) }; return b.copyOfRange(10+n,b.size) }
    private fun has(b: ByteArray, needle: ByteArray) = b.indices.any { i -> i+needle.size <= b.size && b.copyOfRange(i,i+needle.size).contentEquals(needle) }
    @Test fun createsTagWithoutAudioChanges() { val out=rewrite(audio,TagPatch(title="Canção")); assertEquals(3,out[3].toInt()); assertArrayEquals(audio,payload(out)); assertTrue(has(out,"Canção".toByteArray(Charsets.UTF_16))) }
    @Test fun keepsUntouchedFramesAndArtworkV3() { val art=frame("APIC",byteArrayOf(0,1,2,3,4),3); val old=frame("TIT2",byteArrayOf(0)+"Anterior".toByteArray(),3); val out=rewrite(tag(3,art+old),TagPatch(title="Nova")); assertTrue(has(out,art)); assertFalse(has(out,old)); assertArrayEquals(audio,payload(out)) }
    @Test fun preservesV4AndWritesUtf8() { val other=frame("TALB",byteArrayOf(3)+"Álbum".toByteArray(),4); val out=rewrite(tag(4,other),TagPatch(artist="João",year="2026")); assertEquals(4,out[3].toInt()); assertTrue(has(out,other)); assertTrue(has(out,"João".toByteArray())); assertTrue(has(out,"TDRC".toByteArray())); assertArrayEquals(audio,payload(out)) }
    @Test fun rejectsUnsupportedFlagsAndVersion() { assertTrue(runCatching { rewrite(tag(3,byteArrayOf(),128),TagPatch(title="Nova")) }.isFailure); assertTrue(runCatching { rewrite(tag(2,byteArrayOf()),TagPatch(title="Nova")) }.isFailure) }
    @Test fun rejectsTruncatedAndNonMp3() { assertTrue(runCatching { rewrite(byteArrayOf(1,2),TagPatch(title="Nova")) }.isFailure); assertTrue(runCatching { rewrite(ByteArray(30),TagPatch(title="Nova")) }.isFailure); assertTrue(runCatching { rewrite(tag(3,frame("TIT2",byteArrayOf(0,1),3).copyOf(11)),TagPatch(title="Nova")) }.isFailure) }
    @Test fun validatesAndResolvesExplicitFilename() { val p=TagPatch(fromFilename=true,clean=true).resolved("  Canção   de João.mp3"); assertEquals("Canção de João",p.title); assertEquals("",p.artist); assertTrue(runCatching { TagPatch(year="12").validate() }.isFailure); assertTrue(runCatching { TagPatch(track="0").validate() }.isFailure); TagPatch(track="3/12",year="2026").validate() }
    @Test fun rejectsEmptyPatch() { assertTrue(runCatching { rewrite(audio,TagPatch()) }.isFailure) }
}
