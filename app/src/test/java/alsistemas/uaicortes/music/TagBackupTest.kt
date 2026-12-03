package alsistemas.uaicortes.music

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import org.junit.Assert.*
import org.junit.Test

class TagBackupTest {
    private val audio = byteArrayOf(-1,-5,-112,100,1,2,3,4,5,6,7,8) + ByteArray(256) { it.toByte() }
    private fun edit(bytes: ByteArray, patch: TagPatch, cover: ByteArray? = null) = ByteArrayOutputStream().also { Mp3Tags.rewrite(bytes.inputStream(),it,patch,cover=cover) }.toByteArray()
    private fun capture(bytes: ByteArray) = TagBackup.capture(bytes.inputStream())
    private fun restore(bytes: ByteArray, s: TagBackup.Snapshot) = ByteArrayOutputStream().also { TagBackup.restore(bytes.inputStream(),it,s) }.toByteArray()
    private fun serialized(s: TagBackup.Snapshot) = ByteArrayOutputStream().also { TagBackup.write(it,s) }.toByteArray()
    @Test fun restoresInitiallyUntaggedFile() { val s=capture(audio); assertEquals(0,s.header.size); assertArrayEquals(audio,restore(edit(audio,TagPatch(title="Nova")),s)) }
    @Test fun restoresExactOriginalTags() { val old=edit(audio,TagPatch(title="Canção",artist="João",album="Original",year="1987",genre="Rock",track="2")); assertArrayEquals(old,restore(edit(old,TagPatch(title="Novo",artist="Outro")),capture(old))) }
    @Test fun restoresOriginalCover() { val png=byteArrayOf(-119,80,78,71,13,10,26,10,1,2,3,4); val old=edit(audio,TagPatch(coverAction=CoverAction.REPLACE,coverAsset="a".repeat(36)+".img"),png); assertArrayEquals(old,restore(edit(old,TagPatch(coverAction=CoverAction.REMOVE)),capture(old))) }
    @Test fun snapshotRoundTrip() { val old=edit(audio,TagPatch(title="Original")); val s=capture(old); val read=TagBackup.read(serialized(s).inputStream()); assertArrayEquals(s.header,read.header); assertArrayEquals(s.bodyHash,read.bodyHash) }
    @Test fun rejectsModifiedAudio() { val s=capture(audio); val changed=audio.copyOf().apply { this[lastIndex]=0 }; assertTrue(runCatching { restore(changed,s) }.isFailure) }
    @Test fun rejectsCorruptSnapshot() { val b=serialized(capture(edit(audio,TagPatch(title="Original")))); b[15]=(b[15].toInt() xor 1).toByte(); assertTrue(runCatching { TagBackup.read(b.inputStream()) }.isFailure) }
    @Test fun rejectsTruncatedAndExtraBytes() { val b=serialized(capture(audio)); assertTrue(runCatching { TagBackup.read(b.copyOf(b.size-1).inputStream()) }.isFailure); assertTrue(runCatching { TagBackup.read((b+byteArrayOf(1)).inputStream()) }.isFailure) }
    @Test fun distinctPathsAndAudio() { val s=capture(audio); assertFalse(TagBackup.key("primary:A",s.bodyHash)==TagBackup.key("primary:B",s.bodyHash)); assertFalse(TagBackup.key("primary:A",s.bodyHash)==TagBackup.key("primary:A",capture(audio+byteArrayOf(1)).bodyHash)) }
    @Test fun rejectsUnsupportedAndNonAudio() { val old=edit(audio,TagPatch(title="Original")); old[5]=64; assertTrue(runCatching { capture(old) }.isFailure); assertTrue(runCatching { capture(ByteArray(20)) }.isFailure) }
    @Test fun boundedBackupSize() { val b=serialized(capture(audio)); b[4]=127; assertTrue(runCatching { TagBackup.read(b.inputStream()) }.isFailure) }
}
