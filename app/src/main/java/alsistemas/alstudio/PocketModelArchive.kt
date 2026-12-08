package alsistemas.alstudio

import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

/** Imports only Sherpa-layout members; never extracts arbitrary archive paths. */
internal object PocketModelArchive {
    val required = listOf("lm_flow.int8.onnx", "lm_main.int8.onnx", "encoder.onnx",
        "text_conditioner.onnx", "vocab.json", "token_scores.json")
    val decoders = listOf("decoder.int8.onnx", "decoder.onnx")
    const val MAX_BYTES = 512L * 1024 * 1024
    const val MAX_JSON = 2L * 1024 * 1024
    fun extract(input: InputStream, stage: File, checkpoint: () -> Unit) {
        val seen = mutableSetOf<String>()
        var parent: String? = null
        var total = 0L
        var entries = 0
        val buffer = ByteArray(65536)
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                checkpoint()
                val entry = zip.nextEntry ?: break
                require(++entries <= 256) { "ZIP com arquivos demais." }
                val name = entry.name.removeSuffix("/")
                val parts = name.split('/')
                require(name.isNotEmpty() && parts.all { it.isNotEmpty() && it != "." && it != ".." } &&
                    !name.contains('\\') && !name.contains(':')) { "Caminho inválido no ZIP." }
                val leaf = parts.last()
                val allowed = !entry.isDirectory && (leaf in required || leaf in decoders)
                if (!entry.isDirectory && !allowed && leaf.endsWith(".onnx", ignoreCase = true))
                    error("ZIP de outro runtime ou variante ONNX não suportada: $leaf.")
                if (allowed) {
                    val directory = parts.dropLast(1).joinToString("/")
                    require(parent == null || parent == directory) { "Não misture pastas de modelos." }
                    parent = directory
                    require(seen.add(leaf)) { "Arquivo duplicado: $leaf." }
                }
                val limit = if (allowed && leaf.endsWith(".json")) MAX_JSON else MAX_BYTES
                var count = 0L
                val output = if (allowed) File(stage, leaf).outputStream() else null
                output.use { out ->
                    while (true) {
                        checkpoint()
                        val n = zip.read(buffer)
                        if (n < 0) break
                        total += n; count += n
                        require(total <= MAX_BYTES && count <= limit) { "ZIP descompactado acima do limite." }
                        out?.write(buffer, 0, n)
                    }
                    if (allowed) require(count > 0) { "Arquivo vazio: $leaf." }
                    out?.fd?.sync()
                }
                zip.closeEntry()
            }
        }
        require(required.all { it in seen } && decoders.count { it in seen } == 1) {
            "ZIP não contém os sete arquivos de um único modelo Sherpa Pocket TTS compatível."
        }
    }
}
