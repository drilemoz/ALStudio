package alsistemas.alstudio

import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal data class FacebookPage(val id: String, val name: String, val followers: Long?)
internal data class FacebookInsight(val value: Long?, val endTime: String)
internal data class FacebookReport(val page: FacebookPage, val days: Int, val recordedAt: Long,
    val views: FacebookInsight?, val viewers: FacebookInsight?, val warning: String?)

internal object FacebookGraphClient {
    private const val BASE = "https://graph.facebook.com/" + FacebookGraphRules.VERSION + "/"
    fun page(token: String, id: String): FacebookPage {
        val expected = FacebookGraphRules.pageId(id)
        // /me must resolve to the Page represented by the supplied access token.
        val obj = get(token, "me?fields=id,name,followers_count")
        check(obj.optString("id") == expected) { "O token não corresponde ao ID da Página informado." }
        val name = obj.optString("name").take(200)
        check(name.isNotBlank()) { "Resposta da Página incompleta." }
        return FacebookPage(expected, name, FacebookGraphRules.count(obj.optString("followers_count")))
    }
    fun collect(token: String, id: String, days: Int): FacebookReport {
        val period = FacebookGraphRules.period(days)
        val page = page(token, id)
        var views: FacebookInsight? = null
        var viewers: FacebookInsight? = null
        var warning: String? = null
        try {
            val body = get(token, "${page.id}/insights?metric=page_media_view,page_total_media_view_unique&period=$period")
            views = insight(body, "page_media_view", period)
            viewers = insight(body, "page_total_media_view_unique", period)
            if (views?.value == null || viewers?.value == null) warning = "Algumas métricas não foram disponibilizadas pela Meta."
        } catch (e: IllegalStateException) { warning = e.message ?: "Insights indisponível." }
        return FacebookReport(page, days, System.currentTimeMillis(), views, viewers, warning)
    }
    internal fun insight(body: JSONObject, metric: String, period: String): FacebookInsight? {
        val data = body.optJSONArray("data") ?: return null
        for (i in 0 until data.length()) {
            val row = data.optJSONObject(i) ?: continue
            if (row.optString("name") != metric || row.optString("period") != period) continue
            val values = row.optJSONArray("values") ?: return null
            // Never sum rolling periods or substitute zero for missing values.
            return (0 until values.length()).mapNotNull { j ->
                val v = values.optJSONObject(j) ?: return@mapNotNull null
                val end = v.optString("end_time")
                if (!end.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9:+Z-]{5,20}"))) null
                else FacebookInsight(FacebookGraphRules.count(v.optString("value")), end)
            }.maxByOrNull { it.endTime }
        }
        return null
    }
    private fun get(token: String, path: String): JSONObject {
        val secret = FacebookGraphRules.token(token)
        val conn = URL(BASE + path).openConnection() as HttpsURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.requestMethod = "GET"
            conn.connectTimeout = 15_000; conn.readTimeout = 20_000
            conn.setRequestProperty("Authorization", "Bearer $secret")
            conn.setRequestProperty("Accept", "application/json")
            val status = conn.responseCode
            check(status == 200) { when (status) {
                400, 401 -> "Token, Página ou métrica recusada. Confira validade e permissões (HTTP $status)."
                403 -> "Acesso negado. Confira pages_read_engagement e read_insights."
                429 -> "Limite de consultas da Meta atingido."
                else -> "Meta indisponível (HTTP $status)."
            } }
            val bytes = conn.inputStream.use { input ->
                val result = java.io.ByteArrayOutputStream(); val buffer = ByteArray(4096)
                while (true) { val n = input.read(buffer); if (n < 0) break
                    check(result.size() + n <= 1024 * 1024) { "Resposta muito grande." }
                    result.write(buffer, 0, n) }
                result.toByteArray()
            }
            return JSONObject(String(bytes, Charsets.UTF_8)).also { check(!it.has("error")) { "A Meta recusou a solicitação." } }
        } catch (e: IllegalStateException) { throw e }
        catch (_: Exception) { throw IllegalStateException("Não foi possível consultar a Meta. Confira a conexão.") }
        finally { conn.disconnect() }
    }
}
