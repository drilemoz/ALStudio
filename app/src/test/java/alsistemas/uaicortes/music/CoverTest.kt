package alsistemas.uaicortes.music
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
class CoverTest {
    private val audio = byteArrayOf(0xff.toByte(),0xfb.toByte(),0x90.toByte(),0x64,1,2,3,4,5,6,7,8)
    private val image = byteArrayOf(137.toByte(),80,78,71,13,10,26,10,1,2,3,4)
    private val patch = TagPatch(coverAction=CoverAction.REPLACE, coverAsset="12345678-1234-1234-1234-123456789abc.img")
    private fun rewrite(source: ByteArray, p: TagPatch, cover: ByteArray? = null): ByteArray = ByteArrayOutputStream().also { Mp3Tags.rewrite(ByteArrayInputStream(source), it, p, cover=cover) }.toByteArray()
    private fun payload(b: ByteArray): ByteArray { val n=(6..9).fold(0){ acc,i -> (acc shl 7) or (b[i].toInt() and 127) }; return b.copyOfRange(10+n,b.size) }
    private fun count(b: ByteArray, id: String): Int { val end=b.size-payload(b).size; var pos=10; var n=0; while(pos<end) { if(String(b,pos,4,Charsets.US_ASCII)==id) n++; val bits=if(b[3].toInt()==4) 7 else 8; val len=(pos+4..pos+7).fold(0){ acc,i -> (acc shl bits) or (b[i].toInt() and 255) }; pos+=10+len }; return n }
    @Test fun addCover() { val out=rewrite(audio,patch,image); assertEquals(1,count(out,"APIC")); assertArrayEquals(audio,payload(out)) }
    @Test fun replaceKeepsText() { val first=rewrite(rewrite(audio,TagPatch(title="Canção")),patch,image); val out=rewrite(first,patch,image.copyOf().apply{this[11]=5}); assertEquals(1,count(out,"APIC")); assertEquals(1,count(out,"TIT2")); assertArrayEquals(audio,payload(out)) }
    @Test fun removeKeepsText() { val out=rewrite(rewrite(audio,patch.copy(artist="João"),image),TagPatch(coverAction=CoverAction.REMOVE)); assertEquals(0,count(out,"APIC")); assertEquals(1,count(out,"TPE1")); assertArrayEquals(audio,payload(out)) }
    @Test fun defaultKeepsCover() { val out=rewrite(rewrite(audio,patch,image),TagPatch(album="Disco")); assertEquals(1,count(out,"APIC")); assertEquals(1,count(out,"TALB")) }
    @Test fun rejectsInvalidCover() { assertTrue(runCatching { rewrite(audio,patch,ByteArray(12)) }.isFailure); assertTrue(runCatching { rewrite(audio,patch) }.isFailure); assertTrue(runCatching { patch.copy(coverAsset="../x").validate() }.isFailure); assertTrue(runCatching { rewrite(audio,TagPatch(title="X"),image) }.isFailure) }
}
