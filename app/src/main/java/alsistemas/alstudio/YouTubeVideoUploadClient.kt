package alsistemas.alstudio

import android.content.ContentResolver
import android.net.Uri
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

/** A single explicitly confirmed upload, no retry, token or session persistence. */
internal data class ChannelUploadResult(val id: String, val visibility: String?, val scheduledConfirmed: Boolean = false)

internal class YouTubeVideoUploadClient(private val resolver: ContentResolver, private val owner: YouTubeCommentActionsClient) {
    suspend fun upload(channel: String, token: String, uri: Uri, size: Long, mime: String,
        draft: ChannelVideoUploadDraft, progress: suspend (Long) -> Unit): ChannelUploadResult {
        require(draft.valid() && ChannelVideoUploadRules.validSize(size) && uri.scheme == "content" && ChannelVideoUploadRules.validMime(mime))
        require(token.isNotBlank() && token.none { it.isWhitespace() || it.isISOControl() })
        val ctx = currentCoroutineContext()
        // Recheck readable source and length before any write.
        resolver.openAssetFileDescriptor(uri, "r")?.use { check(it.length == size) { "O arquivo mudou. Selecione novamente." } }
            ?: error("Arquivo indisponível.")
        val status = JSONObject().put("privacyStatus", draft.visibility).put("selfDeclaredMadeForKids", draft.kids!!).put("containsSyntheticMedia", draft.synthetic!!)
        draft.publishAt?.let { status.put("publishAt", it) }
        val body = JSONObject().put("snippet", JSONObject().put("title", draft.title.trim()).put("description", draft.fullDescription).put("categoryId", "22"))
            .put("status", status)
            .toString().toByteArray(Charsets.UTF_8)
        owner.verifyOwner(channel, token)
        ctx.ensureActive()
        require(ChannelScheduleRules.valid(draft.publishAt, draft.visibility)) { "Horário de publicação muito próximo." }
        val start = connection("https://www.googleapis.com/upload/youtube/v3/videos?uploadType=resumable&part=snippet%2Cstatus", token, "POST")
        val session = try {
            start.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            start.setRequestProperty("X-Upload-Content-Length", size.toString())
            start.setRequestProperty("X-Upload-Content-Type", mime)
            start.doOutput = true
            start.setFixedLengthStreamingMode(body.size)
            start.outputStream.use { it.write(body) }
            check(start.responseCode in 200..299) { "Não foi possível iniciar o envio (HTTP ${start.responseCode})." }
            start.getHeaderField("Location")?.takeIf(ChannelVideoUploadRules::validSession) ?: error("Sessão de envio inválida.")
        } finally { start.disconnect() }
        ctx.ensureActive()
        val put = connection(session, token, "PUT")
        try {
            put.doOutput = true
            put.setRequestProperty("Content-Type", mime)
            put.setRequestProperty("Content-Range", "bytes 0-${size - 1}/$size")
            put.setFixedLengthStreamingMode(size)
            val input = resolver.openInputStream(uri) ?: error("Arquivo indisponível.")
            input.use { source ->
                put.outputStream.use { out ->
                    val buffer = ByteArray(256 * 1024)
                    var sent = 0L
                    var last = 0L
                    while (sent < size) {
                        ctx.ensureActive()
                        val count = source.read(buffer, 0, minOf(buffer.size.toLong(), size - sent).toInt())
                        check(count > 0) { "Arquivo incompleto." }
                        out.write(buffer, 0, count)
                        sent += count
                        if (sent == size || sent - last >= 1024 * 1024) { progress(sent); last = sent }
                    }
                    ctx.ensureActive()
                }
            }
            ctx.ensureActive()
            check(put.responseCode in 200..299) { "Envio não confirmado (HTTP ${put.responseCode}). Confira o YouTube Studio antes de tentar novamente." }
            // A response is small; cap reads and never expose server bodies or session URLs.
            val raw = put.inputStream.use { stream ->
                val bytes = java.io.ByteArrayOutputStream(); val buf = ByteArray(8192)
                while (true) { val n = stream.read(buf); if (n < 0) break; check(bytes.size() + n <= 1024 * 1024); bytes.write(buf, 0, n) }
                bytes.toString("UTF-8")
            }
            val response = JSONObject(raw)
            val id = response.optString("id")
            check(ChannelVideoUploadRules.validVideoId(id) && response.optJSONObject("snippet")?.optString("channelId") == channel) { "Resultado não confirmado. Confira o YouTube Studio." }
            return ChannelUploadResult(id, response.optJSONObject("status")?.optString("privacyStatus")?.takeIf { it in listOf("private", "public", "unlisted") },
                ChannelScheduleRules.confirmed(draft.publishAt, response.optJSONObject("status")?.optString("publishAt")))
        } finally { put.disconnect() }
    }
    private fun connection(url: String, token: String, method: String): HttpsURLConnection = (URL(url).openConnection() as HttpsURLConnection).apply {
        instanceFollowRedirects = false
        connectTimeout = 15000
        readTimeout = 60000
        requestMethod = method
        setRequestProperty("Authorization", "Bearer $token")
    }
}
