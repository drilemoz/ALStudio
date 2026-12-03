package alsistemas.alstudio.music

import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Test

class BackupArchiveTest {
    private val hash = ByteArray(32) { it.toByte() }
    private fun record(folder: File, path: String, title: String = "Original", m4a: Boolean = false, flac: Boolean = false): File {
        val header = if (flac) {
            "fLaC".toByteArray() + byteArrayOf(128.toByte(), 0, 0, 34) + ByteArray(34)
        } else if (m4a) {
            fun box(type: String, bytes: ByteArray) = ByteBuffer.allocate(4).putInt(bytes.size+8).array()+type.toByteArray()+bytes
            box("moov",box("mvhd",ByteArray(12))+box("trak",ByteArray(12)))
        } else {
            val audio=byteArrayOf(-1,-5,-112,100,1,2,3,4,5,6,7,8)+ByteArray(256)
            val edited=ByteArrayOutputStream().also { Mp3Tags.rewrite(audio.inputStream(),it,TagPatch(title=title)) }.toByteArray()
            TagBackup.capture(edited.inputStream()).header
        }
        return File(folder,TagBackup.key(path,hash)+".alstudio").apply { outputStream().use { TagBackup.write(it,TagBackup.Snapshot(header,hash),m4a,flac) } }
    }
    private fun folders(test: (File, File) -> Unit) {
        val root=Files.createTempDirectory("archive-test").toFile()
        try { test(File(root,"source").apply{mkdir()},File(root,"target").apply{mkdir()}) } finally { root.deleteRecursively() }
    }
    private fun export(folder: File)=ByteArrayOutputStream().also { BackupArchive.export(folder,it) }.toByteArray()
    private fun zip(vararg entries: Pair<String,ByteArray>)=ByteArrayOutputStream().also { out -> ZipOutputStream(out).use { z ->
        z.putNextEntry(ZipEntry("alstudiomusic-backups-v1.txt")); z.write("ALStudioMusic tag backups v1\n".toByteArray()); z.closeEntry()
        entries.forEach { (name,bytes) -> z.putNextEntry(ZipEntry(name));z.write(bytes);z.closeEntry() }
    } }.toByteArray()
    @Test fun roundTripMp3AndM4a()=folders { a,b ->
        val records=listOf(record(a,"primary:MP3"),record(a,"m4a:primary:M4A",m4a=true)); val r=BackupArchive.importArchive(b,export(a).inputStream())
        check(r.added==2 && r.existing==0); records.forEach { check(it.readBytes().contentEquals(File(b,it.name).readBytes())) }
    }
    @Test fun roundTripAllFormats()=folders { a,b ->
        val records=listOf(record(a,"mp3"),record(a,"m4a",m4a=true),record(a,"flac",flac=true))
        val r=BackupArchive.importArchive(b,export(a).inputStream())
        check(r.added==3 && r.existing==0)
        records.forEach { check(it.readBytes().contentEquals(File(b,it.name).readBytes())) }
    }
    @Test fun rejectsUnknownAndMismatchedFormat()=folders { a,b ->
        val x=record(a,"m4a",m4a=true)
        for (magic in listOf(0x414C5334,0x55414932,TagBackup.MAGIC_MP3,TagBackup.MAGIC_FLAC)) {
            val changed=x.readBytes().apply { ByteBuffer.wrap(this).putInt(magic) }
            check(runCatching { BackupArchive.importArchive(b,zip(x.name to changed).inputStream()) }.isFailure)
            check(b.list().orEmpty().isEmpty())
        }
    }
    @Test fun existingNeverOverwritten()=folders { a,b ->
        val x=record(a,"same","Novo"); val old=record(b,"same","Antigo"); val bytes=old.readBytes(); check(x.name==old.name)
        val result=BackupArchive.importArchive(b,export(a).inputStream()); check(result.added==0 && result.existing==1 && old.readBytes().contentEquals(bytes))
    }
    @Test fun rejectCorruptionBeforeAnyCommit()=folders { a,b ->
        val good=record(a,"a"); val bad=record(a,"b"); val damaged=bad.readBytes().apply{this[lastIndex]=(last().toInt() xor 1).toByte()}
        check(runCatching { BackupArchive.importArchive(b,zip(good.name to good.readBytes(),bad.name to damaged).inputStream()) }.isFailure); check(b.list().orEmpty().isEmpty())
    }
    @Test fun rejectTraversal()=folders { a,b ->
        val x=record(a,"a"); check(runCatching { BackupArchive.importArchive(b,zip("../${x.name}" to x.readBytes()).inputStream()) }.isFailure); check(b.list().orEmpty().isEmpty())
    }
    @Test fun rejectHashMismatch()=folders { a,b ->
        val x=record(a,"a"); val other=TagBackup.key("a",ByteArray(32))+".alstudio"
        check(runCatching { BackupArchive.importArchive(b,zip(other to x.readBytes()).inputStream()) }.isFailure); check(b.list().orEmpty().isEmpty())
    }
    @Test fun rejectTruncatedZip()=folders { a,b ->
        record(a,"a"); val bytes=export(a); check(runCatching { BackupArchive.importArchive(b,bytes.copyOf(bytes.size-22).inputStream()) }.isFailure); check(b.list().orEmpty().isEmpty())
    }
    @Test fun preservesAtomicBackup()=folders { a,b ->
        val x=record(a,"a"); val pending=File(b,x.name+".bak").apply { writeBytes(x.readBytes()) }
        val r=BackupArchive.importArchive(b,export(a).inputStream()); check(r.existing==1 && r.added==0 && pending.exists() && !File(b,x.name).exists())
    }
    @Test fun thousandRecords()=folders { a,b ->
        val template=record(a,"0").readBytes(); (1..999).forEach { File(a,TagBackup.key("$it",hash)+".alstudio").writeBytes(template) }
        val r=BackupArchive.importArchive(b,export(a).inputStream()); check(r.added==1000 && b.list().orEmpty().size==1000)
    }
    @Test fun rejectEmptyExport()=folders { a,_ -> check(runCatching { export(a) }.isFailure) }
    @Test fun rejectInvalidSourceBeforeWritingZip()=folders { a,_ ->
        val x=record(a,"a"); x.writeBytes(byteArrayOf(1,2)); val out=ByteArrayOutputStream(); check(runCatching{BackupArchive.export(a,out)}.isFailure);check(out.size()==0)
    }
}
