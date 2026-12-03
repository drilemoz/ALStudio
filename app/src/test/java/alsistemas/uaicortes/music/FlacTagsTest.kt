package alsistemas.uaicortes.music

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.*
import org.junit.Test

class FlacTagsTest {
    private val marker = "fLaC".toByteArray()
    private val frames = byteArrayOf(0xff.toByte(), 0xf8.toByte()) + ByteArray(100) { it.toByte() }
    private fun block(type: Int, data: ByteArray, last: Boolean = false) = byteArrayOf((type or if(last) 128 else 0).toByte(), (data.size ushr 16).toByte(), (data.size ushr 8).toByte(), data.size.toByte()) + data
    private fun comment(vararg tags: String): ByteArray {
        val fields = tags.map { it.toByteArray() }; val b = ByteBuffer.allocate(8 + fields.sumOf { 4 + it.size }).order(ByteOrder.LITTLE_ENDIAN)
        b.putInt(0); b.putInt(fields.size); fields.forEach { b.putInt(it.size); b.put(it) }; return b.array()
    }
    private fun file(vararg tags: String) = marker + block(0, ByteArray(34)) + block(1, ByteArray(20)) + block(4, comment(*tags), true) + frames
    private fun edit(b: ByteArray, p: TagPatch, cover: ByteArray? = null) = ByteArrayOutputStream().also { FlacTags.rewrite(b.inputStream(), it, p, cover = cover) }.toByteArray()
    private fun capture(b: ByteArray) = FlacTags.capture(b.inputStream())
    @Test fun editsOnlyRequestedFields() {
        val old = file("title=Antiga", "ARTIST=Pessoa", "COMMENT=Preservar", "Title=Duplicada")
        val new = edit(old, TagPatch(title="Canção", track="2/12")); val text = String(capture(new).header, Charsets.UTF_8)
        assertTrue(text.contains("TITLE=Canção") && text.contains("ARTIST=Pessoa") && text.contains("COMMENT=Preservar") && text.contains("TRACKNUMBER=2") && text.contains("TRACKTOTAL=12"))
        assertFalse(text.contains("Antiga") || text.contains("Duplicada")); assertArrayEquals(capture(old).bodyHash, capture(new).bodyHash)
        assertArrayEquals(frames, new.takeLast(frames.size).toByteArray())
    }
    @Test fun createsCommentsWhenMissing() { val old = marker + block(0, ByteArray(34), true) + frames; val new = edit(old, TagPatch(title="Nova")); assertTrue(String(capture(new).header).contains("TITLE=Nova")); assertArrayEquals(capture(old).bodyHash, capture(new).bodyHash) }
    @Test fun coverAndRestoreExact() {
        val old = file("TITLE=Original", "COVERART=legacy"); val snap = capture(old)
        val jpeg = byteArrayOf(0xff.toByte(),0xd8.toByte(),0xff.toByte()) + ByteArray(12) + byteArrayOf(0xff.toByte(),0xd9.toByte())
        val new = edit(old, TagPatch(coverAction=CoverAction.REPLACE, coverAsset="00000000-0000-0000-0000-000000000000.img"), jpeg)
        assertTrue(String(capture(new).header).contains("image/jpeg")); assertFalse(String(capture(new).header).contains("COVERART="))
        val removed = edit(new, TagPatch(coverAction=CoverAction.REMOVE)); assertFalse(String(capture(removed).header).contains("image/jpeg"))
        assertArrayEquals(snap.bodyHash,capture(removed).bodyHash)
        val restored = ByteArrayOutputStream().also { FlacTags.restore(removed.inputStream(), it, snap) }.toByteArray(); assertArrayEquals(old,restored)
    }
    @Test fun changedAudioBlocksRestore() { val old=file(); val altered=old.copyOf().also { it[it.lastIndex]=0 }; assertTrue(runCatching { FlacTags.restore(altered.inputStream(), ByteArrayOutputStream(), capture(old)) }.isFailure) }
    @Test fun rejectsMalformedHeader() { assertTrue(runCatching { capture(marker + block(0,ByteArray(33),true)+frames) }.isFailure); assertTrue(runCatching { capture(marker+block(0,ByteArray(34))+block(7,ByteArray(0),true)+frames) }.isFailure); assertTrue(runCatching { capture(file().copyOf(15)) }.isFailure) }
    @Test fun rejectsMalformedComments() { val old=marker+block(0,ByteArray(34))+block(4,byteArrayOf(100,0,0,0),true)+frames; assertTrue(runCatching { edit(old,TagPatch(title="Nova")) }.isFailure) }
    @Test fun rejectsEmptyPatch() { assertTrue(runCatching { edit(file(), TagPatch()) }.isFailure) }
    @Test fun backupFormatDistinctAndChecked() { val s=capture(file()); val bytes=ByteArrayOutputStream().also { TagBackup.write(it,s,flac=true) }.toByteArray(); assertArrayEquals(s.header, TagBackup.read(bytes.inputStream(),flac=true).header); assertTrue(runCatching { TagBackup.read(bytes.inputStream()) }.isFailure); bytes[bytes.lastIndex]= (bytes.last().toInt() xor 1).toByte(); assertTrue(runCatching { TagBackup.read(bytes.inputStream(),flac=true) }.isFailure) }
}
