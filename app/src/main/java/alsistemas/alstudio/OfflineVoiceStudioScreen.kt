package alsistemas.alstudio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Standalone entry point; shares existing models and voice library, never opens a project. */
@Composable
internal fun OfflineVoiceStudioScreen(onBack: () -> Unit, initialPage: String = "menu") {
    val rootPage = initialPage.takeIf { it in setOf("menu", "library", "lab", "settings") } ?: "menu"
    val context = LocalContext.current
    val library = remember(context) { VoiceCloneLibrary(context) }
    val scope = rememberCoroutineScope()
    val download by VoiceModelDownloads.state.collectAsState()
    var page by rememberSaveable(rootPage) { mutableStateOf(rootPage) }
    var returnToWizard by rememberSaveable { mutableStateOf(false) }
    var labParent by rememberSaveable(rootPage) { mutableStateOf(rootPage) }
    var wizardParent by rememberSaveable(rootPage) { mutableStateOf(rootPage) }
    var modelsParent by rememberSaveable { mutableStateOf("settings") }
    var wizardDraft by remember { mutableStateOf(VoiceWizardDraft()) }
    DisposableEffect(wizardDraft) { val owned = wizardDraft; onDispose { owned.clearRecording() } }
    var menuExpanded by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var profiles by remember { mutableStateOf(library.load()) }
    var labVoiceId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<VoiceCloneProfile?>(null) }
    val prefs = remember(context) { context.getSharedPreferences("voice_clone_bridge_v1", 0) }
    var origin by remember { mutableStateOf(prefs.getString("url", "") ?: "") }
    fun open(next: String) {
        if (busy) return
        if (next == "lab") labParent = page
        if (next == "wizard") {
            if (returnToWizard && page in listOf("models", "sherpa")) returnToWizard = false
            else { wizardDraft = VoiceWizardDraft(); wizardParent = page }
        }
        if (next in listOf("models", "sherpa", "server", "diagnostics")) modelsParent = page
        profiles = library.load()
        if (next != "lab") labVoiceId = null
        status = ""
        page = next
    }
    fun back() { if (!busy) {
        if (page == rootPage) onBack()
        else if (page == "wizard" && wizardDraft.step.value in 1..2) { wizardDraft.step.value-- }
        else {
            val previous = when (page) {
                "lab" -> labParent
                "wizard" -> wizardParent
                "models", "sherpa", "server" -> modelsParent
                "diagnostics" -> modelsParent
                else -> rootPage
            }
            if (page == "wizard") wizardDraft = VoiceWizardDraft()
            if (page in listOf("models", "sherpa") && returnToWizard) returnToWizard = false
            labVoiceId = null
            profiles = library.load()
            status = ""
            page = previous
        }
    } }
    BackHandler(enabled = busy || page != "menu") { back() }
    val title = when (page) {
        "models" -> "Modelos offline · Português"
        "sherpa" -> "Modelo Sherpa local"
        "settings" -> "Configurações de voz"
        "diagnostics" -> "Diagnóstico de voz"
        "server" -> "Servidor externo"
        "portuguese" -> "Configurar voz PT"
        "wizard" -> "Clonar nova voz"
        "lab" -> "Laboratório de voz"
        "library" -> "Minhas vozes"
        else -> "Vozes IA"
    }
    Column(Modifier.fillMaxSize()) {
        VoiceStudioHeading(title, ::back, enabled = !busy) {
            if (page == "menu") {
                IconButton(onClick = { open("settings") }, enabled = !busy) { Icon(Icons.Default.Settings, "Configurações de voz") }
                Box {
                    IconButton(onClick = { menuExpanded = true }, enabled = !busy) { Icon(Icons.Default.MoreVert, "Mais opções") }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text("Diagnóstico") }, onClick = { menuExpanded = false; open("diagnostics") })
                        DropdownMenuItem(text = { Text("Servidor externo") }, onClick = { menuExpanded = false; open("server") })
                    }
                }
            }
        }
        key(page) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (page) {
                    "settings" -> {
                        VoiceMenuRow(Icons.Default.Download, "Português e motor auxiliar", "Instalar, baixar e remover pacotes") { open("models") }
                        VoiceMenuRow(Icons.Default.Storage, "Modelo Sherpa local", "Modelo inglês e importação compatível") { open("sherpa") }
                        VoiceMenuRow(Icons.Default.Settings, "Servidor externo", "Endereço HTTPS opcional") { open("server") }
                        VoiceMenuRow(Icons.Default.GraphicEq, "Laboratório de voz", "Testar uma voz sem projeto") { open("lab") }
                        VoiceMenuRow(Icons.Default.Info, "Diagnóstico", "Verificar modelos e vozes disponíveis") { open("diagnostics") }
                    }
                    "diagnostics" -> VoiceOfflineDiagnostics(profiles)
                    "sherpa" -> SherpaModelSettings(enabled = !busy, onBusy = { busy = it })
                    "server" -> CloneServerSettings(origin, { origin = it }, enabled = !busy)
                    "models" -> {
                        Text("Prepare o motor e o idioma antes de testar. Apenas os downloads exigem internet.")
                        PocketCompanionPanel(onBusy = { busy = it }, enabled = !busy)
                        if (!busy) OutlinedButton(onClick = { if (!returnToWizard) page = modelsParent; open("wizard") }, modifier = Modifier.fillMaxWidth()) { Text("Ir ao assistente de clonagem") }
                    }
                    "portuguese" -> {
                        if (!busy) TextButton(onClick = { open("models") }) { Text("Abrir modelos offline") }
                        PocketPortuguesePanel(onBusy = { busy = it }, enabled = !busy,
                            onRegister = { label, voice ->
                                if (!busy) {
                                    busy = true
                                    scope.launch {
                                        try {
                                            require(voice in PocketPortugueseBridge.voices(context)) { "Voz PT indisponível." }
                                            val profile = withContext(Dispatchers.IO) { library.addCompanion(label, voice) }
                                            profiles = library.load()
                                            status = "${profile.name} salva na biblioteca."
                                        } catch (e: CancellationException) { throw e }
                                        catch (e: Exception) { status = e.message ?: "Falha ao cadastrar voz." }
                                        finally { busy = false }
                                    }
                                }
                            }, showModels = false)
                    }
                    "wizard" -> VoiceCloneWizard(library, allowServer = false, onBusy = { busy = it },
                        onModels = { returnToWizard = true; open(it) }, onSaved = { profiles = library.load() },
                        onFinish = { wizardDraft = VoiceWizardDraft(); open("library") }, draft = wizardDraft, onExit = ::back)
                    "lab" -> OfflineVoiceLab(profiles, initialVoiceId = labVoiceId, onBusy = { busy = it }, onSetup = { open("wizard") })
                    "library" -> {
                        Text("Biblioteca compartilhada com todos os projetos.", style = MaterialTheme.typography.bodySmall)
                        VoiceCloneCatalog(profiles, enabled = !busy, onTest = { profile ->
                            labVoiceId = profile.id; open("lab")
                        }, onRename = { profile, name ->
                            runCatching { library.rename(profile.id, name) }.onSuccess {
                                profiles = library.load(); status = "Voz renomeada."
                            }.onFailure { status = it.message ?: "Falha ao renomear." }
                        }, onDelete = { deleteTarget = it })
                        Button(onClick = { open("wizard") }, modifier = Modifier.fillMaxWidth()) { Text("Clonar nova voz") }
                        OutlinedButton(onClick = { open("lab") }, modifier = Modifier.fillMaxWidth()) { Text("Testar voz salva") }
                    }
                    else -> {
                        Text("Crie e teste vozes sem precisar de um vídeo.", style = MaterialTheme.typography.bodyMedium)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VoiceMenuTile(Icons.Default.RecordVoiceOver, "Clonar nova voz", "Gravar ou importar", Modifier.weight(1f)) { open("wizard") }
                            VoiceMenuTile(Icons.Default.FolderOpen, "Minhas vozes", "${profiles.size} cadastradas", Modifier.weight(1f)) { open("library") }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VoiceMenuTile(Icons.Default.GraphicEq, "Laboratório de voz", "Testar e ouvir", Modifier.weight(1f)) { open("lab") }
                            VoiceMenuTile(Icons.Default.Download, "Modelos", "Motor e idioma", Modifier.weight(1f)) { open("settings") }
                        }
                        VoiceMenuRow(Icons.Default.Memory, "Pocket TTS · Português", "Consultar estado do motor") { open("diagnostics") }
                        Text(if (download.active && download.model == VoiceModelDownloads.Model.EN) "Modelo Sherpa sendo baixado." else if (PocketVoiceLocal.installed(context)) "Modelo Sherpa local disponível." else "Modelo Sherpa local não instalado. Instale nos ajustes de voz, se desejar testar em inglês.", style = MaterialTheme.typography.bodySmall)
                        Text("Português offline requer motor auxiliar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
            }
        }
        if (page !in listOf("models", "sherpa")) VoiceDownloadStatus(showFinished = true)
        if (busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Operação em andamento. Use o cancelamento disponível na tela antes de sair.",
                style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(12.dp))
        }
    }
    deleteTarget?.let { profile ->
        AlertDialog(onDismissRequest = { deleteTarget = null },
            title = { Text("Excluir ${profile.name}?") },
            text = { Text("Novas falas em projetos vinculados perderão a referência. Os áudios já gerados e a voz no motor auxiliar permanecem.") },
            confirmButton = { TextButton(onClick = {
                runCatching { library.remove(profile) }.onSuccess {
                    profiles = library.load(); status = "Voz excluída."
                }.onFailure { status = it.message ?: "Falha ao excluir." }
                deleteTarget = null
            }) { Text("Excluir") } }, dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun OfflineVoiceLab(profiles: List<VoiceCloneProfile>, initialVoiceId: String?, onBusy: (Boolean) -> Unit, onSetup: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val voices = profiles.filter { it.engine == VoiceClonePolicy.POCKET || it.engine == VoiceClonePolicy.POCKET_PT }
    var selectedId by remember { mutableStateOf(voices.firstOrNull { it.id == initialVoiceId }?.id ?: voices.firstOrNull()?.id) }
    val active = voices.firstOrNull { it.id == selectedId }
    var input by rememberSaveable { mutableStateOf("Uai, sô! Esse trem agora funciona sem internet!") }
    var consent by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }
    var exportBusy by remember { mutableStateOf(false) }
    var hasPreview by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var playback by remember { mutableStateOf<PocketVoicePreview.Playback?>(null) }
    var position by remember { mutableIntStateOf(0) }
    var metrics by remember { mutableStateOf<VoiceLabMetrics?>(null) }
    val preview = remember { PocketVoicePreview() }
    DisposableEffect(preview) { onDispose { preview.close() } }
    fun resetPreview() {
        preview.clear(); hasPreview = false; metrics = null; playback = null; position = 0
    }
    LaunchedEffect(playback) {
        while (playback == PocketVoicePreview.Playback.PLAYING) {
            position = preview.positionMs()
            delay(200)
        }
    }
    Text("Teste offline · sem alterar projetos", style = MaterialTheme.typography.bodySmall)
    if (voices.isEmpty()) {
        Text("Nenhuma voz offline salva. Configure o motor português e cadastre uma voz.")
        Button(onClick = onSetup, modifier = Modifier.fillMaxWidth()) { Text("Configurar voz em português") }
        return
    }
    OutlinedButton(onClick = { query = ""; choosing = true }, enabled = job == null && !exportBusy, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.RecordVoiceOver, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(active?.name ?: "Selecionar voz")
            active?.let { Text(VoiceClonePolicy.label(it.engine), style = MaterialTheme.typography.labelSmall) }
        }
        Icon(Icons.Default.ArrowDropDown, contentDescription = "Escolher voz")
    }
    if (choosing) AlertDialog(onDismissRequest = { choosing = false }, title = { Text("Selecionar voz offline") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(query, { query = it }, singleLine = true, label = { Text("Buscar voz") }, modifier = Modifier.fillMaxWidth())
                val matches = voices.filter { VoiceCloneCatalogPolicy.matches(it.name, VoiceClonePolicy.label(it.engine), query) }.sortedBy { it.name.lowercase() }
                Column(Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
                    if (matches.isEmpty()) Text("Nenhuma voz encontrada.")
                    matches.forEach { voice ->
                        TextButton(onClick = {
                            if (selectedId != voice.id) { selectedId = voice.id; consent = false; resetPreview(); status = "" }
                            choosing = false
                        }, modifier = Modifier.fillMaxWidth()) {
                            Icon(if (selectedId == voice.id) Icons.Default.CheckCircle else Icons.Default.RecordVoiceOver, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(voice.name)
                                Text(VoiceClonePolicy.label(voice.engine), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { choosing = false }) { Text("Fechar") } })
    if (active?.engine == VoiceClonePolicy.POCKET_PT) Text("Ative o modo avião e desligue o Wi-Fi. O motor auxiliar deve ser o TTS preferencial do Android.", style = MaterialTheme.typography.bodySmall)
    val download by VoiceModelDownloads.state.collectAsState()
    val blockedByDownload = download.active && (active?.engine == VoiceClonePolicy.POCKET_PT || (download.model == VoiceModelDownloads.Model.EN && active?.engine == VoiceClonePolicy.POCKET))
    val ready = !blockedByDownload && active != null && (active.engine != VoiceClonePolicy.POCKET || (PocketVoiceLocal.supported() && PocketVoiceLocal.installed(context)))
    if (blockedByDownload) Text("Aguarde ou cancele o download antes deste teste offline.", style = MaterialTheme.typography.bodySmall)
    else if (!ready) Text("Modelo local não instalado ou arquitetura incompatível.", style = MaterialTheme.typography.bodySmall)
    OutlinedTextField(input, { if (input != it.take(400)) { input = it.take(400); resetPreview(); status = "" } }, label = { Text("Texto de teste") },
        modifier = Modifier.fillMaxWidth(), enabled = job == null && !exportBusy, maxLines = 4,
        supportingText = { Text("${input.length}/400 caracteres") })
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = consent, onCheckedChange = { consent = it; if (!it) { resetPreview(); status = "" } }, enabled = job == null && !exportBusy)
        Text("Tenho autorização para usar esta voz.")
    }
    Button(onClick = {
        val profile = active ?: return@Button
        val text = input.trim()
        resetPreview(); status = "Gerando teste offline…"; onBusy(true)
        job = scope.launch {
            var output: java.io.File? = null
            try {
                val start = android.os.SystemClock.elapsedRealtime()
                val generated = when (profile.engine) {
                    VoiceClonePolicy.POCKET -> PocketVoiceLocal.synthesize(context, profile, text)
                    VoiceClonePolicy.POCKET_PT -> PocketPortugueseBridge.synthesize(context, requireNotNull(profile.companionVoice), text)
                    else -> error("Selecione uma voz offline.")
                }
                output = generated
                val elapsed = (android.os.SystemClock.elapsedRealtime() - start) / 1000.0
                val info = withContext(Dispatchers.IO) { PocketOutputWav.inspect(generated, VoiceClonePolicy.MAX_OUTPUT) { ensureActive() } }
                metrics = VoiceLabMetrics(elapsed, info.seconds, info.rate, info.channels, generated.length())
                preview.setFile(generated); output = null; hasPreview = true
                status = "Teste pronto. Confira o timbre."
            } catch (e: CancellationException) { status = "Teste cancelado."; throw e }
            catch (e: Exception) { status = e.message ?: "Falha na geração offline." }
            finally { output?.delete(); job = null; onBusy(false) }
        }
    }, enabled = job == null && !exportBusy && ready && consent && input.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Gerar teste offline") }
    if (job != null) TextButton(onClick = { job?.cancel() }) { Text("Cancelar teste") }
    if (hasPreview) metrics?.let { result ->
        val playing = playback == PocketVoicePreview.Playback.PLAYING || playback == PocketVoicePreview.Playback.PREPARING
        val durationMs = (result.audioSeconds * 1000).toInt().coerceAtLeast(1)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Resultado do teste", style = MaterialTheme.typography.titleSmall)
                LinearProgressIndicator(progress = { (position.toFloat() / durationMs).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(VoiceLabMetrics.clock(position), style = MaterialTheme.typography.labelSmall)
                    Text(VoiceLabMetrics.clock(durationMs), style = MaterialTheme.typography.labelSmall)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(enabled = !exportBusy, onClick = {
                        if (playing) { preview.stop(); playback = null; position = 0 }
                        else {
                            position = 0
                            runCatching { preview.play { state ->
                                playback = state
                                if (state == PocketVoicePreview.Playback.FINISHED) position = durationMs
                                if (state == PocketVoicePreview.Playback.ERROR) { position = 0; status = "Falha na reprodução." }
                            } }.onFailure { playback = null; status = it.message ?: "Falha na reprodução." }
                        }
                    }) { Icon(if (playing) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = if (playing) "Parar" else "Ouvir") }
                    IconButton(enabled = !exportBusy, onClick = { resetPreview(); status = "Teste apagado." }) { Icon(Icons.Default.Delete, contentDescription = "Apagar teste") }
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Geração", style = MaterialTheme.typography.labelSmall)
                        Text("%.2f s".format(result.generationSeconds))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Áudio", style = MaterialTheme.typography.labelSmall)
                        Text("%.2f s".format(result.audioSeconds))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Velocidade", style = MaterialTheme.typography.labelSmall)
                        Text(result.speedLabel())
                    }
                }
                Text("WAV · ${result.rate} Hz · ${if (result.channels == 1) "mono" else "estéreo"} · ${result.bytes / 1024} KiB", style = MaterialTheme.typography.labelSmall)
                Text("Velocidade: segundos de áudio por segundo de geração. Não mede RAM nem qualidade da voz.", style = MaterialTheme.typography.labelSmall)
                VoiceTestExportPanel(clone = preview.currentFile(), original = null, authorized = consent,
                    enabled = job == null && !exportBusy, onBusy = { busy ->
                        if (busy) { preview.stop(); playback = null }
                        exportBusy = busy; onBusy(busy)
                    })
            }
        }
    }
    if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
}
