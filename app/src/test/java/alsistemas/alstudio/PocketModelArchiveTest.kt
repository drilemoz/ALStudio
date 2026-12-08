package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class PocketModelArchiveTest {
    private val names = PocketModelArchive.required + PocketModelArchive.decoders.first()
    private fun archive(names: List<String>, payload: ByteArray = byteArrayOf(1, 2, 3)): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            names.forEach { name -> zip.putNextEntry(ZipEntry(name)); zip.write(payload); zip.closeEntry() }
        }
        return bytes.toByteArray()
    }
    private fun runImport(names: List<String>, payload: ByteArray = byteArrayOf(1, 2, 3), checkpoint: () -> Unit = {}) {
        val dir = Files.createTempDirectory("pocket-zip-test").toFile()
        try {
            PocketModelArchive.extract(ByteArrayInputStream(archive(names, payload)), dir, checkpoint)
            assertEquals(this.names.toSet(), dir.listFiles()!!.map { it.name }.toSet())
        } finally { dir.deleteRecursively() }
    }
    @Test fun rootAndNested() { runImport(names); runImport(names.map { "model/$it" } + "model/LICENSE") }
    @Test fun missingFile() { assertThrows(IllegalArgumentException::class.java) { runImport(names.dropLast(1)) } }
    @Test fun pathTraversal() { assertThrows(IllegalArgumentException::class.java) { runImport(names + "../escape") } }
    @Test fun mixedFolders() { assertThrows(IllegalArgumentException::class.java) { runImport(names.dropLast(1) + "other/${names.last()}") } }
    @Test fun otherRuntime() { assertThrows(IllegalStateException::class.java) { runImport(names + "flow_lm.onnx") } }
    @Test fun ambiguousDecoder() { assertThrows(IllegalArgumentException::class.java) { runImport(names + "decoder.onnx") } }
    @Test fun oversizedTokenizer() { assertThrows(IllegalArgumentException::class.java) { runImport(listOf("vocab.json"), ByteArray(2 * 1024 * 1024 + 1)) } }
    @Test fun cancellation() { assertThrows(java.util.concurrent.CancellationException::class.java) { runImport(names) { throw java.util.concurrent.CancellationException() } } }
}
