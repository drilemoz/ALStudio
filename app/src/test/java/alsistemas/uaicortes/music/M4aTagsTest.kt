package alsistemas.uaicortes.music

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class M4aTagsTest {
    private fun box(t: String, p: ByteArray) = ByteBuffer.allocate(4).putInt(p.size+8).array()+t.toByteArray(Charsets.ISO_8859_1)+p
    private val ftyp=box("ftyp","M4A \u0000\u0000\u0000\u0000".toByteArray())
    private val mdat=box("mdat",ByteArray(64){it.toByte()})
    private val moov=box("moov",box("mvhd",ByteArray(12))+box("trak",ByteArray(12)))
    private fun capture(b: ByteArray) = M4aTags.capture(b.inputStream())
    private fun edit(b: ByteArray, p: TagPatch=TagPatch(title="Canção")) = ByteArrayOutputStream().also { M4aTags.rewrite(b.inputStream(),it,p) }.toByteArray()
    @Test fun fastStartPreservesOffsets() { val old=ftyp+moov+mdat; val new=edit(old); val at=ftyp.size+moov.size; assertArrayEquals(mdat,new.copyOfRange(at,at+mdat.size)); assertArrayEquals(capture(old).bodyHash,capture(new).bodyHash) }
    @Test fun endMoovPreservesAudio() { val old=ftyp+mdat+moov; val new=edit(old); assertArrayEquals(ftyp+mdat,new.copyOfRange(0,ftyp.size+mdat.size)); assertArrayEquals(capture(old).bodyHash,capture(new).bodyHash) }
    @Test fun repeatedEditDoesNotAddFree() { val first=edit(ftyp+moov+mdat); val second=edit(first); assertEquals(first.size,second.size) }
    @Test fun restoreMoov() { val old=ftyp+moov+mdat; val snap=capture(old); val new=edit(old); val restored=ByteArrayOutputStream().also { M4aTags.restore(new.inputStream(),it,snap) }.toByteArray(); assertArrayEquals(snap.header,capture(restored).header); assertArrayEquals(snap.bodyHash,capture(restored).bodyHash) }
    @Test fun rejectFragmented() { assertTrue(runCatching { edit(ftyp+mdat+moov+box("moof",ByteArray(0))) }.isFailure) }
    @Test fun rejectTruncated() { assertTrue(runCatching { capture((ftyp+mdat+moov).dropLast(1).toByteArray()) }.isFailure) }
    @Test fun rejectTrackOverflow() { assertTrue(runCatching { edit(ftyp+mdat+moov,TagPatch(track="65536")) }.isFailure) }
    @Test fun rejectChangedMedia() { val snap=capture(ftyp+mdat+moov); val changed=ftyp+box("mdat",ByteArray(64){0})+moov; assertTrue(runCatching { M4aTags.restore(changed.inputStream(),ByteArrayOutputStream(),snap) }.isFailure) }
    @Test fun separateBackupFormat() { val snap=capture(ftyp+mdat+moov); val b=ByteArrayOutputStream().also { TagBackup.write(it,snap,true) }.toByteArray(); assertArrayEquals(snap.header,TagBackup.read(b.inputStream(),true).header); assertTrue(runCatching { TagBackup.read(b.inputStream()) }.isFailure); b[b.lastIndex]=(b.last().toInt() xor 1).toByte(); assertTrue(runCatching { TagBackup.read(b.inputStream(),true) }.isFailure) }
}
