package alsistemas.alstudio

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.AuthorizationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class DailyAnalyticsCache(val elapsedTime: Long, val wallTime: Long, val report: YouTubeAnalyticsClient.Report)

/** Consentimento explícito, somente leitura. Token e relatório nunca persistidos. */
@Composable internal fun YouTubeAnalyticsDialog(channelId: String, onDismiss: () -> Unit) {
    StatsCompactDialog("YouTube Analytics", onDismiss) {
        key(channelId) { YouTubeAnalyticsContent(channelId, emptyMap(), true) }
    }
}

@Composable internal fun YouTubeAnalyticsPanel(channelId: String, videos: Map<String, YouTubeVideo>, modifier: Modifier = Modifier, enabled: Boolean = true, refreshRequest: Int = 0) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        key(channelId) { YouTubeAnalyticsContent(channelId, videos, enabled, refreshRequest) }
    }
}

@Composable private fun YouTubeAnalyticsContent(channelId: String, videos: Map<String, YouTubeVideo>, enabled: Boolean, refreshRequest: Int = 0) {
    val context = LocalContext.current
    val activity = VisibleFrameCapture.findActivity(context)
    val scope = rememberCoroutineScope()
    val owner = remember(context) { YouTubeCommentActionsClient(YouTubeApiClient(context)) }
    var permissionsOpen by remember { mutableStateOf(false) }
    var needsPermission by remember { mutableStateOf(false) }
    var period by remember { mutableStateOf(AnalyticsReportRules.preset(AnalyticsReportRules.DEFAULT_DAYS, YouTubeAnalyticsClient.lastCompletedDay())) }
    var presetDays by remember { mutableIntStateOf(AnalyticsReportRules.DEFAULT_DAYS) }
    var calendarOpen by remember { mutableStateOf(false) }
    var customOpen by remember { mutableStateOf(false) }
    var dailyCache by remember(channelId) { mutableStateOf<DailyAnalyticsCache?>(null) }
    var coverage by remember(channelId) { mutableStateOf<YouTubeAnalyticsClient.Report?>(null) }
    var collectedAt by remember { mutableStateOf<Long?>(null) }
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
    fun fail(text: String) { if (active) { dailyCache = null; busy = false; message = text } }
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
                suspend fun daily(): YouTubeAnalyticsClient.Report {
                    val now = android.os.SystemClock.elapsedRealtime()
                    dailyCache?.let { (at, _, cached) ->
                        if (cached.start == selected.start && cached.end == selected.end &&
                            ChannelCacheRules.fresh(now, at, ChannelCacheRules.ANALYTICS_TTL_MS)) return cached
                    }
                    return withContext(Dispatchers.IO) { YouTubeAnalyticsClient.collect(channelId, token, selected.start, selected.end) }
                        .also { dailyCache = DailyAnalyticsCache(android.os.SystemClock.elapsedRealtime(), System.currentTimeMillis(), it) }
                }
                if (selectedKind == AnalyticsReportKind.DAILY) {
                    periodReport = null
                    report = daily()
                    coverage = report
                } else {
                    report = null
                    periodReport = withContext(Dispatchers.IO) { YouTubeAnalyticsClient.collectPeriod(channelId, token, selected.start, selected.end, selectedKind) }
                    // Daily coverage is channel-wide, not proof of coverage per video.
                    try {
                        coverage = daily()
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) { coverage = null }
                }
                collectedAt = System.currentTimeMillis()
                if (selectedKind == AnalyticsReportKind.DAILY) collectedAt = dailyCache?.wallTime ?: collectedAt
            } catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { dailyCache = null; message = e.message ?: "Consulta indisponível." }
            catch (_: Exception) { dailyCache = null; message = "Consulta indisponível." }
            finally { busy = false }
        }
    }
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }
    fun requestReport(force: Boolean = false) {
        if (!active || !allowed || busy || activity == null) return
        if (force) dailyCache = null
        busy = true; message = null; report = null; periodReport = null; coverage = null; collectedAt = null; needsPermission = false
        YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.analytics, onResult = { result ->
            if (active && allowed) {
                if (result.hasResolution()) { needsPermission = true; fail("Configure as permissões do YouTube para carregar o Analytics.") }
                else collect(result)
            } else fail("Consulta cancelada.")
        }, onError = { needsPermission = true; fail("Não foi possível recuperar a autorização. Confira a conexão e as permissões.") })
    }
    if (permissionsOpen) YouTubePermissionsDialog(channelId, onDismiss = { permissionsOpen = false }, required = YouTubeAuthorizationCenter.analytics, onAuthorized = { permissionsOpen = false; requestReport(force = true) })
    LaunchedEffect(channelId, kind, period, enabled) {
        if (enabled && !busy) requestReport()
    }
    var handledRefresh by remember(channelId) { mutableIntStateOf(refreshRequest) }
    LaunchedEffect(refreshRequest, enabled, busy) {
        if (enabled && !busy && handledRefresh != refreshRequest) {
            handledRefresh = refreshRequest
            requestReport(force = true)
        }
    }
    if (customOpen) AnalyticsCustomRangeDialog(period, onDismiss = { customOpen = false }, onApply = {
        presetDays = 0; period = it; customOpen = false
    })
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Analytics", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Box {
                TextButton(onClick = { calendarOpen = true }, enabled = enabled && !busy, contentPadding = PaddingValues(horizontal = 6.dp)) {
                    Icon(Icons.Default.DateRange, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (presetDays == 0) "Datas" else "$presetDays dias", style = MaterialTheme.typography.labelMedium)
                }
                DropdownMenu(expanded = calendarOpen, onDismissRequest = { calendarOpen = false }) {
                    listOf(7, 28, 90).forEach { n ->
                        DropdownMenuItem(text = { Text("Últimos $n dias") }, onClick = {
                            presetDays = n; period = AnalyticsReportRules.preset(n, YouTubeAnalyticsClient.lastCompletedDay()); calendarOpen = false
                        })
                    }
                    DropdownMenuItem(text = { Text("Personalizado") }, onClick = { calendarOpen = false; customOpen = true })
                }
            }
            IconButton(onClick = { showSetup = true }) { Icon(Icons.Default.HelpOutline, "Informações sobre Analytics") }
            IconButton(onClick = { requestReport(force = true) }, enabled = enabled && !busy && activity != null) { Icon(Icons.Default.Refresh, "Atualizar Analytics") }
        }
        Text("${analyticsDate(period.start)} – ${analyticsDate(period.end)} • Pacífico", style = MaterialTheme.typography.labelSmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AnalyticsReportKind.values().forEach { item ->
                FilterChip(selected = kind == item, onClick = { kind = item }, label = { Text(item.label, maxLines = 1) }, enabled = enabled && !busy, modifier = Modifier.weight(1f))
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        collectedAt?.let { Text("Consulta: ${statsDate(it)}", style = MaterialTheme.typography.labelSmall) }
        if (report != null || periodReport != null) {
            val last = coverage?.let { AnalyticsReportRules.lastAvailable(it.rows.map { day -> day.date }) }
            Text(if (last != null) "Último dia disponível (canal): ${analyticsDate(last)}" else if (coverage != null) "Sem dias disponíveis na consulta diária." else "Cobertura diária não confirmada.", style = MaterialTheme.typography.labelSmall)
            if (coverage != null && kind != AnalyticsReportKind.DAILY) dailyCache?.let { Text("Cobertura consultada: ${statsDate(it.wallTime)}", style = MaterialTheme.typography.labelSmall) }
        }
        message?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (needsPermission) TextButton(onClick = { permissionsOpen = true }, enabled = !busy) { Text("Abrir central de permissões") }
        }
        periodReport?.let { r ->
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
                        Text(video?.title?.takeIf { it.isNotBlank() } ?: row.videoId.orEmpty(), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Text("Views: ${statsNumber(row.views)} • Horas: ${AnalyticsReportRules.hours(row.minutes)}", style = MaterialTheme.typography.bodySmall)
                    Text("Média: ${statsNumber(row.averageSeconds)} s • ${analyticsPercentage(row.percentage)}", style = MaterialTheme.typography.bodySmall)
                    Text("Inscritos: +${statsNumber(row.gained)} / −${statsNumber(row.lost)}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        report?.let { r ->
            Text("${r.rows.size} dias retornados", style = MaterialTheme.typography.labelSmall)
            if (r.rows.isEmpty()) Text("Nenhum dado disponível; não equivale a zero.")
            AnalyticsDailyChart(r)
        }
        report?.rows.orEmpty().forEach { day ->
            HorizontalDivider()
            Text(analyticsDate(day.date), style = MaterialTheme.typography.titleSmall)
            Text("Views: ${statsNumber(day.views)} • Horas: ${AnalyticsReportRules.hours(day.minutes)}", style = MaterialTheme.typography.bodySmall)
            Text("Média: ${statsNumber(day.averageSeconds)} s • ${analyticsPercentage(day.percentage)}", style = MaterialTheme.typography.bodySmall)
            Text("Inscritos: +${statsNumber(day.gained)} / −${statsNumber(day.lost)}", style = MaterialTheme.typography.bodySmall)
        }
    }
    if (showSetup) StatsCompactDialog("Sobre Analytics", { showSetup = false }) {
            Text("Dados privados oficiais do canal proprietário, separados dos totais públicos. O YouTube pode omitir dias recentes ou dados indisponíveis; ausência não equivale a zero. A última data disponível vem da consulta diária do canal, não garante cobertura por vídeo. Horário da consulta é local; datas do relatório são do Pacífico. Horas assistidas são estimadas. Receitas e retenção por trecho não disponíveis; percentual médio não é curva de retenção. Inscritos por vídeo são atribuídos à publicação. Sem gravação local ou envio à IA.", style = MaterialTheme.typography.bodySmall)
            StatsActionRow("Permissões do YouTube", "Central de autorização", enabled = !busy) { showSetup = false; permissionsOpen = true }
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
    if (showIdentity) AppIdentityDialog { showIdentity = false }
}

private fun analyticsPercentage(value: Double?): String = value?.let { String.format(java.util.Locale("pt", "BR"), "%.1f%%", it) } ?: "—"

@Composable private fun AnalyticsMetricCards(row: YouTubeAnalyticsClient.MetricRow) {
    val metrics = listOf(
        "Visualizações" to statsNumber(row.views),
        "Horas assistidas" to AnalyticsReportRules.hours(row.minutes),
        "Saldo inscritos" to (AnalyticsReportRules.balance(row.gained, row.lost)?.let { (if (it > 0) "+" else "") + statsNumber(it) } ?: "—"),
        "Duração média (s)" to statsNumber(row.averageSeconds),
        "Percentual médio" to analyticsPercentage(row.percentage),
        "Inscritos ganhos" to statsNumber(row.gained),
        "Inscritos perdidos" to statsNumber(row.lost)
    )
    BoxWithConstraints(Modifier.fillMaxWidth()) {
    val columns = if (maxWidth >= 300.dp) 3 else 2
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    metrics.chunked(columns).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { (label, value) ->
                Card(Modifier.weight(1f)) { Column(Modifier.padding(7.dp)) { Text(label, style = MaterialTheme.typography.labelSmall); Text(value, style = MaterialTheme.typography.titleSmall) } }
            }
            repeat(columns - pair.size) { Spacer(Modifier.weight(1f)) }
        }
    }
    }
    }
}

private fun analyticsDate(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale("pt", "BR")))

@Composable private fun AnalyticsCustomRangeDialog(initial: AnalyticsDateRange, onDismiss: () -> Unit, onApply: (AnalyticsDateRange) -> Unit) {
    val context = LocalContext.current
    val lastDay = YouTubeAnalyticsClient.lastCompletedDay()
    var start by remember { mutableStateOf(initial.start) }
    var end by remember { mutableStateOf(initial.end) }
    val valid = AnalyticsReportRules.validRange(start, end, lastDay)
    fun pick(date: LocalDate, set: (LocalDate) -> Unit) {
        DatePickerDialog(context, { _, year, month, day -> set(LocalDate.of(year, month + 1, day)) }, date.year, date.monthValue - 1, date.dayOfMonth).apply {
            datePicker.maxDate = lastDay.atTime(12, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.show()
    }
    StatsCompactDialog("Selecionar período", onDismiss) {
        Text("Até 90 dias, incluindo início e fim.", style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { pick(start) { start = it } }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("De ${analyticsDate(start)}", style = MaterialTheme.typography.labelSmall) }
            OutlinedButton(onClick = { pick(end) { end = it } }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Até ${analyticsDate(end)}", style = MaterialTheme.typography.labelSmall) }
        }
        if (!valid) Text("Escolha um intervalo de 1 a 90 dias, até ontem no Pacífico.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { onApply(AnalyticsDateRange(start, end)) }, enabled = valid, modifier = Modifier.fillMaxWidth()) { Text("Aplicar") }
    }
}

@Composable private fun AnalyticsDailyChart(report: YouTubeAnalyticsClient.Report) {
    var minutes by remember { mutableStateOf(false) }
    val series = AnalyticsReportRules.series(report.start, report.end, report.rows.associate { it.date to if (minutes) it.minutes else it.views })
    val color = MaterialTheme.colorScheme.primary
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !minutes, onClick = { minutes = false }, label = { Text("Visualizações") })
        FilterChip(selected = minutes, onClick = { minutes = true }, label = { Text("Horas assistidas") })
    }
    val maximum = series.filterNotNull().maxOrNull()
    if (maximum == null) { Text("Sem valores disponíveis para o gráfico."); return }
    Text("Maior valor diário: ${if (minutes) AnalyticsReportRules.hours(maximum) + " h" else statsNumber(maximum)}", style = MaterialTheme.typography.labelSmall)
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
