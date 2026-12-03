package alsistemas.alstudio.music

import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/** Portable archive of immutable tag snapshots. Never writes to the music library. */
internal object BackupArchive {
    val lock = Any()
    private val nameRule = Regex("[a-f0-9]{64}-[a-f0-9]{64}\\.alstudio")
    private const val markerName = "alstudiomusic-backups-v1.txt"
    private val marker = "ALStudioMusic tag backups v1\n".toByteArray(Charsets.UTF_8)
    private const val maxEntries = 20_000
    private const val maxTotal = 2L * 1024 * 1024 * 1024
    private const val maxArchive = maxTotal + 32L * 1024 * 1024
    private const val maxRecord = TagBackup.MAX_TAG.toLong() + 72
    data class Imported(val added: Int, val existing: Int)

    private fun copy(input: InputStream, output: OutputStream, limit: Long, check: () -> Unit, crc: CRC32? = null): Long {
        val buffer = ByteArray(64 * 1024); var total = 0L
        while (true) {
            check(); val n = input.read(buffer); if (n < 0) break
            if (n == 0) continue
            total += n; require(total <= limit) { "Limite de tamanho do backup excedido" }
            output.write(buffer, 0, n); crc?.update(buffer, 0, n)
        }
        return total
    }
    private fun validate(file: File, name: String) {
        require(nameRule.matches(name) && file.length() in 72..maxRecord) { "Registro de backup inválido" }
        val magic = file.inputStream().buffered().use { java.io.DataInputStream(it).readInt() }
        require(magic == TagBackup.MAGIC_MP3 || magic == TagBackup.MAGIC_M4A || magic == TagBackup.MAGIC_FLAC) { "Tipo de backup desconhecido" }
        val snapshot = file.inputStream().buffered().use { TagBackup.read(it, m4a = magic == TagBackup.MAGIC_M4A, flac = magic == TagBackup.MAGIC_FLAC) }
        require(name.substringAfter('-').removeSuffix(".alstudio") == TagBackup.hex(snapshot.bodyHash)) { "Identidade do backup divergente" }
    }
    fun export(folder: File, output: OutputStream, check: () -> Unit = {}, progress: (Int) -> Unit = {}): Int = synchronized(lock) {
        val all = folder.listFiles().orEmpty()
        require(all.none { it.name.endsWith(".alstudio.bak") }) { "Há backups pendentes de recuperação; revise antes de exportar" }
        val files = all.filter { it.isFile && it.name.endsWith(".alstudio") }.sortedBy { it.name }
        require(files.all { nameRule.matches(it.name) }) { "Nome de backup inválido; revise os registros" }
        require(files.isNotEmpty() && files.size <= maxEntries && files.sumOf { it.length() } <= maxTotal) { "Nenhum backup disponível ou limite de exportação excedido" }
        // Validate every snapshot before beginning the ZIP.
        files.forEach { check(); validate(it, it.name) }
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(markerName)); zip.write(marker); zip.closeEntry()
            files.forEachIndexed { i, file ->
                check(); zip.putNextEntry(ZipEntry(file.name))
                file.inputStream().use { copy(it, zip, maxRecord, check) }
                zip.closeEntry(); progress(i + 1)
            }
        }
        files.size
    }
    fun importArchive(folder: File, input: InputStream, check: () -> Unit = {}, progress: (Int) -> Unit = {}): Imported = synchronized(lock) {
        require(folder.isDirectory || folder.mkdirs()) { "Não foi possível abrir a pasta de backups" }
        // Only private staging directories from interrupted imports are disposable.
        folder.listFiles().orEmpty().filter { it.isDirectory && it.name.startsWith(".import-") }.forEach { it.deleteRecursively() }
        val stage = Files.createTempDirectory(folder.toPath(), ".import-").toFile()
        try {
            val archive = File(stage, "archive.zip")
            archive.outputStream().use { copy(input, it, maxArchive, check) }
            val names = linkedSetOf<String>(); var total = 0L; var foundMarker = false
            ZipFile(archive).use { zip ->
                val entries = zip.entries()
                require(zip.size() in 2..(maxEntries + 1)) { "Quantidade de registros inválida" }
                while (entries.hasMoreElements()) {
                    check(); val e = entries.nextElement()
                    require(!e.isDirectory && e.size >= 0) { "Entrada inválida no ZIP" }
                    val crc = CRC32()
                    if (e.name == markerName) {
                        require(!foundMarker && e.size == marker.size.toLong()) { "Identificador inválido" }
                        val bytes = java.io.ByteArrayOutputStream()
                        zip.getInputStream(e).use { copy(it, bytes, marker.size.toLong(), check, crc) }
                        require(bytes.toByteArray().contentEquals(marker) && crc.value == e.crc) { "Formato de exportação inválido" }
                        foundMarker = true; continue
                    }
                    require(nameRule.matches(e.name) && names.add(e.name) && e.size in 72..maxRecord) { "Nome, tamanho ou registro duplicado inválido" }
                    total += e.size; require(total <= maxTotal) { "Limite total excedido" }
                    val file = File(stage, e.name)
                    val size = file.outputStream().use { out -> zip.getInputStream(e).use { copy(it, out, e.size, check, crc) } }
                    require(size == e.size && crc.value == e.crc) { "ZIP corrompido" }
                    validate(file, e.name); progress(names.size)
                }
            }
            require(foundMarker && names.isNotEmpty()) { "Arquivo não é uma exportação do ALStudio Música" }
            archive.delete()
            var added = 0; var existing = 0
            try {
                names.forEach { name ->
                    check(); val dest = File(folder, name)
                    // Also preserve an AtomicFile transaction from an older session.
                    if (dest.exists() || File(folder, "$name.bak").exists() || File(folder, "$name.new").exists()) existing++
                    else { Files.move(File(stage, name).toPath(), dest.toPath()); added++ }
                }
            } catch (e: Exception) {
                throw java.io.IOException("Importação interrompida: $added registro(s) adicionado(s), $existing preservado(s). ${e.message.orEmpty()}", e)
            }
            Imported(added, existing)
        } finally { stage.deleteRecursively() }
    }
    fun copyArchive(input: InputStream, output: OutputStream, check: () -> Unit = {}) = copy(input, output, maxArchive, check)
}
