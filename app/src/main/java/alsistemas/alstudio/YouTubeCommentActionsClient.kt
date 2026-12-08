package alsistemas.alstudio

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal data class ChannelReply(val id: String, val author: String, val text: String, val published: String, val owner: Boolean)
internal data class ChannelRepliesPage(val rows: List<ChannelReply>, val next: String?)

/** Only explicit single-comment actions. No generic write interface, retries or persistence. */
internal class YouTubeCommentActionsClient(private val api: YouTubeApiClient) {
    fun replies(key: String, channel: String, id: String, pageToken: String?): ChannelRepliesPage {
        val response = api.get(key, ChannelCommentActionRules.replies(id, pageToken))
        val items = response.getJSONArray("items")
        check(items.length() <= 50) { "Página inválida." }
        val rows = (0 until items.length()).mapNotNull { i ->
            val item = items.optJSONObject(i) ?: return@mapNotNull null
            val s = item.optJSONObject("snippet") ?: return@mapNotNull null
            val rid = item.optString("id")
            if (!ChannelCommentRules.validCommentId(rid) || s.optString("parentId") != id || s.optString("channelId") != channel) return@mapNotNull null
            ChannelReply(rid, s.optString("authorDisplayName").take(200), s.optString("textDisplay").take(10000), s.optString("publishedAt"), s.optJSONObject("authorChannelId")?.optString("value") == channel)
        }.distinctBy { it.id }
        val next = response.optString("nextPageToken").takeIf { it.isNotEmpty() }
        check(next == null || ChannelCommentRules.validToken(next)) { "Paginação inválida." }
        return ChannelRepliesPage(rows, next)
    }
    suspend fun verifyOwner(channel: String, token: String) {
        currentCoroutineContext().ensureActive()
        val result = request(ChannelCommentActionRules.mine(), token)
        val items = result.getJSONArray("items")
        check(result.optString("nextPageToken").isEmpty() && ChannelCommentActionRules.owns(channel, (0 until items.length()).map { items.getJSONObject(it).getString("id") })) { "A conta autorizada não corresponde exclusivamente ao canal selecionado." }
        currentCoroutineContext().ensureActive()
    }
    private suspend fun verifyTarget(channel: String, token: String, id: String) {
        verifyOwner(channel, token)
        val items = request(ChannelCommentActionRules.comment(id), token).getJSONArray("items")
        check(items.length() == 1) { "Comentário não disponível." }
        val item = items.getJSONObject(0); val s = item.getJSONObject("snippet")
        check(ChannelCommentActionRules.target(channel, id, s.optString("channelId"), item.optString("id"), s.optString("parentId"))) { "Comentário não pertence ao canal selecionado ou não é principal." }
        currentCoroutineContext().ensureActive()
    }
    suspend fun reply(channel: String, token: String, id: String, text: String) {
        require(ChannelCommentActionRules.replyText(text))
        verifyTarget(channel, token, id)
        val body = JSONObject().put("snippet", JSONObject().put("parentId", id).put("textOriginal", text))
        request(ChannelCommentActionRules.insert(), token, write = true, body = body)
    }
    suspend fun reject(channel: String, token: String, id: String) {
        verifyTarget(channel, token, id)
        request(ChannelCommentActionRules.reject(id), token, write = true)
    }
    private fun request(url: String, token: String, write: Boolean = false, body: JSONObject? = null): JSONObject {
        require(token.isNotBlank() && token.none { it.isWhitespace() || it.isISOControl() })
        val conn = URL(url).openConnection() as HttpsURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 15000; conn.readTimeout = 20000
            conn.requestMethod = if (write) "POST" else "GET"
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.setRequestProperty("Accept", "application/json")
            if (write) {
                val bytes = body?.toString()?.toByteArray(Charsets.UTF_8) ?: ByteArray(0)
                conn.doOutput = true
                conn.setFixedLengthStreamingMode(bytes.size)
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.outputStream.use { it.write(bytes) }
            }
            val status = conn.responseCode
            if (write && status in 200..299) return JSONObject()
            check(status == 200) { when (status) {
                401 -> "Autorização expirada. Feche e autorize novamente."
                403 -> "Acesso negado. Confira conta, escopo e cota no Google Cloud."
                404 -> "Comentário indisponível. Atualize a lista."
                429 -> "Limite de consultas atingido."
                else -> "YouTube retornou HTTP $status. Confira a publicação antes de tentar novamente."
            } }
            val out = java.io.ByteArrayOutputStream()
            conn.inputStream.use { input ->
                val buffer = ByteArray(4096)
                while (true) { val n = input.read(buffer); if (n < 0) break; check(out.size() + n <= 1024 * 1024) { "Resposta muito grande." }; out.write(buffer,0,n) }
            }
            return JSONObject(out.toString("UTF-8"))
        } catch (e: IllegalStateException) { throw e }
        catch (_: Exception) { throw IllegalStateException(if (write) "Resultado incerto. Confira no YouTube antes de tentar novamente." else "Não foi possível verificar a autorização ou o comentário.") }
        finally { conn.disconnect() }
    }
}
