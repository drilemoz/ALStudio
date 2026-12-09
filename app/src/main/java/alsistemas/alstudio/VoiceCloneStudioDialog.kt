package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext

/** Catálogo global e síntese local ou no servidor, conforme o perfil selecionado. */
@Composable
internal fun VoiceCloneStudioDialog(project: VideoProject, cue: SubtitleCue?,
    onSave: (VideoProject) -> Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val latestProject by rememberUpdatedState(project)
    val scope = rememberCoroutineScope()
    val download by VoiceModelDownloads.state.collectAsState()
    val library = remember(context) { VoiceCloneLibrary(context) }
    val prefs = remember(context) { context.getSharedPreferences("voice_clone_bridge_v1", 0) }
    var profiles by remember { mutableStateOf(library.load()) }
    val speaker = project.subtitleSpeakers.firstOrNull { it.id == cue?.speakerId }
    val assignedId = if (speaker != null) project.voiceIaVoices.speakerCloneProfiles[speaker.id]
        else cue?.id?.let { project.voiceIaVoices.cueCloneProfiles[it] }
    var selectedId by remember(project.id, cue?.id) { mutableStateOf(assignedId) }
    val active = profiles.firstOrNull { it.id == selectedId }
    var origin by remember { mutableStateOf(prefs.getString("url", "") ?: "") }
    var token by remember { mutableStateOf("") }
    var working by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<VoiceCloneProfile?>(null) }
    var localInstalled by remember { mutableStateOf(PocketVoiceLocal.installed(context)) }
    var modelLabel by remember { mutableStateOf(PocketVoiceLocal.modelLabel(context)) }
    var generationJob by remember { mutableStateOf<Job?>(null) }
    var batchJob by remember { mutableStateOf<Job?>(null) }
    var batchProgress by remember { mutableStateOf(0f) }
    var confirmBatch by remember { mutableStateOf(false) }
    var reviewedBatch by remember { mutableStateOf<List<PocketVoiceBatch.Item>>(emptyList()) }
    var reviewedProject by remember { mutableStateOf<VideoProject?>(null) }
    var generationMode by remember(project.id, cue?.id) { mutableStateOf(if (cue == null) "batch" else "single") }
    var showTest by remember { mutableStateOf(false) }
    val batchPending = remember(project, profiles) { PocketVoiceBatch.pending(project, profiles) }
    var settingsPage by remember { mutableStateOf("") }
    var returnToWizard by remember { mutableStateOf(false) }
    var settingsParent by remember { mutableStateOf("") }
    var wizardParent by remember { mutableStateOf("") }
    var wizardDraft by remember { mutableStateOf(VoiceWizardDraft()) }
    DisposableEffect(wizardDraft) { val owned = wizardDraft; onDispose { owned.clearRecording() } }
    fun openWizard() {
        wizardParent = settingsPage
        wizardDraft = VoiceWizardDraft()
        settingsPage = "wizard"
    }
    fun openSettings(next: String) {
        settingsParent = settingsPage
        settingsPage = next
    }
    fun backSettings() {
        if (working) return
        if (returnToWizard && settingsPage in listOf("models", "sherpa")) {
            returnToWizard = false; settingsPage = "wizard"
        } else if (settingsPage == "wizard" && wizardDraft.step.value in 1..2) {
            wizardDraft.step.value--
        } else if (settingsPage == "wizard") {
            wizardDraft = VoiceWizardDraft(); settingsPage = wizardParent
        } else if (settingsPage in listOf("models", "sherpa", "server", "catalog", "diagnostics")) {
            settingsPage = settingsParent; settingsParent = ""
        } else if (settingsPage.isNotEmpty()) settingsPage = "" else onClose()
    }
    var testText by remember { mutableStateOf("Olá, este é um teste de voz offline.") }
    var previewFile by remember { mutableStateOf<java.io.File?>(null) }
    val preview = remember { PocketVoicePreview() }
    DisposableEffect(preview) { onDispose { preview.close() } }
    LaunchedEffect(download.active) {
        if (!download.active) {
            localInstalled = PocketVoiceLocal.installed(context)
            modelLabel = PocketVoiceLocal.modelLabel(context)
        }
    }
    LaunchedEffect(selectedId, modelLabel, settingsPage) {
        preview.clear()
        previewFile = null
    }
    LaunchedEffect(generationMode, showTest, testText) {
        preview.clear()
        previewFile = null
    }
    if (confirmBatch) AlertDialog(onDismissRequest = { confirmBatch = false },
        title = { Text("Gerar lote offline?") },
        text = {
            Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Gerar ${reviewedBatch.size} falas? Áudios existentes e escolhas de voz original ficam intactos. Se uma fala falhar, nenhuma nova faixa será salva.")
                if (reviewedBatch.any { it.profile.engine == VoiceClonePolicy.POCKET_PT }) Text("Português: mantenha o modo avião e as redes desligadas.")
                HorizontalDivider()
                reviewedBatch.forEach { item ->
                    Text("${item.profile.name}: ${item.cue.text}", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = {
            confirmBatch = false
            val initial = latestProject
            val items = PocketVoiceBatch.pending(initial, profiles).take(PocketVoiceBatch.LIMIT)
            if (items.isEmpty() || working || VoiceModelDownloads.state.value.active) return@TextButton
            if (initial != reviewedProject || items != reviewedBatch) {
                message = "O projeto ou as vozes mudaram. Revise o lote novamente."
                return@TextButton
            }
            preview.stop(); working = true; batchProgress = 0f
            message = "Preparando lote offline…"
            batchJob = scope.launch {
                try {
                    PocketVoiceBatch.generate(context, initial, items, { latestProject }, onSave) { done, total, name ->
                        batchProgress = done.toFloat() / total
                        message = "$done/$total falas geradas · $name"
                    }
                    message = "${items.size} falas inseridas. Abra outro lote para continuar."
                } catch (e: CancellationException) { message = "Lote cancelado. Nenhuma nova faixa salva."; throw e }
                catch (e: Exception) { message = (e.message ?: "Falha no lote.") + " Nenhuma nova faixa salva." }
                finally { working = false; batchJob = null }
            }
        }) { Text("Gerar") } },
        dismissButton = { TextButton(onClick = { confirmBatch = false }) { Text("Cancelar") } })
    Dialog(onDismissRequest = ::backSettings) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().heightIn(max = 660.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(when (settingsPage) {
                    "pt" -> "Cadastrar voz em português"
                    "wizard" -> "Clonar nova voz"
                    "models" -> "Modelos offline · Português"
                    "sherpa" -> "Modelo Sherpa local"
                    "server" -> "Servidor externo"
                    "catalog" -> "Minhas vozes"
                    "settings" -> "Ajustes de voz"
                    "diagnostics" -> "Diagnóstico de voz"
                    else -> "Gerar vozes clonadas"
                }, style = MaterialTheme.typography.titleMedium)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (settingsPage.isNotEmpty() && settingsPage != "wizard") TextButton(onClick = ::backSettings, enabled = !working) { Icon(Icons.Default.ArrowBack, null); Text("Voltar") }
                    else if (settingsPage.isEmpty()) {
                        FilterChip(selected = generationMode == "single", onClick = { generationMode = "single" }, enabled = !working && cue != null, label = { Text("Esta fala") })
                        FilterChip(selected = generationMode == "batch", onClick = { generationMode = "batch" }, enabled = !working, label = { Text("Lote (${batchPending.size})") })
                        TextButton(onClick = { settingsPage = "settings" }, enabled = !working) { Text("Ajustes") }
                    }
                }
                if (settingsPage !in listOf("models", "sherpa")) VoiceDownloadStatus()
                HorizontalDivider()
                key(settingsPage) {
                    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (settingsPage) {
                        "diagnostics" -> VoiceOfflineDiagnostics(profiles)
                        "models" -> {
                            PocketCompanionPanel(onBusy = { working = it }, enabled = !working)
                        }
                        "sherpa" -> {
                            SherpaModelSettings(enabled = !working, onBusy = { working = it }, onChanged = {
                                localInstalled = PocketVoiceLocal.installed(context)
                                modelLabel = PocketVoiceLocal.modelLabel(context)
                            })
                        }
                        "wizard" -> VoiceCloneWizard(library, allowServer = true, onBusy = { working = it },
                            onModels = { returnToWizard = true; settingsPage = it }, onSaved = { profile ->
                                profiles = library.load(); selectedId = profile.id
                                message = "Voz salva: ${profile.name}. Vincule ao personagem para gerar."
                            }, onFinish = { wizardDraft = VoiceWizardDraft(); settingsPage = "" }, draft = wizardDraft, onExit = ::backSettings)
                        "pt" -> {
                    PocketPortuguesePanel(onBusy = { working = it }, enabled = !working,
                        onRegister = { label, voice ->
                            working = true
                            scope.launch {
                                try {
                                    require(voice in PocketPortugueseBridge.voices(context)) { "Voz PT indisponível." }
                                    val profile = withContext(Dispatchers.IO) { library.addCompanion(label, voice) }
                                    profiles = library.load()
                                    selectedId = profile.id
                                    message = "Voz portuguesa disponível na biblioteca. Selecione a fala para gerar."
                                } catch (e: CancellationException) { throw e }
                                catch (e: Exception) { message = e.message ?: "Falha ao cadastrar voz PT." }
                                finally { working = false }
                            }
                        }, showModels = false)
                        }
                        "catalog" -> {
                            Button(onClick = ::openWizard, enabled = !working, modifier = Modifier.fillMaxWidth()) { Text("Clonar nova voz") }
                Text("Escolher voz salva", fontWeight = FontWeight.SemiBold)
                VoiceCloneCatalog(profiles, enabled = !working, selectedId = selectedId, assignedId = assignedId,
                    onSelect = { profile -> selectedId = profile.id; settingsPage = "" },
                    onRename = { profile, name ->
                        runCatching { library.rename(profile.id, name) }.onSuccess {
                            profiles = library.load(); message = "Voz renomeada."
                        }.onFailure { message = it.message ?: "Falha ao renomear." }
                    }, onDelete = { deleteTarget = it })
                        }
                        "settings" -> {
                            VoiceMenuRow(Icons.Default.FolderOpen, "Minhas vozes", "Pesquisar e gerenciar", enabled = !working) { openSettings("catalog") }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VoiceMenuTile(Icons.Default.Download, "Português offline", "Motor auxiliar", Modifier.weight(1f), enabled = !working) { openSettings("models") }
                                VoiceMenuTile(Icons.Default.Storage, "Inglês offline", "Modelo local", Modifier.weight(1f), enabled = !working) { openSettings("sherpa") }
                            }
                            VoiceMenuRow(Icons.Default.Settings, "Servidor externo", "Endereço HTTPS opcional", enabled = !working) { openSettings("server") }
                            VoiceMenuRow(Icons.Default.Info, "Diagnóstico", "Verificar modelos e vozes", enabled = !working) { openSettings("diagnostics") }
                        }
                        "server" -> {
                            CloneServerSettings(origin, { origin = it }, token, { token = it }, enabled = !working)
                        }
                        else -> {
                if (generationMode == "single") {
                Text("Voz selecionada", fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { openSettings("catalog") }, enabled = !working, modifier = Modifier.fillMaxWidth()) {
                    Text(active?.name ?: "Escolher voz salva")
                }
                if (active != null) Text(VoiceClonePolicy.label(active.engine), style = MaterialTheme.typography.labelSmall)
                TextButton(onClick = ::openWizard, enabled = !working) { Text("Clonar nova voz") }
                if (active?.engine == VoiceClonePolicy.POCKET && !localInstalled) {
                    Text(modelLabel, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { openSettings("sherpa") }, enabled = !working) { Text("Preparar modelo offline") }
                }
                if (cue != null) {
                    Text("Fala: ${cue.text.take(110)}", style = MaterialTheme.typography.bodySmall)
                    Text("Destino: ${speaker?.name ?: "Fala sem personagem"}",
                        style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            val id = selectedId ?: return@OutlinedButton
                            val saved = project.voiceIaVoices
                            val revised = if (speaker != null) saved.copy(
                                speakerCloneProfiles = saved.speakerCloneProfiles + (speaker.id to id))
                            else saved.copy(cueCloneProfiles = saved.cueCloneProfiles + (cue.id to id))
                            message = if (onSave(project.copy(voiceIaVoices = revised)))
                                "Voz vinculada ao personagem/fala neste projeto." else "Falha ao salvar vínculo."
                        }, enabled = !working && active != null) { Text("Fixar voz") }
                        if (assignedId != null) TextButton(onClick = {
                            val saved = project.voiceIaVoices
                            val revised = if (speaker != null) saved.copy(
                                speakerCloneProfiles = saved.speakerCloneProfiles - speaker.id)
                            else saved.copy(cueCloneProfiles = saved.cueCloneProfiles - cue.id)
                            message = if (onSave(project.copy(voiceIaVoices = revised)))
                                "Vínculo removido, sem apagar áudio existente." else "Falha ao salvar."
                        }, enabled = !working) { Text("Desvincular") }
                    }
                    if (assignedId != null) Text("Voz fixa: ${profiles.firstOrNull { it.id == assignedId }?.name ?: "referência indisponível"}",
                        style = MaterialTheme.typography.labelSmall)
                }
                HorizontalDivider()
                val local = active?.engine == VoiceClonePolicy.POCKET
                val companion = active?.engine == VoiceClonePolicy.POCKET_PT
                Text(if (active == null) "3. Selecione uma voz" else if (local || companion) "3. Gerar fala offline" else "3. Gerar fala no servidor", fontWeight = FontWeight.SemiBold)
                val hasExisting = cue != null && project.audioTracks.any { it.kind == VoiceIaPolicy.KIND && it.subtitleId == cue.id }
                if (hasExisting) Text("Esta fala já tem áudio IA. Gerar novamente substituirá somente essa faixa.", style = MaterialTheme.typography.bodySmall)
                if (cue != null && active != null && (cue.text.isBlank() || cue.text.length > (if (local || companion) 400 else 800))) {
                    Text("Texto vazio ou acima do limite do motor.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (local) Text("O texto e a referência permanecem no aparelho. Use WAV PCM 16 bits; até 400 caracteres por fala.", style = MaterialTheme.typography.bodySmall)
                if (local) {
                    TextButton(onClick = { showTest = !showTest }, enabled = !working) { Text(if (showTest) "Ocultar teste" else "Testar voz (opcional)") }
                    if (showTest) {
                    Text("Teste do modelo · sem alterar o projeto", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = testText, onValueChange = { testText = it.take(400) },
                        label = { Text("Texto para testar a voz") }, modifier = Modifier.fillMaxWidth(),
                        enabled = !working, maxLines = 3)
                    OutlinedButton(onClick = {
                        val profile = active ?: return@OutlinedButton
                        val text = testText.trim()
                        preview.clear(); previewFile = null
                        working = true
                        message = "Testando voz local…"
                        scope.launch {
                            var generated: java.io.File? = null
                            try {
                                val started = android.os.SystemClock.elapsedRealtime()
                                val file = PocketVoiceLocal.synthesize(context, profile, text)
                                generated = file
                                preview.setFile(file)
                                previewFile = file
                                generated = null
                                val elapsed = (android.os.SystemClock.elapsedRealtime() - started) / 1000.0
                                message = "Teste gerado em %.1f s. Ouça e avalie idioma e timbre; nada foi inserido no projeto.".format(elapsed)
                            } catch (e: CancellationException) { throw e }
                            catch (e: Exception) { message = e.message ?: "Falha no teste offline." }
                            finally { generated?.delete(); working = false }
                        }
                    }, enabled = !working && !download.active && localInstalled && PocketVoiceLocal.supported() && testText.isNotBlank()) {
                        Text("Gerar teste offline")
                    }
                    if (previewFile != null) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { runCatching { preview.play() }.onFailure { message = it.message ?: "Falha na reprodução." } }, enabled = !working) { Text("Ouvir teste") }
                        TextButton(onClick = { preview.stop() }) { Text("Parar") }
                        TextButton(onClick = { preview.clear(); previewFile = null }, enabled = !working) { Text("Apagar") }
                    }
                    }
                } else if (companion) {
                    Text("Português experimental: mantenha modo avião e todas as redes desligadas. O motor auxiliar precisa manter a voz cadastrada e ser o TTS preferencial. Até 400 caracteres por fala.", style = MaterialTheme.typography.bodySmall)
                } else if (active != null) {
                    Text(if (origin.isBlank() || token.isBlank()) "Servidor não configurado nesta sessão." else "Servidor configurado.", style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { openSettings("server") }, enabled = !working) { Text("Configurar servidor") }
                }
                Button(onClick = {
                    preview.stop()
                    val profile = active ?: return@Button
                    val currentCue = cue ?: return@Button
                    working = true
                    message = "Gerando. A chamada não será repetida automaticamente em caso de erro."
                    generationJob = scope.launch {
                        var output: java.io.File? = null
                        try {
                            val generated = if (profile.engine == VoiceClonePolicy.POCKET) {
                                PocketVoiceLocal.synthesize(context, profile, currentCue.text)
                            } else if (profile.engine == VoiceClonePolicy.POCKET_PT) {
                                PocketPortugueseBridge.synthesize(context,
                                    requireNotNull(profile.companionVoice), currentCue.text)
                            } else {
                                require(VoiceClonePolicy.remoteEngine(profile.engine))
                                val normalized = VoiceClonePolicy.checkEndpoint(origin)
                                prefs.edit().putString("url", normalized).apply()
                                VoiceCloneClient.synthesize(context, normalized, token, profile, currentCue.text)
                            }
                            output = generated
                            val current = latestProject
                            require(current.id == project.id) { "Projeto alterado durante a geração." }
                            val audio = withContext(Dispatchers.IO) {
                                VoiceCloneAudio.prepare(generated, current, currentCue, profile)
                            }
                            val latest = latestProject
                            require(latest == current) { "Projeto alterado durante a preparação do áudio. Gere novamente." }
                            val revised = latest.copy(
                                originalVoiceCues = latest.originalVoiceCues - currentCue.id,
                                clips = GeneratedVoiceMix.lowerOriginal(latest.clips, audio.startMs, audio.durationMs),
                                audioTracks = latest.audioTracks.filterNot {
                                    it.kind == VoiceIaPolicy.KIND && it.subtitleId == currentCue.id
                                } + audio)
                            if (!onSave(revised)) throw IllegalStateException("Falha ao salvar a faixa no projeto.")
                            output = null // Arquivo agora pertence ao projeto; não apagar.
                            message = "WAV inserido. O áudio original dos clipes com esta voz fica em até 10%."
                        } catch (e: CancellationException) { message = "Geração cancelada."; throw e }
                        catch (e: Exception) {
                            message = (e.message ?: "Falha ao gerar a voz.") +
                                " Nenhuma repetição automática foi feita."
                        } finally { output?.delete(); working = false; generationJob = null }
                    }
                }, enabled = !working && (!download.active || (!local && !companion)) && active != null && cue != null && (if (local) localInstalled && PocketVoiceLocal.supported() && cue.text.isNotBlank() && cue.text.length <= 400 else if (companion) cue.text.isNotBlank() && cue.text.length <= 400 else origin.isNotBlank() && token.isNotBlank() && cue.text.isNotBlank() && cue.text.length <= 800), modifier = Modifier.fillMaxWidth()) {
                    Text(if (generationJob != null) "Gerando…" else "Gerar e inserir esta fala")
                }
                if (generationJob != null && (local || companion)) TextButton(onClick = { generationJob?.cancel() }) { Text("Cancelar geração offline") }
                } else {
                val nextItems = batchPending.take(PocketVoiceBatch.LIMIT)
                Text("Lote de vozes offline", fontWeight = FontWeight.SemiBold)
                Text("${batchPending.size} pendentes · ${nextItems.size} nesta rodada. Áudios existentes e voz original são preservados.", style = MaterialTheme.typography.bodySmall)
                if (nextItems.isEmpty()) Text("Vincule uma voz offline ao personagem ou à fala para gerar o lote.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    reviewedProject = project; reviewedBatch = nextItems; confirmBatch = true
                }, enabled = !working && !download.active && nextItems.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                    Text("Gerar lote offline · ${nextItems.size}")
                }
                nextItems.forEach { item ->
                    key(item.cue.id) {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp)) {
                                Text(item.profile.name, style = MaterialTheme.typography.titleSmall)
                                Text(item.cue.text.take(120), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (batchPending.size > nextItems.size) Text("Outras ${batchPending.size - nextItems.size} falas ficarão para a próxima rodada.", style = MaterialTheme.typography.labelSmall)
                }
                        }
                    }
                    }
                }
                if (batchJob != null) {
                    LinearProgressIndicator(progress = { batchProgress }, modifier = Modifier.fillMaxWidth())
                    TextButton(onClick = { batchJob?.cancel() }) { Text("Cancelar lote offline") }
                }
                if (working && batchJob == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (settingsPage.isEmpty()) TextButton(onClick = onClose, enabled = !working) { Text("Fechar") }
            }
        }
    }
    deleteTarget?.let { profile ->
        AlertDialog(onDismissRequest = { deleteTarget = null },
            title = { Text("Excluir referência ${profile.name}?") },
            text = { Text(if (profile.engine == VoiceClonePolicy.POCKET_PT) "Remove apenas o vínculo da biblioteca ALStudio. A voz do motor auxiliar e os WAVs gerados permanecem." else "Projetos que usam esta voz perderão a referência para novas falas. Os WAVs já gerados permanecem.") },
            confirmButton = { TextButton(onClick = {
                runCatching { library.remove(profile) }.onSuccess {
                    profiles = library.load()
                    if (selectedId == profile.id) selectedId = null
                    message = "Referência excluída."
                }.onFailure { message = it.message ?: "Não foi possível excluir." }
                deleteTarget = null
            }) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancelar") } })
    }
}
