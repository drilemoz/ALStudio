package alsistemas.alstudio

import android.content.ContentResolver
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

/** Explicitly confirmed, foreground-only Reel submission. No automatic retry or secret logging. */
internal class FacebookReelUploadClient(private val resolver: ContentResolver) {
    private fun connect(url: String, token: String, binary: Boolean): HttpsURLConnection = (URL(url).openConnection() as HttpsURLConnection).apply {
        instanceFollowRedirects = false
        requestMethod = "POST"; doOutput = true
        connectTimeout = 20_000; readTimeout = 60_000
        setRequestProperty("Authorization", (if (binary) "OAuth " else "Bearer ") + FacebookGraphRules.token(token))
        setRequestProperty("Content-Type", if (binary) "application/octet-stream" else "application/x-www-form-urlencoded")
        setRequestProperty("Accept", "application/json")
    }
    private fun response(c: HttpsURLConnection): JSONObject {
        check(c.responseCode in 200..299) { "Meta recusou a operação (HTTP ${c.responseCode}). Confira permissões e o painel da Página." }
        val bytes = c.inputStream.use { input ->
            val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(4096)
            while (true) { val n = input.read(buffer); if (n < 0) break; check(out.size() + n <= 1024 * 1024); out.write(buffer, 0, n) }; out.toByteArray()
        }
        return JSONObject(String(bytes, Charsets.UTF_8)).also { check(!it.has("error")) { "Meta recusou a operação." } }
    }
    private fun post(page: String, token: String, fields: Map<String,String>): JSONObject {
        val c = connect("https://graph.facebook.com/${FacebookReelRules.VERSION}/${FacebookGraphRules.pageId(page)}/video_reels", token, false)
        try {
            val bytes = FacebookReelRules.form(fields).toByteArray(Charsets.UTF_8)
            c.setFixedLengthStreamingMode(bytes.size); c.outputStream.use { it.write(bytes) }; return response(c)
        } finally { c.disconnect() }
    }
    suspend fun upload(page: String, token: String, source: ChannelUploadSource, draft: FacebookReelDraft,
        progress: suspend (Long) -> Unit, onSession: suspend (String) -> Unit, verifyBinding: () -> Unit): String {
        require(draft.valid() && FacebookReelRules.validFile(source.size, source.mime))
        val ctx = currentCoroutineContext(); ctx.ensureActive(); verifyBinding()
        FacebookGraphClient.page(token, page)
        ctx.ensureActive(); verifyBinding()
        val start = post(page, token, mapOf("upload_phase" to "start"))
        val video = start.optString("video_id"); val url = start.optString("upload_url")
        check(FacebookReelRules.validSession(url, video)) { "Sessão de envio Meta inválida." }
        onSession(video); ctx.ensureActive()
        val c = connect(url, token, true)
        try {
            c.setRequestProperty("offset", "0"); c.setRequestProperty("file_size", source.size.toString()); c.setFixedLengthStreamingMode(source.size)
            val input = resolver.openInputStream(source.uri) ?: error("Arquivo indisponível.")
            input.use { stream -> c.outputStream.use { output ->
                val buffer = ByteArray(256 * 1024); var sent = 0L
                while (sent < source.size) { ctx.ensureActive(); val n = stream.read(buffer, 0, minOf(buffer.size.toLong(), source.size - sent).toInt()); check(n > 0); output.write(buffer, 0, n); sent += n; progress(sent) }
                check(stream.read() == -1) { "O arquivo foi alterado." }
            } }
            check(response(c).optBoolean("success")) { "Transmissão não confirmada." }
        } finally { c.disconnect() }
        ctx.ensureActive(); verifyBinding(); FacebookGraphClient.page(token, page); ctx.ensureActive(); verifyBinding()
        val finish = post(page, token, mapOf("upload_phase" to "finish", "video_id" to video, "video_state" to "PUBLISHED", "title" to draft.title.trim(), "description" to draft.text, "is_ai_generated" to draft.ai.toString()))
        check(finish.optBoolean("success")) { "Finalização não confirmada." }; return video
    }
}
