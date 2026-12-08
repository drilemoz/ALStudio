package alsistemas.alstudio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.text.style.TextOverflow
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
    var tikTokDialog by remember { mutableStateOf(false) }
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
    var youtubeSettings by remember { mutableStateOf(false) }
    var platformDetails by rememberSaveable { mutableStateOf<String?>(null) }
    var platformSettings by rememberSaveable { mutableStateOf<String?>(null) }
    var updateChooser by remember { mutableStateOf(false) }
    var totalsInfo by remember { mutableStateOf(false) }
    var tutorial by rememberSaveable { mutableStateOf(false) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    var chartName by rememberSaveable { mutableStateOf(StatsPlatform.YOUTUBE.name) }
    var busy by remember { mutableStateOf(false) }
    var channelsSettings by rememberSaveable { mutableStateOf(false) }
    var channelTab by rememberSaveable { mutableStateOf("Visão geral") }
    var platformMenu by remember { mutableStateOf(false) }
    var showIdentity by remember { mutableStateOf(false) }
    var videoRevision by remember { mutableIntStateOf(0) }
    BackHandler(channelsSettings) { if (!busy) channelsSettings = false }
    var search by remember { mutableStateOf(false) }
    var captureName by remember { mutableStateOf<String?>(null) }
    var captureChooser by remember { mutableStateOf(false) }
    var historyName by remember { mutableStateOf<String?>(null) }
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
    val tikTokProfile = brand?.profiles?.get(StatsPlatform.TIKTOK)
    val facebookProfile = brand?.profiles?.get(StatsPlatform.FACEBOOK)
    LaunchedEffect(brandId, youtubeProfile?.youtubeChannelId) {
        youtubeRows = emptyList(); youtubeError = null
        try { youtubeRows = withContext(Dispatchers.IO) { youtubeStore.load(brandId, youtubeProfile?.youtubeChannelId) } }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { youtubeError = "Não foi possível ler o histórico oficial do YouTube." }
    }
    val latestYouTube = youtubeRows.lastOrNull()?.takeIf { it.channelId == youtubeProfile?.youtubeChannelId }
    val videosStore = remember(context) { YouTubeVideosStore(context) }
    var cachedVideos by remember(brandId, youtubeProfile?.youtubeChannelId) { mutableStateOf<YouTubeVideoRound?>(null) }
    var videoCacheError by remember(brandId, youtubeProfile?.youtubeChannelId) { mutableStateOf(false) }
    LaunchedEffect(brandId, youtubeProfile?.youtubeChannelId, videoRevision) {
        val id = youtubeProfile?.youtubeChannelId ?: return@LaunchedEffect
        try {
            cachedVideos = withContext(Dispatchers.IO) { videosStore.load(brandId, id).lastOrNull() }
            videoCacheError = false
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { cachedVideos = null; videoCacheError = true }
    }
    val brandRows = rows.filter { it.brandId == brandId }
    val latest = brandRows.groupBy { it.platform }.mapValues { (_, list) -> list.maxByOrNull { it.recordedAt }!! }
    val audiences = latest.values.mapNotNull { it.audience }
    val views = latest.values.mapNotNull { it.views }
    // Soma apenas números informados, com cobertura explícita. Não equivale a público único.
    fun total(values: List<Long>): String = if (values.isEmpty()) "—" else
        NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(values.fold(java.math.BigInteger.ZERO) { acc, n -> acc + java.math.BigInteger.valueOf(n) })
    val chartPlatform = StatsPlatform.valueOf(chartName)
    val officialChart = chartPlatform == StatsPlatform.YOUTUBE && apiHistory
    val points = if (officialChart) youtubeRows.filter { it.channelId == youtubeProfile?.youtubeChannelId && it.views != null }.takeLast(14).map {
        StatsSnapshot(StatsPlatform.YOUTUBE, it.recordedAt, it.subscribers, it.views, brandId)
    } else brandRows.filter { it.platform == chartPlatform && it.views != null }.sortedBy { it.recordedAt }.takeLast(14)
    val activeProfile = brand?.profiles?.get(chartPlatform)
    val activeManual = latest[chartPlatform]
    val activeOfficial = latestYouTube.takeIf { chartPlatform == StatsPlatform.YOUTUBE }
    val canManage = ready && !busy && brand != null
    val activeTitle = activeOfficial?.title ?: activeProfile?.name ?: "Perfil não cadastrado"
    val syncTime = activeOfficial?.recordedAt
    fun selectBrand(id: String) {
        if (brandId != id) { youtubeRows = emptyList(); brandId = id }
        brandMenu = false; selectedName = null; profileDialog = null; dialogError = null
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        if (channelsSettings) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { channelsSettings = false }, enabled = !busy) { Icon(Icons.Default.ArrowBack, "Voltar aos canais") }
                Text("Configurações de canais", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Marcas e contas", fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        TextButton(onClick = { brandMenu = true }, enabled = canManage) { Text(brand?.name ?: "Meus canais"); Icon(Icons.Default.ExpandMore, "Selecionar marca") }
                        DropdownMenu(expanded = brandMenu, onDismissRequest = { brandMenu = false }) {
                            brands.forEach { b -> DropdownMenuItem(text = { Text(b.name) }, onClick = { selectBrand(b.id) }) }
                        }
                    }
                    IconButton(onClick = { dialogError = null; brandDialog = "rename" }, enabled = canManage) { Icon(Icons.Default.Edit, "Renomear marca") }
                    IconButton(onClick = { dialogError = null; brandDialog = "new" }, enabled = canManage) { Icon(Icons.Default.Add, "Adicionar marca") }
                }
                StatsPlatform.entries.forEach { platform ->
                    StatsActionRow(platform.label, brand?.profiles?.get(platform)?.name ?: "Perfil não cadastrado", enabled = canManage) { platformSettings = platform.name }
                }
                HorizontalDivider()
                Text("Conexões e sincronização", fontWeight = FontWeight.Bold)
                StatsActionRow("Conexões de APIs", "Configurar, testar ou remover credenciais", enabled = canManage) { apiSettings = true }
                StatsActionRow("Sincronização", "Somente manual nesta versão", enabled = canManage) { updateChooser = true }
                StatsActionRow("Notificações", "Disponíveis em etapa futura", enabled = false) {}
                HorizontalDivider()
                Text("Histórico e armazenamento", fontWeight = FontWeight.Bold)
                StatsActionRow("Histórico de estatísticas", "Filtrar marca, plataforma e origem", enabled = canManage) { historyName = chartPlatform.name }
                StatsActionRow("Apagar histórico oficial do YouTube", "Somente métricas do canal selecionado", enabled = canManage && latestYouTube != null) { clearYouTube = true }
                StatsActionRow("Histórico de vídeos do YouTube", "Consultar ou remover coletas de vídeos", enabled = canManage && youtubeProfile?.youtubeChannelId != null) { videosDialog = true }
                StatsActionRow("Registrar dados manuais", chartPlatform.label, enabled = canManage) { error = null; selectedName = chartPlatform.name }
                StatsActionRow("Importar captura", "Gemini • revisão obrigatória", enabled = canManage && brand?.profiles?.isNotEmpty() == true) { captureChooser = true }
                Text("Registros manuais (separados da API)", fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatsMetricCard("Seguidores e inscritos", total(audiences), "${audiences.size}/5 plataformas", Modifier.weight(1f))
                    StatsMetricCard("Visualizações", total(views), "${views.size}/5 plataformas", Modifier.weight(1f))
                }
                TextButton(onClick = { totalsInfo = true }) { Text("Sobre os totais da marca") }
                HorizontalDivider()
                Text("Gemini", fontWeight = FontWeight.Bold)
                StatsActionRow("Configurar Gemini", "Chaves e modelos", onClick = openGemini)
                StatsActionRow("Pesquisar canais", "Coleta pública complementar", enabled = canManage && brand?.profiles?.isNotEmpty() == true) { search = true }
                StatsActionRow("Análise inteligente", "Em desenvolvimento", enabled = false) {}
                HorizontalDivider()
                StatsActionRow("Identificação do aplicativo", "Pacote, SHA-1 e SHA-256") { showIdentity = true }
                StatsHelpFooter("Tutorial e ajuda") { tutorial = true }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        } else {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Canais", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = {}, enabled = false) { Icon(Icons.Default.Notifications, "Notificações ainda indisponíveis") }
                IconButton(onClick = { channelsSettings = true }) { Icon(Icons.Default.Settings, "Configurações de canais") }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(42.dp).background(Color(chartPlatform.color), ALStudioShapes.card), contentAlignment = Alignment.Center) {
                    Text(chartPlatform.symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                }
                Column(Modifier.weight(1f)) {
                    Text(activeTitle, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                    Text("${chartPlatform.label} • ${brand?.name ?: "Meus canais"}", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                }
                Box {
                    IconButton(onClick = { platformMenu = true }, enabled = canManage) { Icon(Icons.Default.ExpandMore, "Selecionar canal") }
                    DropdownMenu(expanded = platformMenu, onDismissRequest = { platformMenu = false }) {
                        brands.forEach { b ->
                            StatsPlatform.entries.filter { it in b.profiles || b.id == brandId }.forEach { platform ->
                                DropdownMenuItem(text = { Text("${b.name} · ${platform.label}") }, onClick = {
                                    selectBrand(b.id); chartName = platform.name; apiHistory = true; platformMenu = false
                                })
                            }
                        }
                    }
                }
                IconButton(onClick = {}, enabled = false) { Icon(Icons.Default.FileUpload, "Enviar vídeo — ainda indisponível") }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(syncTime?.let { "Última coleta oficial: ${statsDate(it)}" } ?: activeManual?.let { "Último registro local: ${statsDate(it.recordedAt)}" } ?: "Nenhuma coleta registrada", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                IconButton(onClick = {
                    when (chartPlatform) {
                        StatsPlatform.YOUTUBE -> if (youtubeProfile == null) channelsSettings = true else youtubeDialog = true
                        StatsPlatform.FACEBOOK -> if (facebookProfile == null) channelsSettings = true else facebookDialog = true
                        StatsPlatform.TIKTOK -> if (tikTokProfile == null) channelsSettings = true else tikTokDialog = true
                        else -> channelsSettings = true
                    }
                }, enabled = canManage) { Icon(Icons.Default.Refresh, "Atualizar canal selecionado") }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Visão geral", "Vídeos", "Comentários", "Analytics").forEach { tab ->
                    FilterChip(selected = channelTab == tab, onClick = { channelTab = tab }, label = { Text(tab) })
                }
            }
            HorizontalDivider()
            key(brandId, chartPlatform, channelTab) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!ready && error == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (chartPlatform == StatsPlatform.YOUTUBE) youtubeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    when (channelTab) {
                        "Visão geral" -> {
                            if (activeProfile == null) StatsActionRow("Cadastrar perfil", "Configure a conta para consultar dados", enabled = canManage) { channelsSettings = true }
                            if (activeOfficial != null) {
                                Text("API oficial • totais públicos", fontWeight = FontWeight.SemiBold)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatsMetricCard("Inscritos", statsNumber(activeOfficial.subscribers), "Arredondados", Modifier.weight(1f))
                                    StatsMetricCard("Visualizações", statsNumber(activeOfficial.views), "Total do canal", Modifier.weight(1f))
                                }
                                StatsMetricCard("Publicações", statsNumber(activeOfficial.videos), "Vídeos públicos", Modifier.fillMaxWidth())
                            }
                            if (activeManual != null || activeOfficial == null) {
                                Text("Registros locais • separados da API", fontWeight = FontWeight.SemiBold)
                                activeManual?.let { Text(statsDate(it.recordedAt), style = MaterialTheme.typography.labelSmall) }
                                val source = if (activeManual?.source == "capture") "Captura revisada" else "Manual"
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatsMetricCard(chartPlatform.audienceLabel.replaceFirstChar { it.uppercase() }, statsNumber(activeManual?.audience), source, Modifier.weight(1f))
                                    StatsMetricCard("Visualizações", statsNumber(activeManual?.views), source, Modifier.weight(1f))
                                }
                            }
                            Text("Evolução das visualizações", fontWeight = FontWeight.SemiBold)
                            if (chartPlatform == StatsPlatform.YOUTUBE) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = apiHistory, onClick = { apiHistory = true }, label = { Text("API oficial") })
                                FilterChip(selected = !apiHistory, onClick = { apiHistory = false }, label = { Text("Manuais") })
                            }
                            if (points.size < 2) Text("São necessários dois registros de visualizações desta origem para exibir o gráfico.", style = MaterialTheme.typography.bodySmall)
                            else {
                                StatsLineChart(points)
                                Text("${statsDate(points.first().recordedAt)} → ${statsDate(points.last().recordedAt)} • ${points.size} registros", style = MaterialTheme.typography.bodySmall)
                            }
                            if (chartPlatform == StatsPlatform.YOUTUBE) {
                                Text("Publicações recentes", fontWeight = FontWeight.SemiBold)
                                if (videoCacheError) Text("Não foi possível ler o cache de vídeos.", color = MaterialTheme.colorScheme.error)
                                val recent = cachedVideos?.videos.orEmpty().sortedByDescending { it.publishedAt }.take(3)
                                if (recent.isEmpty()) Text("Nenhuma publicação salva. Consulte a lista de vídeos para obter dados oficiais.", style = MaterialTheme.typography.bodySmall)
                                cachedVideos?.let { Text("Coleta: ${statsDate(it.time)} • vídeos públicos", style = MaterialTheme.typography.labelSmall) }
                                recent.forEach { v ->
                                    StatsRecentVideo(v, enabled = canManage) { channelTab = "Vídeos" }
                                }
                                StatsActionRow("Ver vídeos", enabled = canManage) { channelTab = "Vídeos" }
                            }
                        }
                        "Vídeos" -> when (chartPlatform) {
                            StatsPlatform.YOUTUBE -> StatsActionRow("Vídeos do YouTube", if (youtubeProfile?.youtubeChannelId == null) "Confirme o canal pela API primeiro" else "Pesquisar, ordenar, atualizar e consultar detalhes", enabled = canManage && youtubeProfile?.youtubeChannelId != null) { videosDialog = true }
                            StatsPlatform.TIKTOK -> StatsActionRow("TikTok Display API", "Consultar vídeos públicos", enabled = canManage && activeProfile != null) { tikTokDialog = true }
                            else -> Text("Lista de publicações ainda não integrada nesta plataforma.")
                        }
                        "Comentários" -> Text("A listagem e as respostas serão integradas em etapas futuras. Nenhum comentário será enviado automaticamente.")
                        "Analytics" -> when (chartPlatform) {
                            StatsPlatform.YOUTUBE -> StatsActionRow("YouTube Analytics", if (youtubeProfile?.youtubeChannelId == null) "Confirme o canal pela API primeiro" else "Relatórios privados por período • requer OAuth", enabled = canManage && youtubeProfile?.youtubeChannelId != null) { analyticsDialog = true }
                            StatsPlatform.FACEBOOK -> StatsActionRow("Facebook Insights", "Relatórios oficiais por período", enabled = canManage && activeProfile != null) { facebookDialog = true }
                            else -> Text("Relatórios por período ainda não integrados nesta plataforma.")
                        }
                    }
                }
            }
        }
        if (!channelsSettings) MainNav("statistics", onTab)
    }
    if (showIdentity) AppIdentityDialog { showIdentity = false }
    if (brand != null) historyName?.let { name ->
        StatisticsHistoryDialog(brand, brandRows, youtubeRows, StatsPlatform.valueOf(name), onDismiss = { historyName = null })
    }
    if (tikTokDialog && tikTokProfile != null) TikTokStatisticsDialog(tikTokProfile, onDismiss = { tikTokDialog = false }, onProfile = { tikTokDialog = false; dialogError = null; profileDialog = StatsPlatform.TIKTOK.name })
    if (facebookDialog && brand != null && facebookProfile != null) FacebookStatisticsDialog(brand.id, facebookProfile, onDismiss = { facebookDialog = false })
    if (analyticsDialog && youtubeProfile?.youtubeChannelId != null) {
        YouTubeAnalyticsDialog(youtubeProfile.youtubeChannelId, onDismiss = { analyticsDialog = false })
    }
    if (videosDialog && brand != null && youtubeProfile?.youtubeChannelId != null) {
        YouTubeVideosDialog(brand.id, youtubeProfile.youtubeChannelId, onDismiss = { videosDialog = false; videoRevision++ })
    }
    if (youtubeDialog && brand != null && youtubeProfile != null) YouTubeMetricsDialog(youtubeProfile,
        onDismiss = { youtubeDialog = false }, onSettings = { youtubeDialog = false; youtubeSettings = true }, onSave = { metric ->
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
    if (captureChooser && brand != null) StatsCompactDialog("Importar captura", { captureChooser = false }) {
        brand.profiles.values.forEach { p -> StatsActionRow(p.platform.label, p.name) { captureChooser = false; captureName = p.platform.name } }
    }
    val captureProfile = captureName?.let { brand?.profiles?.get(StatsPlatform.valueOf(it)) }
    if (captureProfile != null && brand != null) StatisticsCaptureDialog(brand, captureProfile, onDismiss = { captureName = null }, onSave = { snapshot ->
        rows = withContext(Dispatchers.IO) {
            require(store.loadBrands().firstOrNull { it.id == brand.id }?.profiles?.get(captureProfile.platform) == captureProfile)
            store.append(snapshot)
        }
        chartName = captureProfile.platform.name; if (captureProfile.platform == StatsPlatform.YOUTUBE) apiHistory = false
        captureName = null
    })
    fun openPlatformProfile(platform: StatsPlatform) { dialogError = null; profileDialog = platform.name }
    fun openFacebookApi() { if (facebookProfile == null) openPlatformProfile(StatsPlatform.FACEBOOK) else facebookDialog = true }
    fun openTikTokApi() { if (tikTokProfile == null) openPlatformProfile(StatsPlatform.TIKTOK) else tikTokDialog = true }
    if (apiSettings) StatisticsConnectionsDialog(onDismiss = { apiSettings = false },
        openYouTube = { apiSettings = false; youtubeSettings = true },
        openAnalytics = { apiSettings = false; analyticsDialog = true },
        openFacebook = { apiSettings = false; openFacebookApi() },
        openTikTok = { apiSettings = false; openTikTokApi() },
        openGemini = { apiSettings = false; openGemini() },
        openGuide = { apiSettings = false; tutorial = true }, youtubeBound = youtubeProfile?.youtubeChannelId != null)
    if (youtubeSettings) StatisticsApiSettings(youtubeProfile, onDismiss = { youtubeSettings = false },
        openGuide = { youtubeSettings = false; tutorial = true }, openProfile = { youtubeSettings = false; openPlatformProfile(StatsPlatform.YOUTUBE) }, onBind = { connection, url ->
            val selectedBrand = brand ?: error("Selecione uma marca.")
            brands = withContext(Dispatchers.IO) { store.registerVerifiedYouTube(selectedBrand.id, youtubeProfile, connection, url) }
            youtubeSettings = false; chartName = StatsPlatform.YOUTUBE.name; apiHistory = true
        })
    if (updateChooser) StatsCompactDialog("Atualizar estatísticas", { updateChooser = false }) {
        StatsActionRow("YouTube", if (youtubeProfile == null) "Cadastrar canal" else "Consultar API oficial") {
            updateChooser = false; if (youtubeProfile == null) openPlatformProfile(StatsPlatform.YOUTUBE) else youtubeDialog = true
        }
        StatsActionRow("Facebook", if (facebookProfile == null) "Cadastrar página" else "Consultar API oficial") { updateChooser = false; openFacebookApi() }
        StatsActionRow("TikTok", if (tikTokProfile == null) "Cadastrar perfil" else "Consultar Display API") { updateChooser = false; openTikTokApi() }
        StatsActionRow("Pesquisa Gemini", "Consulta complementar por perfil", enabled = brand?.profiles?.isNotEmpty() == true) { updateChooser = false; search = true }
        StatsActionRow("Importar captura", "Reconhecer números do print", enabled = brand?.profiles?.isNotEmpty() == true) { updateChooser = false; captureChooser = true }
        Text("Escolha uma plataforma. Nenhuma consulta automática em lote nesta versão.", style = MaterialTheme.typography.bodySmall)
    }
    if (totalsInfo) StatsCompactDialog("Sobre os totais", { totalsInfo = false }) {
        Text("Somas dos últimos registros cumulativos manuais ou de capturas revisadas disponíveis; datas podem diferir e públicos podem se sobrepor. Não representam pessoas únicas. As métricas oficiais do YouTube e os relatórios do Facebook e TikTok permanecem separados.")
    }
    platformSettings?.let { name ->
        val platform = StatsPlatform.valueOf(name)
        StatsCompactDialog("Configurar ${platform.label}", { platformSettings = null }) {
            StatsActionRow(if (brand?.profiles?.get(platform) == null) "Cadastrar perfil" else "Editar perfil") { platformSettings = null; openPlatformProfile(platform) }
            when (platform) {
                StatsPlatform.YOUTUBE -> StatsActionRow("YouTube Data API", "Chave e teste de conexão") { platformSettings = null; youtubeSettings = true }
                StatsPlatform.FACEBOOK -> StatsActionRow("Meta Graph API", "Token e ID da página") { platformSettings = null; openFacebookApi() }
                StatsPlatform.TIKTOK -> StatsActionRow("TikTok Display API", "Token OAuth de usuário") { platformSettings = null; openTikTokApi() }
                else -> StatsActionRow("Gemini", "Coleta complementar") { platformSettings = null; openGemini() }
            }
            StatsActionRow("Detalhes e registros", "Coletas e histórico desta plataforma") { platformSettings = null; platformDetails = platform.name }
            StatsHelpFooter("Como conseguir as APIs?") { platformSettings = null; tutorial = true }
        }
    }
    platformDetails?.let { name ->
        val platform = StatsPlatform.valueOf(name)
        val profile = brand?.profiles?.get(platform)
        val manual = latest[platform]
        StatsCompactDialog(platform.label, { platformDetails = null }, help = {
            Text("Dados manuais, públicos e privados são separados. Registre somente totais cumulativos no histórico manual. As consultas oficiais precisam de credenciais e podem consumir cota.")
        }) {
            Text(profile?.name ?: "Perfil não cadastrado", fontWeight = FontWeight.SemiBold)
            if (platform == StatsPlatform.YOUTUBE) {
                latestYouTube?.let { m ->
                    Text("API oficial • ${statsDate(m.recordedAt)}", style = MaterialTheme.typography.labelSmall)
                    Text("${statsNumber(m.subscribers)} inscritos • ${statsNumber(m.views)} visualizações • ${statsNumber(m.videos)} vídeos")
                }
                StatsActionRow(if (profile == null) "Cadastrar canal" else "Atualizar números públicos", if (profile == null) "Configurar a conta" else "Inscritos, visualizações e vídeos") { platformDetails = null; if (profile == null) openPlatformProfile(platform) else youtubeDialog = true }
                StatsActionRow("Vídeos do YouTube", "Lista e métricas por publicação", enabled = youtubeProfile?.youtubeChannelId != null) { platformDetails = null; videosDialog = true }
                StatsActionRow("YouTube Analytics", if (youtubeProfile?.youtubeChannelId == null) "Confirme o canal pela API primeiro" else "Tempo assistido, retenção e inscritos por dia", enabled = youtubeProfile?.youtubeChannelId != null) { platformDetails = null; analyticsDialog = true }
                if (latestYouTube != null) StatsActionRow("Apagar histórico oficial") { platformDetails = null; clearYouTube = true }
            } else if (platform == StatsPlatform.FACEBOOK) StatsActionRow("Facebook Insights", "Meta Graph API") { platformDetails = null; openFacebookApi() }
            if (platform == StatsPlatform.TIKTOK) StatsActionRow("TikTok Display API", "Perfil e vídeos públicos") { platformDetails = null; openTikTokApi() }
            HorizontalDivider()
            Text("Registro manual", fontWeight = FontWeight.SemiBold)
            Text(if (manual == null) "Sem registros" else "${statsNumber(manual.audience)} ${platform.audienceLabel} • ${statsNumber(manual.views)} views • ${statsDate(manual.recordedAt)} • ${if (manual.source == "capture") "Captura revisada" else "Manual"}", style = MaterialTheme.typography.bodySmall)
            StatsActionRow("Importar captura", "Gemini • revisão obrigatória", enabled = profile != null) { platformDetails = null; captureName = platform.name }
            StatsActionRow("Registrar dados manuais") { platformDetails = null; error = null; selectedName = platform.name }
            StatsActionRow("Histórico de estatísticas") { platformDetails = null; historyName = platform.name }
            StatsActionRow("Ver gráfico", "Selecionar no painel") { platformDetails = null; chartName = platform.name }
            StatsActionRow("Configurar ${platform.label}", "Credenciais e perfil") { platformDetails = null; platformSettings = platform.name }
        }
    }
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
                        if (editing == null) { youtubeRows = emptyList(); brandId = updated.last().id }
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
                            profileDialog = null; if (platform == StatsPlatform.FACEBOOK) facebookDialog = true else { chartName = platform.name; platformDetails = null }
                        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                        catch (e: IllegalArgumentException) { dialogError = e.message ?: "Perfil inválido." }
                        catch (_: Exception) { dialogError = "Não foi possível salvar o perfil." }
                        finally { busy = false }
                    }
                }
            })
    }
}

/** Thumbnails remain opt-in, using the existing bounded HTTPS loader. */
@Composable private fun StatsRecentVideo(video: YouTubeVideo, enabled: Boolean, onVideos: () -> Unit) {
    var requested by remember(video.id, video.thumbnail) { mutableStateOf(false) }
    var finished by remember(video.id, video.thumbnail) { mutableStateOf(false) }
    var bitmap by remember(video.id, video.thumbnail) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(video.id, video.thumbnail, requested) {
        if (requested) {
            bitmap = withContext(Dispatchers.IO) { loadYouTubeThumbnail(video.thumbnail)?.asImageBitmap() }
            finished = true
        }
    }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                bitmap?.let { Image(it, "Miniatura do vídeo", Modifier.width(96.dp).height(54.dp)) }
                Column(Modifier.weight(1f)) {
                    Text(video.title.ifBlank { video.id }, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                    Text("${video.publishedAt.take(10)} • ${statsNumber(video.views)} views", style = MaterialTheme.typography.labelSmall)
                    Text("${statsNumber(video.likes)} curtidas • ${statsNumber(video.comments)} comentários", style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (video.thumbnail != null && !requested) TextButton(onClick = { requested = true }, enabled = enabled) { Text("Miniatura") }
                else if (requested && bitmap == null) Text(if (finished) "Indisponível" else "Carregando…", style = MaterialTheme.typography.labelSmall)
                TextButton(onClick = onVideos, enabled = enabled) { Text("Ver vídeos") }
            }
        }
    }
}

@Composable private fun StatsMetricCard(label: String, value: String, coverage: String, modifier: Modifier) {
    OutlinedCard(modifier) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
    StatsCompactDialog("Registro manual • ${platform.label}", onDismiss, busy, help = {
        Text("Informe apenas totais cumulativos do canal, sem abreviações nem períodos de 7/28 dias. Deixe vazio quando não souber. O horário salvo será o do registro.")
    }, footer = {
        TextButton(onClick = onDismiss, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Cancelar") }
        Button(onClick = { onSave(a, v) }, enabled = enabled && valid, modifier = Modifier.weight(1f)) { Text(if (busy) "Salvando…" else "Salvar registro") }
    }) {
        Text(profile?.name ?: "Perfil ainda não cadastrado", fontWeight = FontWeight.SemiBold)
        StatsActionRow(if (profile == null) "Cadastrar perfil" else "Editar perfil", enabled = enabled, onClick = onProfile)
        last?.let { Text("Último registro ${if (it.source == "capture") "por captura" else "manual"}: ${statsDate(it.recordedAt)}\n${statsNumber(it.audience)} ${platform.audienceLabel} • ${statsNumber(it.views)} views", style = MaterialTheme.typography.bodySmall) }
        OutlinedTextField(audience, { if (it.length <= 19 && it.all { c -> c in '0'..'9' }) audience = it }, label = { Text(if (platform == StatsPlatform.YOUTUBE) "Inscritos" else "Seguidores") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !busy, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(views, { if (it.length <= 19 && it.all { c -> c in '0'..'9' }) views = it }, label = { Text("Visualizações totais") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !busy, modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
