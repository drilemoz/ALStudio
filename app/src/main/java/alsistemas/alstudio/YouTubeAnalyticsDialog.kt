package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.AuthorizationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Consentimento explícito, somente leitura. Token e relatório nunca persistidos. */
@Composable internal fun YouTubeAnalyticsDialog(channelId: String, onDismiss: () -> Unit) {
    StatsCompactDialog("YouTube Analytics", onDismiss) {
        YouTubeAnalyticsContent(channelId, emptyMap(), true)
    }
}

@Composable internal fun YouTubeAnalyticsPanel(channelId: String, videos: Map<String, YouTubeVideo>, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        YouTubeAnalyticsContent(channelId, videos, enabled)
    }
}

@Composable private fun YouTubeAnalyticsContent(channelId: String, videos: Map<String, YouTubeVideo>, enabled: Boolean) {
    val context = LocalContext.current
    val activity = VisibleFrameCapture.findActivity(context)
    val scope = rememberCoroutineScope()
    val owner = remember(context) { YouTubeCommentActionsClient(YouTubeApiClient(context)) }
    var permissionsOpen by remember { mutableStateOf(false) }
    var needsPermission by remember { mutableStateOf(false) }
    var period by remember { mutableIntStateOf(28) }
    var kind by remember { mutableStateOf(AnalyticsReportKind.SUMMARY) }
    var periodReport by remember { mutableStateOf<YouTubeAnalyticsClient.PeriodReport?>(null) }
    val allowed by rememberUpdatedState(enabled)
    var busy by remember { mutableStateOf(false) }
    var showSetup by remember { mutableStateOf(false) }
    var showIdentity by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(true) }
    var report by remember { mutableStateOf<YouTubeAnalyticsClient.Report?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    DisposableEffect(Unit) { onDispose { active = false } }
    fun fail(text: String) { if (active) { busy = false; message = text } }
    fun collect(result: AuthorizationResult) {
        if (!active || !allowed) { fail("Consulta cancelada."); return }
        val token = result.accessToken
        if (token.isNullOrBlank() || !result.grantedScopes.orEmpty().containsAll(YouTubeAnalyticsClient.scopes)) {
            fail("Permissões necessárias não concedidas."); return
        }
        val selected = period
        val selectedKind = kind
        scope.launch {
            try {
                message = null
                withContext(Dispatchers.IO) { owner.verifyOwner(channelId, token) }
                if (selectedKind == AnalyticsReportKind.DAILY) {
                    periodReport = null
                    report = withContext(Dispatchers.IO) { YouTubeAnalyticsClient.collect(channelId, token, selected) }
                } else {
                    report = null
                    periodReport = withContext(Dispatchers.IO) { YouTubeAnalyticsClient.collectPeriod(channelId, token, selected, selectedKind) }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { message = e.message ?: "Consulta indisponível." }
            catch (_: Exception) { message = "Consulta indisponível." }
            finally { busy = false }
        }
    }
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }
    fun requestReport() {
        if (!active || !allowed || busy || activity == null) return
        busy = true; message = null; report = null; periodReport = null; needsPermission = false
        YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.analytics, onResult = { result ->
            if (active && allowed) {
                if (result.hasResolution()) { needsPermission = true; fail("Configure as permissões do YouTube para carregar o Analytics.") }
                else collect(result)
            } else fail("Consulta cancelada.")
        }, onError = { needsPermission = true; fail("Não foi possível recuperar a autorização. Confira a conexão e as permissões.") })
    }
    if (permissionsOpen) YouTubePermissionsDialog(channelId, onDismiss = { permissionsOpen = false }, required = YouTubeAuthorizationCenter.analytics, onAuthorized = { permissionsOpen = false; requestReport() })
    LaunchedEffect(channelId, kind, period, enabled) {
        if (enabled && !busy) requestReport()
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Estatísticas privadas • por período", style = MaterialTheme.typography.titleSmall)
        Text(if (report != null || periodReport != null) "Consulta autorizada nesta sessão" else "Consulta do canal proprietário", style = MaterialTheme.typography.bodySmall)
        Text("Carrega automaticamente com autorização existente.", style = MaterialTheme.typography.bodySmall)
        Text("Dados oficiais por período, separados dos totais públicos. Sem gravação local ou envio à IA.", style = MaterialTheme.typography.bodySmall)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AnalyticsReportKind.values().forEach { item ->
                FilterChip(selected = kind == item, onClick = {
                    kind = item; report = null; periodReport = null; message = null
                }, label = { Text(item.label) }, enabled = enabled && !busy)
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(7, 28, 90).forEach { n ->
                FilterChip(selected = period == n, onClick = {
                    period = n; report = null; periodReport = null; message = null
                }, label = { Text("$n dias") }, enabled = enabled && !busy)
            }
        }
        Button(onClick = { if (needsPermission) permissionsOpen = true else requestReport() }, enabled = enabled && !busy && activity != null, modifier = Modifier.fillMaxWidth()) {
            Text(if (report != null || periodReport != null) "Consultar novamente" else if (needsPermission) "Configurar permissões" else "Consultar")
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        message?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { permissionsOpen = true }, enabled = !busy) { Text("Permissões do YouTube") }
        }
        periodReport?.let { r ->
            Text("Período solicitado: ${r.start} a ${r.end} (Pacífico).")
            Text("O YouTube pode omitir dias recentes e dados indisponíveis. Não equivale a zero.", style = MaterialTheme.typography.bodySmall)
            if (r.rows.isEmpty()) Text("Nenhum dado disponível.")
            if (r.kind == AnalyticsReportKind.SUMMARY) r.rows.firstOrNull()?.let { row ->
                AnalyticsMetricCards(row)
            } else {
                Text("Até 50 vídeos por visualizações no período • ${r.rows.size} retornados", style = MaterialTheme.typography.titleSmall)
                r.rows.forEach { row ->
                    HorizontalDivider()
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val video = row.videoId?.let { videos[it] }
                        ChannelThumbnail(video, Modifier.size(width = 80.dp, height = 45.dp), visibleOnly = true)
                        Text(video?.title?.takeIf { it.isNotBlank() } ?: row.videoId.orEmpty(), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    }
                    Text("Visualizações: ${statsNumber(row.views)} • Minutos: ${statsNumber(row.minutes)}")
                    Text("Duração média: ${statsNumber(row.averageSeconds)} s • Percentual médio: ${analyticsPercentage(row.percentage)}")
                    Text("Inscritos ganhos: ${statsNumber(row.gained)} • Perdidos: ${statsNumber(row.lost)}")
                }
                Text("Inscritos por vídeo referem-se à atribuição da publicação, não ao total do canal.", style = MaterialTheme.typography.bodySmall)
            }
        }
        report?.let { r ->
            Text("Período solicitado: ${r.start} a ${r.end} (Pacífico).")
            Text("Dias retornados: ${r.rows.size}. Último dia disponível: ${r.rows.firstOrNull()?.date ?: "—"}.")
            if (r.rows.isEmpty()) Text("Nenhum dado disponível; não equivale a zero.")
            Text("O relatório pode ter atraso ou dias ausentes.", style = MaterialTheme.typography.bodySmall)
            AnalyticsDailyChart(r)
        }
        report?.rows.orEmpty().forEach { day ->
            HorizontalDivider()
            Text(day.date.toString(), style = MaterialTheme.typography.titleSmall)
            Text("Views: ${statsNumber(day.views)} • Minutos assistidos: ${statsNumber(day.minutes)}")
            Text("Duração média: ${statsNumber(day.averageSeconds)} s • Percentual médio: ${day.percentage?.let { String.format(java.util.Locale("pt", "BR"), "%.1f%%", it) } ?: "—"}")
            Text("Inscritos ganhos: ${statsNumber(day.gained)} • Perdidos: ${statsNumber(day.lost)}")
        }
        HorizontalDivider()
        Text("Receitas e retenção por trecho: não disponíveis nesta integração. Percentual médio não é uma curva de retenção.", style = MaterialTheme.typography.bodySmall)
        StatsHelpFooter("Configurar autorização / resolver erros") { showSetup = !showSetup }
        if (showSetup) {
            StatsCopyValue("ID do canal", channelId)
            Text("1. No mesmo projeto, ative YouTube Analytics API e YouTube Data API.\n2. Configure o Google Auth Platform, público Externo.\n3. Em Público, adicione o Gmail proprietário como usuário de teste.\n4. Crie um cliente OAuth Android com o pacote e SHA-1 da instalação.\n5. Em Acesso a dados, confira os escopos youtube.readonly e yt-analytics.readonly.\n6. Volte e autorize a conta proprietária.", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/library/youtubeanalytics.googleapis.com") }, enabled = !busy, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Ativar API") }
                OutlinedButton(onClick = { open("https://console.cloud.google.com/auth/clients") }, enabled = !busy, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Cliente OAuth") }
            }
            StatsActionRow("Usuários de teste", "Público • resolver 403 access_denied", enabled = !busy) { open("https://console.cloud.google.com/auth/audience") }
            StatsActionRow("Acesso a dados", "Permissões somente leitura", enabled = !busy) { open("https://console.cloud.google.com/auth/scopes") }
            StatsActionRow("Identificação do aplicativo", "Copiar pacote, SHA-1 e SHA-256", enabled = !busy) { showIdentity = true }
            StatsActionRow("Gerenciar ou revogar acesso Google", enabled = !busy) { open("https://myaccount.google.com/connections") }
        }
    }
    if (showIdentity) AppIdentityDialog { showIdentity = false }
}

private fun analyticsPercentage(value: Double?): String = value?.let { String.format(java.util.Locale("pt", "BR"), "%.1f%%", it) } ?: "—"

@Composable private fun AnalyticsMetricCards(row: YouTubeAnalyticsClient.MetricRow) {
    val metrics = listOf(
        "Visualizações" to statsNumber(row.views),
        "Minutos assistidos (estimados)" to statsNumber(row.minutes),
        "Duração média (s)" to statsNumber(row.averageSeconds),
        "Percentual médio" to analyticsPercentage(row.percentage),
        "Inscritos ganhos" to statsNumber(row.gained),
        "Inscritos perdidos" to statsNumber(row.lost)
    )
    metrics.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { (label, value) ->
                Card(Modifier.weight(1f)) { Column(Modifier.padding(10.dp)) { Text(label, style = MaterialTheme.typography.labelSmall); Text(value, style = MaterialTheme.typography.titleMedium) } }
            }
        }
    }
}

@Composable private fun AnalyticsDailyChart(report: YouTubeAnalyticsClient.Report) {
    var minutes by remember { mutableStateOf(false) }
    val series = AnalyticsReportRules.series(report.start, report.end, report.rows.associate { it.date to if (minutes) it.minutes else it.views })
    val color = MaterialTheme.colorScheme.primary
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !minutes, onClick = { minutes = false }, label = { Text("Visualizações") })
        FilterChip(selected = minutes, onClick = { minutes = true }, label = { Text("Minutos") })
    }
    val maximum = series.filterNotNull().maxOrNull()
    if (maximum == null) { Text("Sem valores disponíveis para o gráfico."); return }
    Text("Maior valor diário: ${statsNumber(maximum)}", style = MaterialTheme.typography.labelSmall)
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val slot = size.width / series.size
        series.forEachIndexed { index, value ->
            if (value != null) {
                val h = if (maximum > 0L) (value.toDouble() / maximum.toDouble() * size.height).toFloat() else 0f
                drawRect(color, Offset(index * slot, size.height - h), Size(slot * .75f, h))
            }
        }
    }
    Text("${report.start} → ${report.end} • espaços sem dados não são zeros; consulte a lista diária.", style = MaterialTheme.typography.labelSmall)
}
