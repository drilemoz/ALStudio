package alsistemas.alstudio

import android.content.Context
import android.net.Network
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal data class YouTubeConnection(val id: String, val title: String, val avatarUrl: String? = null)
internal class YouTubeApiClient(context: Context, private val network: Network? = null) {
    private val app = context.applicationContext
    fun certificateSha1(): String? = AppCertificateIdentity.singleSha1(app)

    // Blocking I/O: caller uses Dispatchers.IO. No redirects, no retries or secret in URL/logs.
    fun test(key: String, filter: YouTubeChannelFilter): YouTubeConnection = request(key, filter, false).first
    fun collect(key: String, filter: YouTubeChannelFilter): YouTubeMetrics = ChannelMetricGate.collect(filter.value) {
        val (channel, item) = request(key, filter, true)
        YouTubeMetricsParser.parse(channel, item, System.currentTimeMillis())
    }
    private fun request(key: String, filter: YouTubeChannelFilter, metrics: Boolean): Pair<YouTubeConnection, JSONObject> {
        val response = get(key, YouTubeApiRules.requestUrl(filter, metrics))
        val items = response.optJSONArray("items")
        check(items != null && items.length() == 1) { "Canal não encontrado. Confira o @identificador ou ID." }
        val item = items.getJSONObject(0)
        val id = item.optString("id")
        val title = item.optJSONObject("snippet")?.optString("title").orEmpty()
        check(YouTubeApiRules.channel(id)?.parameter == "id" && title.isNotBlank()) { "Resposta do canal incompleta." }
        check(filter.parameter != "id" || filter.value == id) { "O canal retornado não corresponde ao ID solicitado." }
        val thumbnails = item.optJSONObject("snippet")?.optJSONObject("thumbnails")
        val avatar = listOf("medium", "default", "high").firstNotNullOfOrNull { size ->
            YouTubeApiRules.avatar(thumbnails?.optJSONObject(size)?.optString("url").orEmpty())
        }
        return YouTubeConnection(id, title.take(200), avatar) to item
    }
    internal fun get(key: String, url: String): JSONObject {
        require(url.startsWith("https://www.googleapis.com/youtube/v3/"))
        val conn = (if (network != null) network.openConnection(URL(url)) else URL(url).openConnection()) as HttpsURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 15_000; conn.readTimeout = 20_000
            conn.requestMethod = "GET"
            conn.setRequestProperty("x-goog-api-key", YouTubeApiRules.key(key))
            conn.setRequestProperty("X-Android-Package", app.packageName)
            certificateSha1()?.let { conn.setRequestProperty("X-Android-Cert", it) }
            conn.setRequestProperty("Accept", "application/json")
            val status = conn.responseCode
            // Only map known reasons; never surface/log the raw API error or credentials.
            val commentsDisabled = status == 403 && url.startsWith("https://www.googleapis.com/youtube/v3/commentThreads?") &&
                runCatching {
                    val raw = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                        val chars = CharArray(8192)
                        var total = 0
                        while (total < chars.size) {
                            val n = reader.read(chars, total, chars.size - total)
                            if (n <= 0) break
                            total += n
                        }
                        String(chars, 0, total)
                    }.orEmpty()
                    JSONObject(raw).optJSONObject("error")?.optJSONArray("errors")?.let { errors ->
                        (0 until errors.length()).any { errors.optJSONObject(it)?.optString("reason") == "commentsDisabled" }
                    } == true
                }.getOrDefault(false)
            check(status == 200) { when (status) {
                400, 401 -> "Chave ou solicitação inválida (HTTP $status). Confira a credencial."
                403 -> if (commentsDisabled) "Comentários desativados para este vídeo ou canal." else "Acesso negado (403). Confira se a API está ativa, as restrições da chave e a cota do projeto."
                429 -> "Limite de consultas atingido (429). Tente mais tarde."
                else -> "YouTube indisponível (HTTP $status)."
            } }
            val bytes = conn.inputStream.use { input ->
                val result = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) {
                    val n = input.read(buffer); if (n < 0) break
                    check(result.size() + n <= 1024 * 1024) { "Resposta muito grande." }
                    result.write(buffer, 0, n)
                }
                result.toByteArray()
            }
            return JSONObject(String(bytes, Charsets.UTF_8))
        } catch (e: IllegalStateException) { throw e }
        catch (_: Exception) { throw IllegalStateException("Não foi possível consultar o YouTube. Confira a conexão e a configuração.") }
        finally { conn.disconnect() }
    }
}
