package alsistemas.alstudio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.DateFormat
import java.util.Date
import java.util.Locale

internal fun statsNumber(value: Long?): String = value?.let { NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(it) } ?: "—"
internal fun statsDate(time: Long): String = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale("pt", "BR")).format(Date(time))

@Composable internal fun StatisticsScreen(onTab: (String) -> Unit, openGemini: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { StatisticsStore(context) }
    val youtubeStore = remember(context) { YouTubeMetricsStore(context) }
    var youtubeRows by remember { mutableStateOf(emptyList<YouTubeMetrics>()) }
    var youtubeDialog by remember { mutableStateOf(false) }
    var facebookDialog by remember { mutableStateOf(false) }
    var analyticsDialog by remember { mutableStateOf(false) }
    var videosDialog by remember { mutableStateOf(false) }
    var clearYouTube by remember { mutableStateOf(false) }
    var youtubeError by remember { mutableStateOf<String?>(null) }
    var apiHistory by rememberSaveable { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf(emptyList<StatsSnapshot>()) }
    var brands by remember { mutableStateOf(emptyList<StatsBrand>()) }
    var brandId by rememberSaveable { mutableStateOf(StatsBrand.LEGACY_ID) }
    var brandMenu by remember { mutableStateOf(false) }
    var brandDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var profileDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var dialogError by remember { mutableStateOf<String?>(null) }
    var ready by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var apiSettings by remember { mutableStateOf(false) }
    var tutorial by rememberSaveable { mutableStateOf(false) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    var chartName by rememberSaveable { mutableStateOf(StatsPlatform.YOUTUBE.name) }
    var busy by remember { mutableStateOf(false) }
    var chartMenu by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf(false) }
    LaunchedEffect(store) {
        try {
            val loaded = withContext(Dispatchers.IO) { store.loadBrands() to store.load() }
            brands = loaded.first; rows = loaded.second
            if (brands.none { it.id == brandId }) brandId = StatsBrand.LEGACY_ID
            ready = true
        }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível ler os registros. Nenhum dado será sobrescrito." }
    }
    val brand = brands.firstOrNull { it.id == brandId }
    val youtubeProfile = brand?.profiles?.get(StatsPlatform.YOUTUBE)
    val facebookProfile = brand?.profiles?.get(StatsPlatform.FACEBOOK)
    LaunchedEffect(brandId, youtubeProfile?.youtubeChannelId) {
        youtubeRows = emptyList(); youtubeError = null
        try { youtubeRows = withContext(Dispatchers.IO) { youtubeStore.load(brandId, youtubeProfile?.youtubeChannelId) } }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { youtubeError = "Não foi possível ler o histórico oficial do YouTube." }
    }
    val latestYouTube = youtubeRows.lastOrNull()
    val brandRows = rows.filter { it.brandId == brandId }
    val latest = brandRows.groupBy { it.platform }.mapValues { (_, list) -> list.maxByOrNull { it.recordedAt }!! }
    val audiences = latest.values.mapNotNull { it.audience }
    val views = latest.values.mapNotNull { it.views }
    // Soma apenas números informados, com cobertura explícita. Não equivale a público único.
    fun total(values: List<Long>): String = if (values.isEmpty()) "—" else
        NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(values.fold(java.math.BigInteger.ZERO) { acc, n -> acc + java.math.BigInteger.valueOf(n) })
    val chartPlatform = StatsPlatform.valueOf(chartName)
    val officialChart = chartPlatform == StatsPlatform.YOUTUBE && apiHistory
    val points = if (officialChart) youtubeRows.filter { it.views != null }.takeLast(14).map {
        StatsSnapshot(StatsPlatform.YOUTUBE, it.recordedAt, it.subscribers, it.views, brandId)
    } else brandRows.filter { it.platform == chartPlatform && it.views != null }.sortedBy { it.recordedAt }.takeLast(14)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Estatísticas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { tutorial = true }) { Icon(Icons.Default.HelpOutline, "Tutorial de APIs") }
                IconButton(onClick = { apiSettings = true }) { Icon(Icons.Default.Settings, "Conexões de APIs") }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    TextButton(onClick = { brandMenu = true }, enabled = ready && !busy) {
                        Text(brand?.name ?: "Meus canais", modifier = Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Default.ExpandMore, "Selecionar marca")
                    }
                    DropdownMenu(expanded = brandMenu, onDismissRequest = { brandMenu = false }) {
                        brands.forEach { b -> DropdownMenuItem(text = { Text(b.name) }, onClick = { brandId = b.id; brandMenu = false; selectedName = null; profileDialog = null; dialogError = null }) }
                        HorizontalDivider()
                        DropdownMenuItem(text = { Text("Nova marca") }, onClick = { brandMenu = false; dialogError = null; brandDialog = "new" })
                    }
                }
                IconButton(onClick = { dialogError = null; brandDialog = "rename" }, enabled = ready && !busy) { Icon(Icons.Default.Edit, "Renomear marca") }
                IconButton(onClick = { dialogError = null; brandDialog = "new" }, enabled = ready && !busy) { Icon(Icons.Default.Add, "Adicionar marca") }
            }
            Text("Central de monitoramento • ${brand?.profiles?.size ?: 0}/5 perfis cadastrados", style = MaterialTheme.typography.bodySmall)

            Text("YouTube e Facebook • APIs oficiais • Gemini complementar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {
                if (youtubeProfile == null) { dialogError = null; profileDialog = StatsPlatform.YOUTUBE.name }
                else youtubeDialog = true
            }, enabled = ready && !busy && brand != null, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = ALStudioShapes.card) {
                Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text(if (youtubeProfile == null) "Cadastrar canal YouTube" else "Atualizar YouTube pela API")
            }
            OutlinedButton(onClick = { if (facebookProfile == null) { dialogError = null; profileDialog = StatsPlatform.FACEBOOK.name } else facebookDialog = true }, enabled = ready && !busy && brand != null, modifier = Modifier.fillMaxWidth()) { Text(if (facebookProfile == null) "Cadastrar Página Facebook" else "Facebook • estatísticas pela API") }
            OutlinedButton(onClick = { search = true }, enabled = ready && !busy && brand?.profiles?.isNotEmpty() == true, modifier = Modifier.fillMaxWidth()) { Text("Pesquisar canais com Gemini") }
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("YouTube • dados oficiais", fontWeight = FontWeight.Bold)
                    if (latestYouTube == null) Text("Sem coleta oficial salva.", style = MaterialTheme.typography.bodySmall)
                    else {
                        Text(latestYouTube.title, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatsMetricCard("Inscritos (públicos)", statsNumber(latestYouTube.subscribers), "Arredondados", Modifier.weight(1f))
                            StatsMetricCard("Visualizações", statsNumber(latestYouTube.views), "Total do canal", Modifier.weight(1f))
                        }
                        Text("Vídeos públicos: ${statsNumber(latestYouTube.videos)}")
                        Text("YouTube Data API v3 • consulta em ${statsDate(latestYouTube.recordedAt)}", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { clearYouTube = true }, enabled = !busy) { Text("Apagar histórico oficial") }
                    }
                    youtubeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
            OutlinedButton(onClick = { videosDialog = true }, enabled = ready && !busy && youtubeProfile?.youtubeChannelId != null, modifier = Modifier.fillMaxWidth()) { Text("Vídeos do YouTube") }
            OutlinedButton(onClick = { analyticsDialog = true }, enabled = ready && !busy && youtubeProfile?.youtubeChannelId != null, modifier = Modifier.fillMaxWidth()) { Text("YouTube Analytics • dados privados") }
            if (youtubeProfile?.youtubeChannelId == null) Text("Confirme uma coleta oficial do canal antes de consultar seus vídeos.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { apiSettings = true }, modifier = Modifier.fillMaxWidth()) { Text("Configurar APIs oficiais") }
            Text("Registros manuais (separados da API)", fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatsMetricCard("Seguidores e inscritos", total(audiences), "${audiences.size}/5 plataformas", Modifier.weight(1f))
                StatsMetricCard("Visualizações", total(views), "${views.size}/5 plataformas", Modifier.weight(1f))
            }
            Text("Somas dos últimos registros cumulativos disponíveis; datas podem diferir e públicos podem se sobrepor.", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Evolução das visualizações", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Box {
                    TextButton(onClick = { chartMenu = true }) { Text(chartPlatform.label); Icon(Icons.Default.ExpandMore, "Trocar plataforma") }
                    DropdownMenu(expanded = chartMenu, onDismissRequest = { chartMenu = false }) {
                        StatsPlatform.entries.forEach { platform -> DropdownMenuItem(text = { Text(platform.label) }, onClick = { chartName = platform.name; chartMenu = false }) }
                    }
                }
            }
            if (chartPlatform == StatsPlatform.YOUTUBE) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = apiHistory, onClick = { apiHistory = true }, label = { Text("API oficial") })
                FilterChip(selected = !apiHistory, onClick = { apiHistory = false }, label = { Text("Manuais") })
            }
            if (points.size < 2) {
                OutlinedCard(Modifier.fillMaxWidth()) { Box(Modifier.fillMaxWidth().heightIn(min = 115.dp).padding(14.dp), contentAlignment = Alignment.Center) {
                    Text("${chartPlatform.label}: registre pelo menos dois totais de visualizações para exibir o gráfico.", style = MaterialTheme.typography.bodySmall)
                } }
            } else {
                StatsLineChart(points)
                Text("${statsDate(points.first().recordedAt)} → ${statsDate(points.last().recordedAt)} • ${points.size} registros", style = MaterialTheme.typography.bodySmall)
            }
            Text("Minhas plataformas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            StatsPlatform.entries.forEach { platform ->
                val snapshot = latest[platform]
                val official = latestYouTube.takeIf { platform == StatsPlatform.YOUTUBE }
                Surface(onClick = { error = null; selectedName = platform.name }, enabled = ready && !busy, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(43.dp).background(Color(platform.color), ALStudioShapes.card), contentAlignment = Alignment.Center) {
                            Text(platform.symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(platform.label, fontWeight = FontWeight.SemiBold)
                            Text(brand?.profiles?.get(platform)?.name ?: "Perfil não cadastrado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${statsNumber(if (official != null) official.subscribers else snapshot?.audience)} ${platform.audienceLabel}", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${statsNumber(if (official != null) official.views else snapshot?.views)} views", style = MaterialTheme.typography.bodyMedium)
                            Text(if (official != null) "API oficial • manual ao tocar" else if (snapshot == null) "Registrar dados" else "Ver detalhes", style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.Default.ChevronRight, null)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Blue)
                        Text("Análise Gemini", fontWeight = FontWeight.Bold)
                    }
                    Text("Identifique vídeos em crescimento, tendências e oportunidades após a coleta validada.", style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Gerar relatório inteligente") }
                    Text("Integração de análise ainda não disponível.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { tutorial = true }, modifier = Modifier.fillMaxWidth()) { Text("Como obter as APIs") }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        MainNav("statistics", onTab)
    }
    if (facebookDialog && brand != null && facebookProfile != null) FacebookStatisticsDialog(brand.id, facebookProfile, onDismiss = { facebookDialog = false })
    if (analyticsDialog && youtubeProfile?.youtubeChannelId != null) {
        YouTubeAnalyticsDialog(youtubeProfile.youtubeChannelId, onDismiss = { analyticsDialog = false })
    }
    if (videosDialog && brand != null && youtubeProfile?.youtubeChannelId != null) {
        YouTubeVideosDialog(brand.id, youtubeProfile.youtubeChannelId, onDismiss = { videosDialog = false })
    }
    if (youtubeDialog && brand != null && youtubeProfile != null) YouTubeMetricsDialog(youtubeProfile,
        onDismiss = { youtubeDialog = false }, onSettings = { youtubeDialog = false; apiSettings = true }, onSave = { metric ->
            val bound = withContext(Dispatchers.IO) { store.bindYouTube(brand.id, youtubeProfile, metric.channelId) }
            brands = bound
            youtubeRows = withContext(Dispatchers.IO) { youtubeStore.append(brand.id, metric.channelId, metric) }
            chartName = StatsPlatform.YOUTUBE.name; apiHistory = true; youtubeDialog = false
        })
    if (clearYouTube && brand != null) AlertDialog(onDismissRequest = { if (!busy) clearYouTube = false }, title = { Text("Apagar histórico oficial?") },
        text = { Text("Remove as coletas da API deste canal. Preserva registros manuais e o vínculo do perfil.") },
        confirmButton = { TextButton(onClick = {
            busy = true
            scope.launch {
                try { withContext(Dispatchers.IO) { youtubeStore.clear(brand.id) }; youtubeRows = emptyList(); clearYouTube = false }
                catch (e: kotlinx.coroutines.CancellationException) { throw e }
                catch (_: Exception) { youtubeError = "Não foi possível apagar o histórico."; clearYouTube = false }
                finally { busy = false }
            }
        }, enabled = !busy) { Text("Apagar") } }, dismissButton = { TextButton(onClick = { clearYouTube = false }, enabled = !busy) { Text("Cancelar") } })
    if (search && brand != null && brand.profiles.isNotEmpty()) StatsSearchDialog(brand.profiles.values.toList(),
        onDismiss = { search = false }, onManual = { platform -> search = false; error = null; selectedName = platform.name })
    if (apiSettings) StatisticsApiSettings(brand?.profiles?.get(StatsPlatform.YOUTUBE), onDismiss = { apiSettings = false }, openGemini = { apiSettings = false; openGemini() }, openGuide = { apiSettings = false; tutorial = true }, openFacebook = { apiSettings = false; if (facebookProfile == null) { dialogError = null; profileDialog = StatsPlatform.FACEBOOK.name } else facebookDialog = true })
    if (tutorial) StatisticsApiGuide(onDismiss = { tutorial = false }, openGemini = { tutorial = false; openGemini() })
    if (ready && brand != null) selectedName?.let { name ->
        val platform = StatsPlatform.valueOf(name)
        StatsEntryDialog(platform, latest[platform], brand.profiles[platform], ready && !busy, busy, error,
            onProfile = { selectedName = null; dialogError = null; profileDialog = platform.name },
            onDismiss = { if (!busy) selectedName = null }, onSave = { audience, count ->
                if (ready && !busy) {
                    busy = true
                    scope.launch {
                        try {
                            rows = withContext(Dispatchers.IO) { store.append(StatsSnapshot(platform, System.currentTimeMillis(), audience, count, brandId)) }
                            chartName = platform.name; if (platform == StatsPlatform.YOUTUBE) apiHistory = false; selectedName = null; error = null
                        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                        catch (_: Exception) { error = "Não foi possível salvar o registro. Tente novamente." }
                        finally { busy = false }
                    }
                }
            })
    }
    if (ready && brand != null && brandDialog != null) {
        val editing = if (brandDialog == "rename") brand else null
        StatsBrandDialog(editing, busy, dialogError, onDismiss = { if (!busy) brandDialog = null }, onSave = { name ->
            if (!busy) {
                busy = true; dialogError = null
                scope.launch {
                    try {
                        val updated = withContext(Dispatchers.IO) { store.saveBrand(editing?.id, name) }
                        if (editing == null) brandId = updated.last().id
                        brands = updated; brandDialog = null
                    } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                    catch (e: IllegalArgumentException) { dialogError = e.message ?: "Nome inválido." }
                    catch (_: Exception) { dialogError = "Não foi possível salvar a marca." }
                    finally { busy = false }
                }
            }
        })
    }
    if (ready && brand != null) profileDialog?.let { name ->
        val platform = StatsPlatform.valueOf(name)
        StatsProfileDialog(brand, platform, brandRows.any { it.platform == platform }, busy, dialogError,
            onDismiss = { if (!busy) profileDialog = null }, onSave = { profile ->
                if (!busy) {
                    busy = true; dialogError = null
                    scope.launch {
                        try {
                            brands = withContext(Dispatchers.IO) { store.saveProfile(brand.id, profile) }
                            profileDialog = null; selectedName = platform.name
                        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                        catch (e: IllegalArgumentException) { dialogError = e.message ?: "Perfil inválido." }
                        catch (_: Exception) { dialogError = "Não foi possível salvar o perfil." }
                        finally { busy = false }
                    }
                }
            })
    }
}

@Composable private fun StatsMetricCard(label: String, value: String, coverage: String, modifier: Modifier) {
    OutlinedCard(modifier) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(coverage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable private fun StatsLineChart(points: List<StatsSnapshot>) {
    val min = points.minOf { it.views!! }; val max = points.maxOf { it.views!! }
    val start = points.first().recordedAt; val end = points.last().recordedAt
    val grid = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(115.dp).padding(8.dp)) {
        repeat(4) { i -> val y = size.height * i / 3f; drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx()) }
        val positions = points.mapIndexed { index, p ->
            val x = if (end == start) index.toFloat() / (points.size - 1) else ((p.recordedAt - start).toDouble() / (end - start)).toFloat()
            val y = if (max == min) .5f else 1f - ((p.views!! - min).toDouble() / (max - min)).toFloat()
            Offset(x * size.width, y * size.height)
        }
        positions.zipWithNext().forEach { (a, b) -> drawLine(Blue, a, b, strokeWidth = 3.dp.toPx()) }
        positions.forEach { drawCircle(Blue, 3.dp.toPx(), it) }
    }
    Text("Mín.: ${statsNumber(min)} • Máx.: ${statsNumber(max)}", style = MaterialTheme.typography.labelSmall)
}

@Composable private fun StatsEntryDialog(platform: StatsPlatform, last: StatsSnapshot?, profile: StatsProfile?, enabled: Boolean, busy: Boolean,
    error: String?, onProfile: () -> Unit, onDismiss: () -> Unit, onSave: (Long?, Long?) -> Unit) {
    var audience by rememberSaveable(platform.name) { mutableStateOf("") }
    var views by rememberSaveable(platform.name) { mutableStateOf("") }
    val a = audience.toLongOrNull(); val v = views.toLongOrNull()
    val valid = (audience.isEmpty() || a != null) && (views.isEmpty() || v != null) && (a != null || v != null)
    AlertDialog(onDismissRequest = onDismiss, title = { Text(platform.label) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(profile?.name ?: "Perfil ainda não cadastrado", fontWeight = FontWeight.SemiBold)
            profile?.let { Text(it.url, style = MaterialTheme.typography.bodySmall) }
            OutlinedButton(onClick = onProfile, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(if (profile == null) "Cadastrar perfil" else "Editar perfil") }
            last?.let { Text("Último registro manual: ${statsDate(it.recordedAt)}\n${statsNumber(it.audience)} ${platform.audienceLabel} • ${statsNumber(it.views)} views") }
            Text("Informe apenas totais cumulativos do canal, sem abreviações nem períodos de 7/28 dias. Deixe vazio quando não souber. O horário salvo será o do registro.")
            OutlinedTextField(audience, { if (it.length <= 19 && it.all { c -> c in '0'..'9' }) audience = it }, label = { Text(if (platform == StatsPlatform.YOUTUBE) "Inscritos" else "Seguidores") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !busy)
            OutlinedTextField(views, { if (it.length <= 19 && it.all { c -> c in '0'..'9' }) views = it }, label = { Text("Visualizações totais") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !busy)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(onClick = { onSave(a, v) }, enabled = enabled && valid) { Text(if (busy) "Salvando…" else "Salvar registro") } }, dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } })
}
