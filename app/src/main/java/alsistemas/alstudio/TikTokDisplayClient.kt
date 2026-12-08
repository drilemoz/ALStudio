package alsistemas.alstudio

import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class TikTokUser(val id: String, val username: String, val name: String,
    val followers: Long?, val following: Long?, val likes: Long?, val videos: Long?)
internal data class TikTokVideo(val id: String, val title: String, val views: Long?, val likes: Long?, val comments: Long?, val shares: Long?)
internal data class TikTokReport(val user: TikTokUser, val videos: List<TikTokVideo>, val partial: Boolean, val recordedAt: Long)

/** Fixed read-only endpoints; POST is required by video/list and never publishes content. */
internal object TikTokDisplayClient {
    private const val USER = "https://open.tiktokapis.com/v2/user/info/?fields=open_id,username,display_name,follower_count,following_count,likes_count,video_count"
    private const val VIDEOS = "https://open.tiktokapis.com/v2/video/list/?fields=id,title,view_count,like_count,comment_count,share_count"
    fun user(token: String, expected: String): TikTokUser {
        val u = request(token, false, null).optJSONObject("user") ?: error("Perfil não retornado.")
        val username = u.optString("username")
        check(TikTokDisplayRules.username("@$username") == expected) { "A conta autorizada não corresponde ao perfil. Confira @usuário e user.info.profile." }
        val id = u.optString("open_id")
        check(id.isNotBlank() && id.length <= 256) { "Identidade do perfil indisponível." }
        return TikTokUser(id, username, u.optString("display_name").take(200),
            TikTokDisplayRules.count(u.optString("follower_count")), TikTokDisplayRules.count(u.optString("following_count")),
            TikTokDisplayRules.count(u.optString("likes_count")), TikTokDisplayRules.count(u.optString("video_count")))
    }
    suspend fun collect(token: String, expected: String, confirmedId: String): TikTokReport {
        val user = user(token, expected)
        check(user.id == confirmedId) { "A identidade do perfil mudou. Teste novamente." }
        val videos = linkedMapOf<String, TikTokVideo>()
        var cursor: Long? = null
        var partial = true
        for (page in 0 until TikTokDisplayRules.MAX_PAGES) {
            currentCoroutineContext().ensureActive()
            val body = JSONObject().put("max_count", TikTokDisplayRules.PAGE_SIZE)
            cursor?.let { body.put("cursor", it) }
            val data = request(token, true, body)
            val list = data.optJSONArray("videos") ?: error("Lista de vídeos indisponível.")
            check(list.length() <= TikTokDisplayRules.PAGE_SIZE) { "Página de vídeos inválida." }
            for (i in 0 until list.length()) {
                val row = list.optJSONObject(i) ?: continue
                val id = row.optString("id")
                if (!id.matches(Regex("[0-9]{1,30}"))) continue
                videos[id] = TikTokVideo(id, row.optString("title").take(300), TikTokDisplayRules.count(row.optString("view_count")), TikTokDisplayRules.count(row.optString("like_count")), TikTokDisplayRules.count(row.optString("comment_count")), TikTokDisplayRules.count(row.optString("share_count")))
            }
            if (data.opt("has_more") == false) { partial = false; break }
            cursor = TikTokDisplayRules.nextCursor(cursor, TikTokDisplayRules.count(data.optString("cursor"))) ?: break
        }
        return TikTokReport(user, videos.values.toList(), partial || (user.videos?.let { it != videos.size.toLong() } ?: false), System.currentTimeMillis())
    }
    private fun request(token: String, list: Boolean, body: JSONObject?): JSONObject {
        val secret = TikTokDisplayRules.token(token)
        val conn = URL(if (list) VIDEOS else USER).openConnection() as HttpsURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 15_000; conn.readTimeout = 20_000
            conn.requestMethod = if (list) "POST" else "GET"
            conn.setRequestProperty("Authorization", "Bearer $secret")
            conn.setRequestProperty("Accept", "application/json")
            if (list) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(checkNotNull(body).toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = conn.responseCode
            check(status == 200) { when (status) {
                401, 403 -> "Token expirado, inválido ou sem as permissões necessárias."
                429 -> "Limite de consultas TikTok atingido."
                else -> "Consulta TikTok recusada (HTTP $status)."
            } }
            val bytes = conn.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(4096)
                while (true) { val n = input.read(buffer); if (n < 0) break
                    check(out.size() + n <= 1024 * 1024) { "Resposta muito grande." }; out.write(buffer, 0, n) }
                out.toByteArray()
            }
            val result = JSONObject(String(bytes, Charsets.UTF_8))
            check(result.optJSONObject("error")?.optString("code") == "ok") { "TikTok recusou a consulta. Confira token e permissões." }
            return result.optJSONObject("data") ?: error("Dados indisponíveis.")
        } catch (e: IllegalStateException) { throw e }
        catch (_: Exception) { throw IllegalStateException("Não foi possível consultar o TikTok.") }
        finally { conn.disconnect() }
    }
}
