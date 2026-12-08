package alsistemas.alstudio

import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.ZoneId
import javax.net.ssl.HttpsURLConnection

internal object YouTubeAnalyticsClient {
    val scopes = listOf("https://www.googleapis.com/auth/youtube.readonly", "https://www.googleapis.com/auth/yt-analytics.readonly")
    private val columns = listOf("day", "views", "estimatedMinutesWatched", "averageViewDuration", "averageViewPercentage", "subscribersGained", "subscribersLost")
    data class Day(val date: LocalDate, val views: Long?, val minutes: Long?, val averageSeconds: Long?, val percentage: Double?, val gained: Long?, val lost: Long?)
    data class Report(val start: LocalDate, val end: LocalDate, val rows: List<Day>)
    data class MetricRow(val videoId: String?, val views: Long?, val minutes: Long?, val averageSeconds: Long?, val percentage: Double?, val gained: Long?, val lost: Long?)
    data class PeriodReport(val start: LocalDate, val end: LocalDate, val rows: List<MetricRow>, val kind: AnalyticsReportKind)
    fun collectPeriod(channelId: String, token: String, days: Int, kind: AnalyticsReportKind): PeriodReport {
        val (start, end) = range(days)
        return collectPeriod(channelId, token, start, end, kind)
    }
    fun collectPeriod(channelId: String, token: String, start: LocalDate, end: LocalDate, kind: AnalyticsReportKind): PeriodReport {
        require(kind != AnalyticsReportKind.DAILY)
        require(AnalyticsReportRules.validRange(start, end, lastCompletedDay()))
        val params = baseParams(channelId, start, end).toMutableMap()
        if (kind == AnalyticsReportKind.VIDEOS) {
            params["dimensions"] = "video"; params["sort"] = "-views"; params["maxResults"] = "50"
        }
        return parsePeriod(request(params, token), start, end, kind)
    }
    private fun range(days: Int): Pair<LocalDate, LocalDate> {
        val range = AnalyticsReportRules.preset(days, lastCompletedDay())
        return range.start to range.end
    }
    fun lastCompletedDay(): LocalDate = LocalDate.now(ZoneId.of("America/Los_Angeles")).minusDays(1)
    private fun baseParams(channelId: String, start: LocalDate, end: LocalDate): Map<String, String> {
        require(YouTubeApiRules.channel(channelId)?.let { it.parameter == "id" && it.value == channelId } == true)
        return mapOf("ids" to "channel==$channelId", "startDate" to start.toString(), "endDate" to end.toString(), "metrics" to columns.drop(1).joinToString(","))
    }
    internal fun parsePeriod(json: JSONObject, start: LocalDate, end: LocalDate, kind: AnalyticsReportKind): PeriodReport {
        require(kind != AnalyticsReportKind.DAILY)
        val headers = json.getJSONArray("columnHeaders")
        val names = (0 until headers.length()).map { headers.getJSONObject(it).getString("name") }
        val expected = columns.drop(1) + if (kind == AnalyticsReportKind.VIDEOS) listOf("video") else emptyList()
        check(names.size == expected.size && names.toSet() == expected.toSet()) { "Colunas inesperadas no relatório." }
        val rows = json.optJSONArray("rows") ?: return PeriodReport(start, end, emptyList(), kind)
        check(rows.length() <= if (kind == AnalyticsReportKind.VIDEOS) 50 else 1) { "Relatório excede o limite." }
        val seen = mutableSetOf<String>()
        val result = (0 until rows.length()).map { i ->
            val r = rows.getJSONArray(i)
            check(r.length() == names.size) { "Linha incompleta." }
            fun number(name: String) = r.opt(names.indexOf(name))?.toString()?.toLongOrNull()?.takeIf { it >= 0 }
            val id = if (kind == AnalyticsReportKind.VIDEOS) r.getString(names.indexOf("video")).also {
                check(AnalyticsReportRules.validVideo(it) && seen.add(it)) { "Vídeo inválido ou repetido." }
            } else null
            val percentage = r.opt(names.indexOf("averageViewPercentage"))?.toString()?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
            MetricRow(id, number("views"), number("estimatedMinutesWatched"), number("averageViewDuration"), percentage, number("subscribersGained"), number("subscribersLost"))
        }
        return PeriodReport(start, end, result, kind)
    }
    fun collect(channelId: String, token: String, days: Int): Report {
        val (start, end) = range(days)
        return collect(channelId, token, start, end)
    }
    fun collect(channelId: String, token: String, start: LocalDate, end: LocalDate): Report {
        require(AnalyticsReportRules.validRange(start, end, lastCompletedDay()))
        val params = baseParams(channelId, start, end) + mapOf("dimensions" to "day", "sort" to "day")
        return parse(request(params, token), start, end)
    }
    private fun request(params: Map<String, String>, token: String): JSONObject {
        require(token.isNotBlank() && token.none { it.isWhitespace() || it.isISOControl() })
        val url = "https://youtubeanalytics.googleapis.com/v2/reports?" + params.entries.joinToString("&") { (k, v) -> "$k=${URLEncoder.encode(v, "UTF-8")}" }
        val conn = URL(url).openConnection() as HttpsURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.requestMethod = "GET"
            conn.connectTimeout = 15_000; conn.readTimeout = 20_000
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.setRequestProperty("Accept", "application/json")
            val status = conn.responseCode
            check(status == 200) { when (status) {
                401 -> "Autorização expirada. Autorize novamente."
                403 -> "Acesso negado. Confira a conta proprietária, os escopos e a Analytics API no Google Cloud."
                400 -> "Consulta recusada. Confira a configuração OAuth e o canal."
                429 -> "Limite de consultas atingido."
                else -> "YouTube Analytics indisponível (HTTP $status)."
            } }
            val bytes = conn.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(4096)
                while (true) {
                    val n = input.read(buffer); if (n < 0) break
                    check(out.size() + n <= 512 * 1024) { "Resposta muito grande." }
                    out.write(buffer, 0, n)
                }
                out.toByteArray()
            }
            return JSONObject(String(bytes, Charsets.UTF_8))
        } catch (e: IllegalStateException) { throw e }
        catch (_: Exception) { throw IllegalStateException("Não foi possível consultar o Analytics. Confira a conexão e a configuração.") }
        finally { conn.disconnect() }
    }
    internal fun parse(json: JSONObject, start: LocalDate, end: LocalDate): Report {
        val headers = json.getJSONArray("columnHeaders")
        val names = (0 until headers.length()).map { headers.getJSONObject(it).getString("name") }
        check(names.size == columns.size && names.toSet() == columns.toSet()) { "Colunas inesperadas no relatório." }
        val rows = json.optJSONArray("rows") ?: return Report(start, end, emptyList())
        check(rows.length() <= 90) { "Relatório excede o período." }
        val dates = mutableSetOf<LocalDate>()
        val result = (0 until rows.length()).map { i ->
            val r = rows.getJSONArray(i)
            check(r.length() == names.size) { "Linha incompleta." }
            fun number(name: String): Long? = r.opt(names.indexOf(name))?.toString()?.toLongOrNull()?.takeIf { it >= 0 }
            val date = LocalDate.parse(r.getString(names.indexOf("day")))
            check(date in start..end && dates.add(date)) { "Data inválida ou repetida." }
            val percentage = r.opt(names.indexOf("averageViewPercentage"))?.toString()?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
            Day(date, number("views"), number("estimatedMinutesWatched"), number("averageViewDuration"), percentage, number("subscribersGained"), number("subscribersLost"))
        }
        return Report(start, end, result.sortedByDescending { it.date })
    }
}
