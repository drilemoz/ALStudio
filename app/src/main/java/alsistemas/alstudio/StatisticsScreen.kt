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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    val syncStore = remember(context) { ChannelSyncStore(context) }
    val syncCoordinator = remember(context) { ChannelSyncCoordinator(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var syncSettingsOpen by remember { mutableStateOf(false) }
    var syncRevision by remember { mutableIntStateOf(0) }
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
    var addAccountChooser by remember { mutableStateOf(false) }
    var addingAccount by rememberSaveable { mutableStateOf(false) }
    var addingVerifiedYouTube by remember { mutableStateOf(false) }
    var identityRevision by remember { mutableIntStateOf(0) }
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
            brands.firstOrNull { it.id == brandId }?.let { b ->
                if (StatsPlatform.valueOf(chartName) !in b.platforms) chartName = b.platforms.first().name
            }
            ready = true
        }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível ler os registros. Nenhum dado será sobrescrito." }
    }
    val brand = brands.firstOrNull { it.id == brandId }
    val rootBrand = brands.firstOrNull { it.id == brand?.rootId }
    val youtubeProfile = brand?.profiles?.get(StatsPlatform.YOUTUBE)
    val tikTokProfile = brand?.profiles?.get(StatsPlatform.TIKTOK)
    val facebookProfile = brand?.profiles?.get(StatsPlatform.FACEBOOK)
    LaunchedEffect(brandId, youtubeProfile?.youtubeChannelId) {
        youtubeRows = emptyList(); youtubeError = null
        try { youtubeRows = withContext(Dispatchers.IO) { youtubeStore.load(brandId, youtubeProfile?.youtubeChannelId) } }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { youtubeError = "Não foi possível ler o histórico oficial do YouTube." }
    }
    var officialIdentity by remember(brandId, youtubeProfile?.youtubeChannelId) { mutableStateOf<YouTubeConnection?>(null) }
    LaunchedEffect(brandId, youtubeProfile?.youtubeChannelId, identityRevision) {
        val id = youtubeProfile?.youtubeChannelId ?: return@LaunchedEffect
        try { officialIdentity = withContext(Dispatchers.IO) { youtubeStore.identity(brandId, id) } }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { officialIdentity = null }
    }
    val latestYouTube = youtubeRows.lastOrNull()?.takeIf { it.channelId == youtubeProfile?.youtubeChannelId }
    val videosStore = remember(context) { YouTubeVideosStore(context) }
    var cachedVideos by remember(brandId, youtubeProfile?.youtubeChannelId) { mutableStateOf<YouTubeVideoRound?>(null) }
    var recentVideoId by remember(brandId, youtubeProfile?.youtubeChannelId) { mutableStateOf<String?>(null) }
    var videoCacheError by remember(brandId, youtubeProfile?.youtubeChannelId) { mutableStateOf(false) }
    var videoCacheReady by remember(brandId, youtubeProfile?.youtubeChannelId) { mutableStateOf(false) }
    LaunchedEffect(brandId, youtubeProfile?.youtubeChannelId, videoRevision) {
        val id = youtubeProfile?.youtubeChannelId ?: return@LaunchedEffect
        try {
            cachedVideos = withContext(Dispatchers.IO) { videosStore.load(brandId, id).lastOrNull() }
            videoCacheError = false
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { cachedVideos = null; videoCacheError = true }
        finally { videoCacheReady = true }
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
    var reportOpen by remember(brandId, chartPlatform, activeProfile) { mutableStateOf(false) }
    val activeManual = latest[chartPlatform]
    val activeOfficial = latestYouTube.takeIf { chartPlatform == StatsPlatform.YOUTUBE }
    val canManage = ready && !busy && brand != null
    val publicationChannel = youtubeProfile?.youtubeChannelId
    val canAuthorizePublication = ChannelUploadAuthorizationRules.eligible(publicationChannel, chartPlatform == StatsPlatform.YOUTUBE, canManage)
    var publicationOpen by remember(brandId, chartPlatform, publicationChannel) { mutableStateOf(false) }
    var queueOpen by remember(brandId, chartPlatform, publicationChannel) { mutableStateOf(false) }
    val canPublishFacebook = canManage && chartPlatform == StatsPlatform.FACEBOOK && facebookProfile != null
    var facebookPublicationOpen by remember(brandId, chartPlatform, facebookProfile) { mutableStateOf(false) }
    val activeIdentity = officialIdentity?.takeIf { chartPlatform == StatsPlatform.YOUTUBE && it.id == youtubeProfile?.youtubeChannelId }
    val activeTitle = activeIdentity?.title ?: activeOfficial?.title ?: activeProfile?.name ?: "Perfil não cadastrado"
    val syncTime = activeOfficial?.recordedAt
    val syncTarget = youtubeProfile?.youtubeChannelId?.let { ChannelSyncTarget(brandId, it) }
    var alertsOpen by remember(syncTarget, chartPlatform) { mutableStateOf(false) }
    var alertsRevision by remember(syncTarget) { mutableIntStateOf(0) }
    var alertsSnapshot by remember(syncTarget, chartPlatform) { mutableStateOf<ChannelAlertSnapshot?>(null) }
    val canOpenAlerts = canAuthorizePublication && syncTarget != null
    LaunchedEffect(syncTarget, chartPlatform, lifecycle, alertsRevision, queueOpen, publicationOpen, alertsOpen) {
        val target = syncTarget ?: return@LaunchedEffect
        if (chartPlatform != StatsPlatform.YOUTUBE) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                try { alertsSnapshot = withContext(Dispatchers.IO) { ChannelAlertsStore(context).snapshot(target) } }
                catch (e: kotlinx.coroutines.CancellationException) { throw e }
                catch (_: Exception) { alertsSnapshot = null }
                delay(30_000L)
            }
        }
    }
    var syncRunning by remember(syncTarget) { mutableStateOf(false) }
    var syncNotice by remember(syncTarget) { mutableStateOf<String?>(null) }
    var manualSyncRequest by remember(syncTarget) { mutableIntStateOf(0) }
    var handledSyncRequest by remember(syncTarget) { mutableIntStateOf(0) }
    var syncSettings by remember(syncTarget, syncRevision) { mutableStateOf<ChannelSyncSettings?>(null) }
    LaunchedEffect(syncTarget, syncRevision) {
        try { syncSettings = syncTarget?.let { withContext(Dispatchers.IO) { syncStore.settings(it) } } }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { syncNotice = "Não foi possível ler as preferências de sincronização." }
    }
    val syncAllowed = ready && chartPlatform == StatsPlatform.YOUTUBE && !channelsSettings && !busy &&
        !youtubeDialog && !youtubeSettings && !clearYouTube && !apiSettings && !videosDialog && !analyticsDialog &&
        !updateChooser && platformDetails == null && platformSettings == null && profileDialog == null && !syncSettingsOpen
    LaunchedEffect(syncTarget, syncAllowed, syncRevision, lifecycle, manualSyncRequest) {
        val target = syncTarget ?: return@LaunchedEffect
        if (!syncAllowed) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                try {
                    // Read cache before any network request; a background job may have updated it.
                    val cached = withContext(Dispatchers.IO) { youtubeStore.load(target.brand, target.channel) }
                    if (cached != youtubeRows) { youtubeRows = cached; identityRevision++; if (cached.isNotEmpty()) syncNotice = null }
                    val settings = withContext(Dispatchers.IO) { syncStore.settings(target) }
                    val manual = manualSyncRequest != handledSyncRequest
                    handledSyncRequest = manualSyncRequest
                    val hasKey = withContext(Dispatchers.IO) { YouTubeCredentialStore(context).hasKey() }
                    val due = withContext(Dispatchers.IO) {
                        val now = System.currentTimeMillis()
                        val attempted = syncStore.attempt(target)
                        if (manual) ChannelSyncRules.manualDue(now, cached.lastOrNull()?.recordedAt, attempted)
                        else ChannelSyncRules.due(settings.minutes, now, cached.lastOrNull()?.recordedAt, attempted)
                    }
                    if (manual && !hasKey) syncNotice = "Configure a chave YouTube na engrenagem."
                    else if (manual && !due) syncNotice = "Coleta recente. Aguarde um minuto para atualizar novamente."
                    else if (due && hasKey) {
                        if (!withContext(Dispatchers.IO) { syncStore.networkAllowed(if (manual) settings.copy(wifiOnly = false) else settings) }) {
                            syncNotice = if (settings.wifiOnly && !manual) "Aguardando Wi-Fi com internet." else "Aguardando conexão com internet."
                        } else {
                            syncRunning = true; syncNotice = null
                            try {
                                val updated = withContext(Dispatchers.IO) {
                                    val job = coroutineContext[Job]!!
                                    syncCoordinator.refresh(target, false, manual) { job.isActive }
                                }
                                if (updated) {
                                    youtubeRows = withContext(Dispatchers.IO) { youtubeStore.load(target.brand, target.channel) }
                                    identityRevision++; youtubeError = null; alertsRevision++
                                } else if (manual) syncNotice = "Coleta recente, em andamento ou indisponível. Tente depois."
                            } finally { syncRunning = false }
                        }
                    } else if (syncNotice?.startsWith("Aguardando") == true) syncNotice = null
                    if (syncNotice == null && withContext(Dispatchers.IO) { syncStore.failed(target) }) {
                        syncNotice = "Última sincronização falhou. Dados salvos preservados."
                    }
                } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                catch (_: Exception) { syncNotice = "Falha na sincronização. Dados salvos preservados; próxima tentativa respeita o intervalo."; alertsRevision++ }
                delay(30_000L)
            }
        }
    }
    val videoCoordinator = remember(context) { ChannelVideoSyncCoordinator(context) }
    var videoSyncRunning by remember(syncTarget) { mutableStateOf(false) }
    var videoSyncNotice by remember(syncTarget) { mutableStateOf<String?>(null) }
    var videoRefreshRequest by remember(syncTarget) { mutableIntStateOf(0) }
    var videoRefreshHandled by remember(syncTarget) { mutableIntStateOf(0) }
    val videoSyncAllowed = syncAllowed && videoCacheReady && !videoCacheError && !publicationOpen && !queueOpen && !reportOpen && recentVideoId == null &&
        (channelTab == "Visão geral" || channelTab == "Vídeos")
    LaunchedEffect(syncTarget, videoSyncAllowed, syncRevision, lifecycle, videoRefreshRequest) {
        val target = syncTarget ?: return@LaunchedEffect
        if (!videoSyncAllowed) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                val manual = videoRefreshRequest != videoRefreshHandled
                videoRefreshHandled = videoRefreshRequest
                try {
                    val updated = withContext(Dispatchers.IO) {
                        videoCoordinator.refresh(target, manual) {
                            withContext(Dispatchers.Main) { videoSyncRunning = true; videoSyncNotice = null }
                        }
                    }
                    if (updated != null) { cachedVideos = updated; videoSyncNotice = null; alertsRevision++ }
                    else if (manual) videoSyncNotice = "Coleta recente, sem conexão ou chave indisponível. Confira a configuração e tente novamente."
                } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                catch (_: Exception) { videoSyncNotice = "Falha na coleta de vídeos. Dados salvos preservados."; alertsRevision++ }
                finally { videoSyncRunning = false }
                delay(30_000L)
            }
        }
    }
    if (syncSettingsOpen && syncTarget != null) ChannelSyncSettingsDialog(syncTarget, activeTitle,
        onDismiss = { syncSettingsOpen = false }, onSaved = { syncRevision++; syncNotice = null; syncSettingsOpen = false })
    fun selectBrand(id: String) {
        if (brandId != id) { youtubeRows = emptyList(); youtubeError = null; brandId = id }
        brands.firstOrNull { it.id == id }?.let { b -> if (StatsPlatform.valueOf(chartName) !in b.platforms) chartName = b.platforms.first().name }
        channelTab = "Visão geral"; apiHistory = true; addingAccount = false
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
                        TextButton(onClick = { brandMenu = true }, enabled = canManage) { Text(rootBrand?.name ?: "Meus canais"); Icon(Icons.Default.ExpandMore, "Selecionar marca") }
                        DropdownMenu(expanded = brandMenu, onDismissRequest = { brandMenu = false }) {
                            brands.filter { it.parentId == null }.forEach { b -> DropdownMenuItem(text = { Text(b.name) }, onClick = { selectBrand(b.id) }) }
                        }
                    }
                    IconButton(onClick = { dialogError = null; brandDialog = "rename" }, enabled = canManage) { Icon(Icons.Default.Edit, "Renomear marca") }
                    IconButton(onClick = { dialogError = null; brandDialog = "new" }, enabled = canManage) { Icon(Icons.Default.Add, "Adicionar marca") }
                }
                StatsActionRow("Adicionar conta", "Outra conta da mesma marca, com histórico independente", enabled = canManage) { addAccountChooser = true }
                brands.filter { it.rootId == rootBrand?.id }.forEach { account ->
                    account.platforms.forEach { platform ->
                        val profile = account.profiles[platform]
                        StatsActionRow("${platform.label} • ${profile?.name ?: "Não cadastrado"}", if (account.id == brandId && platform.name == chartName) "Conta selecionada" else "Selecionar e configurar", enabled = canManage) {
                            selectBrand(account.id); chartName = platform.name; platformSettings = platform.name
                        }
                    }
                }
                HorizontalDivider()
                Text("Conexões e sincronização", fontWeight = FontWeight.Bold)
                if (chartPlatform == StatsPlatform.FACEBOOK) StatsActionRow("Publicação Facebook", "Reels • integração experimental", enabled = canPublishFacebook) { facebookPublicationOpen = true }
                StatsActionRow("Fila de publicações", "Rascunhos e horários do YouTube", enabled = canAuthorizePublication) { queueOpen = true }
                StatsActionRow("Publicação YouTube", "Autorizar, revisar e enviar vídeo", enabled = canAuthorizePublication) { publicationOpen = true }
                StatsActionRow("Conexões de APIs", "Configurar, testar ou remover credenciais", enabled = canManage) { if (brand?.parentId == null) apiSettings = true else platformSettings = chartName }
                StatsActionRow("Sincronização", if (chartPlatform == StatsPlatform.YOUTUBE && syncTarget != null)
                    syncSettings?.let { ChannelSyncRules.label(it.minutes) + if (it.wifiOnly) " • somente Wi-Fi" else "" } ?: "Carregando preferências"
                    else "Somente manual • vincule um canal YouTube para automatizar", enabled = canManage) {
                    if (chartPlatform == StatsPlatform.YOUTUBE && syncTarget != null) syncSettingsOpen = true
                    else platformDetails = chartName
                }
                StatsActionRow("Notificações e alertas", "Falhas de coleta e fila de publicações", enabled = canOpenAlerts) { alertsOpen = true }
                HorizontalDivider()
                Text("Histórico e armazenamento", fontWeight = FontWeight.Bold)
                StatsActionRow("Histórico de estatísticas", "Filtrar marca, plataforma e origem", enabled = canManage) { historyName = chartPlatform.name }
                StatsActionRow("Apagar histórico oficial do YouTube", "Somente métricas do canal selecionado", enabled = canManage && latestYouTube != null) { clearYouTube = true }
                StatsActionRow("Histórico de vídeos do YouTube", "Consultar ou remover coletas de vídeos", enabled = canManage && youtubeProfile?.youtubeChannelId != null) { videosDialog = true }
                StatsActionRow("Registrar dados manuais", chartPlatform.label, enabled = canManage) { error = null; selectedName = chartPlatform.name }
                StatsActionRow("Importar captura", "Gemini • revisão obrigatória", enabled = canManage && brand?.profiles?.isNotEmpty() == true) { captureChooser = true }
                Text("Registros manuais (separados da API)", fontWeight = FontWeight.SemiBold)
                Text("Escopo selecionado; contas adicionais não entram nestes totais.", style = MaterialTheme.typography.labelSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatsMetricCard("Seguidores e inscritos", total(audiences), "${audiences.size}/${brand?.platforms?.size ?: 5} plataformas", Modifier.weight(1f))
                    StatsMetricCard("Visualizações", total(views), "${views.size}/${brand?.platforms?.size ?: 5} plataformas", Modifier.weight(1f))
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
                IconButton(onClick = { alertsOpen = true }, enabled = canOpenAlerts) {
                    BadgedBox(badge = { alertsSnapshot?.count?.takeIf { it > 0 }?.let { Badge { Text(it.toString()) } } }) {
                        Icon(Icons.Default.Notifications, "Notificações e alertas")
                    }
                }
                IconButton(onClick = { channelsSettings = true }) { Icon(Icons.Default.Settings, "Configurações de canais") }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatsChannelAvatar(chartPlatform, activeIdentity?.avatarUrl)
                Column(Modifier.weight(1f)) {
                    Text(activeTitle, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                    Text("${chartPlatform.label} • ${rootBrand?.name ?: "Meus canais"}", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                }
                IconButton(onClick = { platformMenu = true }, enabled = canManage) { Icon(Icons.Default.ExpandMore, "Trocar conta") }
                if (chartPlatform == StatsPlatform.FACEBOOK) {
                    IconButton(onClick = { facebookPublicationOpen = true }, enabled = canPublishFacebook) { Icon(Icons.Default.FileUpload, "Publicar Reel no Facebook") }
                } else IconButton(onClick = { publicationOpen = true }, enabled = canAuthorizePublication) { Icon(Icons.Default.FileUpload, "Enviar vídeo ao YouTube") }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(syncTime?.let { "Totais do canal: ${statsDate(it)}" } ?: activeManual?.let { "Último registro local: ${statsDate(it.recordedAt)}" } ?: "Nenhuma coleta registrada", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                IconButton(onClick = {
                    when (chartPlatform) {
                        StatsPlatform.YOUTUBE -> if (youtubeProfile == null) channelsSettings = true else if (syncTarget == null) youtubeDialog = true else manualSyncRequest++
                        StatsPlatform.FACEBOOK -> if (facebookProfile == null) channelsSettings = true else facebookDialog = true
                        StatsPlatform.TIKTOK -> if (tikTokProfile == null) channelsSettings = true else tikTokDialog = true
                        else -> channelsSettings = true
                    }
                    if (videoSyncAllowed && syncTarget != null) videoRefreshRequest++
                }, enabled = canManage && !syncRunning && !videoSyncRunning) { Icon(Icons.Default.Refresh, "Atualizar canal selecionado") }
            }
            if (chartPlatform == StatsPlatform.YOUTUBE) {
                if (syncRunning) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 12.dp))
                syncNotice?.let { Text(it, Modifier.padding(horizontal = 12.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Visão geral", "Vídeos", "Comentários", "Analytics").forEach { tab ->
                    FilterChip(selected = channelTab == tab, onClick = { channelTab = tab }, label = { Text(tab) })
                }
            }
            HorizontalDivider()
            key(brandId, chartPlatform, channelTab) {
                val linkedVideoChannel = youtubeProfile?.youtubeChannelId
                if (channelTab == "Vídeos" && chartPlatform == StatsPlatform.YOUTUBE && linkedVideoChannel != null) {
                    key(linkedVideoChannel) {
                        YouTubeVideosPanel(brandId, linkedVideoChannel, Modifier.weight(1f), enabled = canManage, onCacheChanged = { videoRevision++ },
                            sharedCache = true, sharedRound = cachedVideos, sharedReady = videoCacheReady && !videoCacheError,
                            sharedBusy = videoSyncRunning, sharedNotice = if (videoCacheError) "Cache indisponível. Consulte o histórico nas configurações." else videoSyncNotice,
                            onSharedRefresh = { videoRefreshRequest++ })
                    }
                } else if (channelTab == "Comentários" && chartPlatform == StatsPlatform.YOUTUBE && linkedVideoChannel != null) {
                    key(linkedVideoChannel) {
                        YouTubeCommentsPanel(linkedVideoChannel, cachedVideos?.videos.orEmpty(), Modifier.weight(1f), enabled = canManage)
                    }
                } else if (channelTab == "Analytics" && chartPlatform == StatsPlatform.YOUTUBE && linkedVideoChannel != null) {
                    key(linkedVideoChannel) {
                        YouTubeAnalyticsPanel(linkedVideoChannel, cachedVideos?.videos.orEmpty().associate { it.id to it.title }, Modifier.weight(1f), enabled = canManage)
                    }
                } else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!ready && error == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (chartPlatform == StatsPlatform.YOUTUBE) youtubeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    when (channelTab) {
                        "Visão geral" -> {
                            StatsActionRow("Relatórios inteligentes", "Análise local e estratégias Gemini opcionais", enabled = canManage) { reportOpen = true }
                            if (activeProfile == null) StatsActionRow("Cadastrar perfil", "Configure a conta para consultar dados", enabled = canManage) { channelsSettings = true }
                            if (activeOfficial != null) {
                                Text("API oficial • totais públicos", fontWeight = FontWeight.SemiBold)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatsSummaryCompactCard("Inscritos", statsNumber(activeOfficial.subscribers), "Arredondados", Modifier.weight(1f))
                                    StatsSummaryCompactCard("Visualizações", statsNumber(activeOfficial.views), "Total", Modifier.weight(1f))
                                    StatsSummaryCompactCard("Publicações", statsNumber(activeOfficial.videos), "Públicos", Modifier.weight(1f))
                                }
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
                            StatsCompactEvolution(points, officialChart, chartPlatform == StatsPlatform.YOUTUBE,
                                onSource = { apiHistory = it })
                            if (chartPlatform == StatsPlatform.YOUTUBE) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Publicações recentes", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { channelTab = "Vídeos" }, enabled = canManage) { Text("Ver todos"); Icon(Icons.Default.ChevronRight, null, Modifier.size(16.dp)) }
                                }
                                if (videoSyncRunning) LinearProgressIndicator(Modifier.fillMaxWidth())
                                videoSyncNotice?.let { Text(it, style = MaterialTheme.typography.labelSmall) }
                                if (videoCacheError) Text("Não foi possível ler o cache de vídeos.", color = MaterialTheme.colorScheme.error)
                                val recent = cachedVideos?.videos.orEmpty().sortedByDescending { it.publishedAt }.take(3)
                                if (recent.isEmpty() && !videoSyncRunning) Text("Nenhuma publicação salva. Atualize a lista de vídeos para obter dados oficiais.", style = MaterialTheme.typography.bodySmall)
                                cachedVideos?.let { Text("Vídeos: ${statsDate(it.time)} • ${it.videos.size} públicos${if (it.hasMore) " • lista parcial" else ""}", style = MaterialTheme.typography.labelSmall) }
                                recent.forEach { v ->
                                    key(v.id) { StatsRecentVideo(v, enabled = canManage) { recentVideoId = v.id } }
                                }
                            }
                        }
                        "Vídeos" -> when (chartPlatform) {
                            StatsPlatform.YOUTUBE -> StatsActionRow("Vídeos do YouTube", if (youtubeProfile?.youtubeChannelId == null) "Confirme o canal pela API primeiro" else "Pesquisar, ordenar, atualizar e consultar detalhes", enabled = canManage && youtubeProfile?.youtubeChannelId != null) { videosDialog = true }
                            StatsPlatform.TIKTOK -> StatsActionRow("TikTok Display API", "Consultar vídeos públicos", enabled = canManage && activeProfile != null) { tikTokDialog = true }
                            else -> Text("Lista de publicações ainda não integrada nesta plataforma.")
                        }
                        "Comentários" -> Text(if (chartPlatform == StatsPlatform.YOUTUBE) "Confirme o canal pela API antes de consultar comentários." else "Comentários ainda não integrados nesta plataforma.")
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
    if (platformMenu) StatsCompactDialog("Trocar conta", { platformMenu = false }) {
        brands.filter { it.parentId == null }.forEach { root ->
            Text(root.name, fontWeight = FontWeight.Bold)
            brands.filter { it.rootId == root.id }.forEach { account ->
                account.platforms.filter { it in account.profiles || (account.id == brandId && it.name == chartName) }.forEach { platform ->
                    val profile = account.profiles[platform]
                    StatsActionRow(profile?.name ?: "Perfil não cadastrado", "${platform.label}${if (account.id == brandId && platform.name == chartName) " • Selecionada" else ""}") {
                        selectBrand(account.id); chartName = platform.name; platformMenu = false
                    }
                }
            }
        }
        StatsActionRow("Gerenciar contas", "Adicionar ou configurar") { platformMenu = false; channelsSettings = true }
    }
    if (addAccountChooser) StatsCompactDialog("Adicionar conta", { addAccountChooser = false }) {
        Text("Marca: ${rootBrand?.name.orEmpty()}")
        StatsActionRow("YouTube • pela API oficial", "Recuperar nome e ID sem cadastro manual") {
            addAccountChooser = false; addingVerifiedYouTube = true; youtubeSettings = true
        }
        StatsPlatform.entries.forEach { platform -> StatsActionRow(platform.label, if (platform == StatsPlatform.YOUTUBE) "Cadastro manual" else null) {
            addAccountChooser = false; addingAccount = true; dialogError = null; profileDialog = platform.name
        } }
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
    if (chartPlatform == StatsPlatform.YOUTUBE && youtubeProfile?.youtubeChannelId != null) {
        recentVideoId?.let { id ->
            cachedVideos?.let { round ->
                YouTubeVideoDetail(brandId, youtubeProfile.youtubeChannelId, round, id, false, onDismiss = { recentVideoId = null })
            }
        }
    }
    if (videosDialog && brand != null && youtubeProfile?.youtubeChannelId != null) {
        YouTubeVideosDialog(brand.id, youtubeProfile.youtubeChannelId, onDismiss = { videosDialog = false; videoRevision++ })
    }
    if (youtubeDialog && brand != null && youtubeProfile != null) YouTubeMetricsDialog(youtubeProfile,
        onDismiss = { youtubeDialog = false }, onSettings = { youtubeDialog = false; youtubeSettings = true }, onSave = { metric ->
            val bound = withContext(Dispatchers.IO) { store.bindYouTube(brand.id, youtubeProfile, metric.channelId) }
            brands = bound
            youtubeRows = withContext(Dispatchers.IO) { youtubeStore.append(brand.id, metric.channelId, metric) }
            withContext(Dispatchers.IO) { youtubeStore.saveIdentity(brand.id, YouTubeConnection(metric.channelId, metric.title, metric.avatarUrl)) }
            identityRevision++
            chartName = StatsPlatform.YOUTUBE.name; apiHistory = true; youtubeDialog = false
        })
    if (clearYouTube && brand != null) AlertDialog(onDismissRequest = { if (!busy) clearYouTube = false }, title = { Text("Apagar histórico oficial?") },
        text = { Text("Remove as coletas da API deste canal e pausa a sincronização automática. Preserva registros manuais e o vínculo do perfil.") },
        confirmButton = { TextButton(onClick = {
            busy = true
            scope.launch {
                try { withContext(Dispatchers.IO) { if (syncTarget != null) syncStore.clearAndPause(syncTarget) else youtubeStore.clear(brand.id) }; syncRevision++; youtubeRows = emptyList(); officialIdentity = null; identityRevision++; clearYouTube = false }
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
    fun openPlatformProfile(platform: StatsPlatform) { addingAccount = false; dialogError = null; profileDialog = platform.name }
    fun openFacebookApi() { if (facebookProfile == null) openPlatformProfile(StatsPlatform.FACEBOOK) else facebookDialog = true }
    fun openTikTokApi() { if (tikTokProfile == null) openPlatformProfile(StatsPlatform.TIKTOK) else tikTokDialog = true }
    if (apiSettings) StatisticsConnectionsDialog(onDismiss = { apiSettings = false },
        openYouTube = { apiSettings = false; youtubeSettings = true },
        openAnalytics = { apiSettings = false; analyticsDialog = true },
        openFacebook = { apiSettings = false; openFacebookApi() },
        openTikTok = { apiSettings = false; openTikTokApi() },
        openGemini = { apiSettings = false; openGemini() },
        openGuide = { apiSettings = false; tutorial = true }, youtubeBound = youtubeProfile?.youtubeChannelId != null)
    if (youtubeSettings) StatisticsApiSettings(if (addingVerifiedYouTube) null else youtubeProfile, onDismiss = { youtubeSettings = false; addingVerifiedYouTube = false },
        openGuide = { youtubeSettings = false; addingVerifiedYouTube = false; tutorial = true }, openProfile = {
            youtubeSettings = false
            if (addingVerifiedYouTube) { addingVerifiedYouTube = false; addingAccount = true; dialogError = null; profileDialog = StatsPlatform.YOUTUBE.name }
            else openPlatformProfile(StatsPlatform.YOUTUBE)
        }, onBind = { connection, url ->
            val selectedBrand = brand ?: error("Selecione uma marca.")
            if (addingVerifiedYouTube) {
                val canonical = YouTubeApiRules.profileUrl(url)
                require(YouTubeApiRules.channel(canonical) != null) { "Link inválido." }
                val (updated, id) = withContext(Dispatchers.IO) {
                    store.addAccount(selectedBrand.rootId, StatsProfile(StatsPlatform.YOUTUBE, connection.title.take(100), canonical), connection)
                }
                brands = updated; selectBrand(id)
                withContext(Dispatchers.IO) { youtubeStore.saveIdentity(id, connection) }
            } else {
                brands = withContext(Dispatchers.IO) { store.registerVerifiedYouTube(selectedBrand.id, youtubeProfile, connection, url) }
                withContext(Dispatchers.IO) { youtubeStore.saveIdentity(selectedBrand.id, connection) }
            }
            addingVerifiedYouTube = false; identityRevision++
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
    if (publicationOpen && publicationChannel != null && canAuthorizePublication) key(brandId, publicationChannel) {
        YouTubeUploadAuthorizationDialog(publicationChannel, activeTitle, canAuthorizePublication, queueAccount = brandId) { publicationOpen = false }
    }
    if (alertsOpen && syncTarget != null && canOpenAlerts) key(syncTarget) {
        ChannelAlertsDialog(syncTarget, activeTitle, alertsSnapshot, onChanged = { alertsRevision++ },
            onQueue = { alertsOpen = false; queueOpen = true }, onDismiss = { alertsOpen = false })
    }
    if (queueOpen && publicationChannel != null && canAuthorizePublication) key(brandId, publicationChannel) {
        ChannelPublicationQueueDialog(brandId, publicationChannel, activeTitle) { queueOpen = false }
    }
    if (facebookPublicationOpen && canPublishFacebook && facebookProfile != null) key(brandId, facebookProfile.url) {
        FacebookReelPublicationDialog(brandId, facebookProfile, onDismiss = { facebookPublicationOpen = false })
    }
    if (reportOpen) ChannelReportDialog(brandId, chartPlatform, brandRows, onDismiss = { reportOpen = false })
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
        val editing = if (brandDialog == "rename") rootBrand else null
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
        StatsProfileDialog(if (addingAccount) rootBrand ?: brand else brand, platform, !addingAccount && brandRows.any { it.platform == platform }, busy, dialogError,
            onDismiss = { if (!busy) { profileDialog = null; addingAccount = false } }, onSave = { profile ->
                if (!busy) {
                    busy = true; dialogError = null
                    scope.launch {
                        try {
                            if (addingAccount) {
                                val (updated, id) = withContext(Dispatchers.IO) { store.addAccount(brand.rootId, profile) }
                                brands = updated; selectBrand(id); chartName = platform.name; addingAccount = false
                            } else {
                                brands = withContext(Dispatchers.IO) { store.saveProfile(brand.id, profile) }
                                if (platform == StatsPlatform.FACEBOOK) facebookDialog = true
                                chartName = platform.name
                            }
                            profileDialog = null; platformDetails = null
                        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                        catch (e: IllegalArgumentException) { dialogError = e.message ?: "Perfil inválido." }
                        catch (_: Exception) { dialogError = "Não foi possível salvar o perfil." }
                        finally { busy = false }
                    }
                }
            }, addingAccount = addingAccount)
    }
}

@Composable private fun StatsChannelAvatar(platform: StatsPlatform, url: String?) {
    var image by remember(platform, url) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(platform, url) {
        if (url != null) image = withContext(Dispatchers.IO) { loadYouTubeAvatar(url)?.asImageBitmap() }
    }
    Box(Modifier.size(42.dp).background(Color(platform.color), ALStudioShapes.card), contentAlignment = Alignment.Center) {
        val bitmap = image
        if (bitmap != null) Image(bitmap, "Foto oficial do canal", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        else Text(platform.symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}

/** Mesmo cartão e números da aba Vídeos; miniaturas automáticas. */
@Composable private fun StatsRecentVideo(video: YouTubeVideo, enabled: Boolean, onVideos: () -> Unit) {
    var bitmap by remember(video.id, video.thumbnail) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    val requested = video.thumbnail != null
    LaunchedEffect(video.id, video.thumbnail, requested) {
        if (requested) bitmap = withContext(Dispatchers.IO) { loadYouTubeThumbnail(video.thumbnail)?.asImageBitmap() }
    }
    ChannelVideoRow(video, bitmap, true, enabled = enabled, onClick = onVideos)
}

@Composable private fun StatsSummaryCompactCard(label: String, value: String, coverage: String, modifier: Modifier) {
    OutlinedCard(modifier) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(coverage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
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

@Composable private fun StatsCompactEvolution(points: List<StatsSnapshot>, official: Boolean, youtube: Boolean, onSource: (Boolean) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    var sourceMenu by remember { mutableStateOf(false) }
    var help by remember { mutableStateOf(false) }
    val summary = remember(points) { ChannelEvolutionRules.summarize(points.mapNotNull { p -> p.views?.let { p.recordedAt to it } }) }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Evolução das visualizações", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                IconButton(onClick = { help = true }, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.HelpOutline, "Sobre evolução e coletas", Modifier.size(20.dp)) }
                IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(40.dp)) { Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, if (expanded) "Recolher gráfico" else "Expandir gráfico", Modifier.size(20.dp)) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(statsNumber(summary?.last), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (youtube) Box {
                    TextButton(onClick = { sourceMenu = true }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                        Text(if (official) "API oficial" else "Manuais", style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Default.ExpandMore, "Origem do gráfico", Modifier.size(16.dp))
                    }
                    DropdownMenu(sourceMenu, { sourceMenu = false }) {
                        DropdownMenuItem(text = { Text("API oficial") }, onClick = { onSource(true); sourceMenu = false })
                        DropdownMenuItem(text = { Text("Manuais") }, onClick = { onSource(false); sourceMenu = false })
                    }
                }
            }
            if (summary != null) {
                if (expanded && points.size >= 2) StatsLineChart(points)
                Text(when {
                    summary.count < 2 -> "1 coleta • aguardando outro registro"
                    summary.unchanged -> "${summary.count} coletas • sem alteração observada"
                    else -> "${summary.count} coletas • mín. ${statsNumber(summary.min)} • máx. ${statsNumber(summary.max)}"
                }, style = MaterialTheme.typography.labelSmall)
                Text("Última coleta: ${statsDate(summary.lastTime)}", style = MaterialTheme.typography.labelSmall)
                if (expanded) Text(summary.lastChangeTime?.let { "Última mudança observada: ${statsDate(it)}" }
                    ?: "Nenhuma mudança observada desde ${statsDate(summary.firstTime)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else Text("Nenhum registro desta origem.", style = MaterialTheme.typography.labelSmall)
        }
    }
    if (help) StatsCompactDialog("Sobre as visualizações", { help = false }) {
        Text("O total oficial do canal (channels.list) e os números de cada vídeo (videos.list) têm coletas independentes. Os números podem ser atualizados pela plataforma em momentos diferentes. Não somamos a lista para substituir o total oficial, pois a cobertura pode ser parcial.")
        Text("Última coleta é o horário em que o dado foi obtido; última mudança observada é a primeira coleta da última mudança encontrada nos registros exibidos, não o horário exato em que a plataforma atualizou a contagem. Até 14 registros da origem selecionada.")
        summary?.let { Text("Janela: ${statsDate(it.firstTime)} até ${statsDate(it.lastTime)} • ${it.count} coletas") }
    }
}

@Composable private fun StatsLineChart(points: List<StatsSnapshot>) {
    val min = points.minOf { it.views!! }; val max = points.maxOf { it.views!! }
    val start = points.first().recordedAt; val end = points.last().recordedAt
    val grid = MaterialTheme.colorScheme.outlineVariant
    val line = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(if (min == max) 32.dp else 56.dp).padding(4.dp)) {
        if (min != max) repeat(3) { i -> val y = size.height * i / 2f; drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx()) }
        val positions = points.mapIndexed { index, p ->
            val x = if (end == start) index.toFloat() / (points.size - 1) else ((p.recordedAt - start).toDouble() / (end - start)).toFloat()
            val y = if (max == min) .5f else 1f - ((p.views!! - min).toDouble() / (max - min)).toFloat()
            Offset(x * size.width, y * size.height)
        }
        positions.zipWithNext().forEach { (a, b) -> drawLine(line, a, b, strokeWidth = 2.dp.toPx()) }
        positions.forEach { drawCircle(line, 2.dp.toPx(), it) }
    }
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
