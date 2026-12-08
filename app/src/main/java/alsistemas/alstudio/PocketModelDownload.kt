package alsistemas.alstudio

import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.security.MessageDigest
import org.json.JSONObject
import kotlin.coroutines.coroutineContext

/** Explicit download of public model weights only. Never receives voice/text data. */
internal object PocketModelDownload {
    const val REVISION = "4145e1e8ec6c81dc73a28641c6ab031ab57ea5b3"
    private const val BASE = "https://huggingface.co/csukuangfj2/sherpa-onnx-pocket-tts-int8-2026-01-26/resolve/"
    private const val LIMIT = 230L * 1024 * 1024
    private val files = linkedMapOf(
        "lm_flow.int8.onnx" to "8d627d235c44a597da908e1085ebe241cbbe358964c502c5a5063d18851a5529",
        "lm_main.int8.onnx" to "bfc0c7e7e3d72864fa3bb2ee499f62f21ddc1474b885f5f3ca570f8be73e787e",
        "encoder.onnx" to "e8f2f6d301ffb96e398b138a7dc6d3038622d236044636b73d920bab85890260",
        "decoder.int8.onnx" to "12b0857402d31aead94df19d6783b4350d1f740e811f3a3202c70ad89ae11eea",
        "text_conditioner.onnx" to "0b84e837d7bfaf2c896627b03e3f080320309f37f4fc7df7698c644f7ba5e6b1",
        "vocab.json" to null,
        "token_scores.json" to null,
    )
    suspend fun fetch(stage: File, progress: suspend (String) -> Unit) {
        var total = 0L
        for ((index, entry) in files.entries.withIndex()) {
            val (name, hash) = entry
            coroutineContext.ensureActive()
            var url = URL("$BASE$REVISION/$name")
            var connection: HttpsURLConnection? = null
            try {
                // Resolve redirects explicitly: never downgrade to HTTP.
                for (hop in 0..5) {
                    coroutineContext.ensureActive()
                    val candidate = url.openConnection() as HttpsURLConnection
                    connection = candidate
                    candidate.instanceFollowRedirects = false
                    candidate.connectTimeout = 15000
                    candidate.readTimeout = 15000
                    val status = candidate.responseCode
                    if (status == 200) break
                    if (status !in listOf(301, 302, 303, 307, 308) || hop == 5) throw IOException("Falha HTTP $status ao baixar $name.")
                    val next = URL(url, candidate.getHeaderField("Location") ?: throw IOException("Redirecionamento inválido."))
                    candidate.disconnect()
                    require(next.protocol == "https" && next.userInfo == null) { "Redirecionamento inseguro." }
                    url = next
                }
                val active = checkNotNull(connection)
                val length = active.contentLengthLong
                val fileLimit = if (hash == null) 2L * 1024 * 1024 else LIMIT
                require(length <= fileLimit && length <= LIMIT - total) { "Modelo maior que o limite." }
                val digest = MessageDigest.getInstance("SHA-256")
                var received = 0L
                var lastUpdate = -1L
                val dest = File(stage, name)
                active.inputStream.use { input -> dest.outputStream().use { output ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        coroutineContext.ensureActive()
                        val n = input.read(buffer)
                        if (n < 0) break
                        received += n; total += n
                        require(total <= LIMIT && received <= fileLimit) { "Modelo maior que o limite." }
                        digest.update(buffer, 0, n)
                        output.write(buffer, 0, n)
                        val mb = total / (1024 * 1024)
                        if (mb != lastUpdate) {
                            lastUpdate = mb
                            progress("Baixando ${index + 1}/${files.size} · $mb MiB")
                        }
                    }
                    output.fd.sync()
                } }
                require(received > 0 && (length < 0 || received == length)) { "Download incompleto: $name." }
                if (hash != null) {
                    val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
                    require(actual == hash) { "Integridade SHA-256 inválida: $name." }
                } else {
                    val text = dest.readText().trim()
                    val parsed = org.json.JSONTokener(text)
                    val value = parsed.nextValue()
                    require((value is JSONObject && value.length() > 0 || value is org.json.JSONArray && value.length() > 0) && parsed.nextClean() == '\u0000') { "Tokenizador inválido: $name." }
                }
            } finally { connection?.disconnect() }
        }
    }
}
