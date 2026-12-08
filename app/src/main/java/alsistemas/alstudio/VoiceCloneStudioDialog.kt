package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
    val library = remember(context) { VoiceCloneLibrary(context) }
    val prefs = remember(context) { context.getSharedPreferences("voice_clone_bridge_v1", 0) }
    var profiles by remember { mutableStateOf(library.load()) }
    var voiceName by remember { mutableStateOf("") }
    var engine by remember { mutableStateOf(if (PocketVoiceLocal.supported()) VoiceClonePolicy.POCKET else VoiceClonePolicy.CHATTERBOX) }
    val speaker = project.subtitleSpeakers.firstOrNull { it.id == cue?.speakerId }
    val assignedId = if (speaker != null) project.voiceIaVoices.speakerCloneProfiles[speaker.id]
        else cue?.id?.let { project.voiceIaVoices.cueCloneProfiles[it] }
    var selectedId by remember(project.id, cue?.id) { mutableStateOf(assignedId) }
    val active = profiles.firstOrNull { it.id == selectedId }
    var origin by remember { mutableStateOf(prefs.getString("url", "") ?: "") }
    var token by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }
    var working by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<VoiceCloneProfile?>(null) }
    var localInstalled by remember { mutableStateOf(PocketVoiceLocal.installed(context)) }
    var modelLabel by remember { mutableStateOf(PocketVoiceLocal.modelLabel(context)) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var confirmDownload by remember { mutableStateOf(false) }
    var confirmRemoveModel by remember { mutableStateOf(false) }
    var testText by remember { mutableStateOf("Olá, este é um teste de voz offline.") }
    var previewFile by remember { mutableStateOf<java.io.File?>(null) }
    val preview = remember { PocketVoicePreview() }
    DisposableEffect(preview) { onDispose { preview.close() } }
    LaunchedEffect(selectedId, modelLabel) {
        preview.clear()
        previewFile = null
    }
    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null && !working) scope.launch {
            working = true
            preview.clear(); previewFile = null
            message = "Importando modelo local…"
            try {
                PocketVoiceLocal.install(context, uri)
                message = "Arquivos do modelo instalados. Compatibilidade será testada na geração."
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = e.message ?: "Falha ao importar modelo." }
            finally { localInstalled = PocketVoiceLocal.installed(context); modelLabel = PocketVoiceLocal.modelLabel(context); working = false }
        }
    }
    val referencePicker = rememberDeviceAudioPicker(wavOnly = true) { uri ->
        if (uri != null && consent && !working) scope.launch {
            working = true
            try {
                val profile = library.add(context, uri, voiceName, engine)
                profiles = library.load()
                selectedId = profile.id
                message = "Referência privada salva: ${profile.name}. Selecione Vincular para fixá-la ao personagem."
                voiceName = ""
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = e.message ?: "Falha ao importar referência." }
            finally { working = false }
        }
    }
    if (confirmRemoveModel) AlertDialog(onDismissRequest = { confirmRemoveModel = false },
        title = { Text("Remover modelo Sherpa?") },
        text = { Text("Libera os pesos do modelo local. Mantém as referências e falas existentes; será necessário baixar ou importar um modelo para novas gerações.") },
        confirmButton = { TextButton(onClick = {
            confirmRemoveModel = false; working = true
            preview.clear(); previewFile = null
            scope.launch {
                try { PocketVoiceLocal.removeModel(context); message = "Modelo local removido." }
                catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = e.message ?: "Falha ao remover modelo." }
                finally { localInstalled = PocketVoiceLocal.installed(context); modelLabel = PocketVoiceLocal.modelLabel(context); working = false }
            }
        }) { Text("Remover") } },
        dismissButton = { TextButton(onClick = { confirmRemoveModel = false }) { Text("Cancelar") } })
    if (confirmDownload) AlertDialog(onDismissRequest = { confirmDownload = false },
        title = { Text("Instalar modelo de teste em inglês?") },
        text = { Text("Download gratuito de aproximadamente 198 MB. Use Wi-Fi. Substitui o modelo local somente após a instalação completa. Nenhuma voz ou texto é enviado; depois funciona offline. Português ainda não validado.") },
        confirmButton = { TextButton(onClick = {
            confirmDownload = false
            working = true
            preview.clear(); previewFile = null
            message = "Preparando download…"
            downloadJob = scope.launch {
                try {
                    PocketVoiceLocal.downloadOfficial(context) { status -> withContext(Dispatchers.Main) { message = status } }
                    message = "Modelo inglês instalado. Faça o teste offline."
                } catch (e: CancellationException) { message = "Download cancelado."; throw e }
                catch (e: Exception) { message = e.message ?: "Falha ao baixar modelo." }
                finally {
                    localInstalled = PocketVoiceLocal.installed(context)
                    modelLabel = PocketVoiceLocal.modelLabel(context)
                    working = false; downloadJob = null
                }
            }
        }) { Text("Baixar") } },
        dismissButton = { TextButton(onClick = { confirmDownload = false }) { Text("Cancelar") } })
    Dialog(onDismissRequest = { if (!working) onClose() }) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().heightIn(max = 660.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Biblioteca de vozes clonadas", style = MaterialTheme.typography.titleMedium)
                Text("Pocket TTS offline (experimental) ou motores de servidor · Referências privadas reutilizáveis.",
                    style = MaterialTheme.typography.bodySmall)
                HorizontalDivider()
                var showPortuguese by remember { mutableStateOf(false) }
                OutlinedButton(onClick = { showPortuguese = !showPortuguese }, enabled = !working) {
                    Text(if (showPortuguese) "Recolher central offline" else "Central de modelos offline · Português")
                }
                if (showPortuguese) {
                    PocketPortuguesePanel(onBusy = { working = it }, enabled = !working)
                    HorizontalDivider()
                }
                Text("1. Criar referência", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = voiceName, onValueChange = { voiceName = it.take(60) },
                    label = { Text("Nome do personagem / voz") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), enabled = !working)
                FilterChip(selected = engine == VoiceClonePolicy.POCKET,
                    onClick = { engine = VoiceClonePolicy.POCKET },
                    label = { Text("Pocket TTS · offline") }, enabled = !working && PocketVoiceLocal.supported())
                if (engine == VoiceClonePolicy.POCKET || active?.engine == VoiceClonePolicy.POCKET) {
                    Text(modelLabel, style = MaterialTheme.typography.bodySmall)
                    Text("Baixe o modelo inglês para testar o motor ou importe um pacote Sherpa compatível. Português ainda não validado.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { confirmDownload = true }, enabled = !working && PocketVoiceLocal.supported()) {
                        Text("Baixar modelo inglês (~198 MB)")
                    }
                    if (localInstalled) TextButton(onClick = { confirmRemoveModel = true }, enabled = !working) { Text("Remover modelo Sherpa") }
                    if (downloadJob != null) TextButton(onClick = { downloadJob?.cancel() }) { Text("Cancelar download") }
                    OutlinedButton(onClick = { modelPicker.launch(null) }, enabled = !working && PocketVoiceLocal.supported()) { Text("Importar pasta do modelo") }
                    TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PocketVoiceLocal.MODEL_PAGE))) }
                            .onFailure { message = "Abra ${PocketVoiceLocal.MODEL_PAGE} no navegador." }
                    }, enabled = !working) { Text("Modelo oficial e instruções") }
                    if (!PocketVoiceLocal.supported()) Text("Requer APK e processo de 64 bits.")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = engine == VoiceClonePolicy.CHATTERBOX,
                        onClick = { engine = VoiceClonePolicy.CHATTERBOX },
                        label = { Text("Chatterbox V3") }, enabled = !working)
                    FilterChip(selected = engine == VoiceClonePolicy.COQUI,
                        onClick = { engine = VoiceClonePolicy.COQUI },
                        label = { Text("Coqui XTTS-v2") }, enabled = !working)
                }
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it }, enabled = !working)
                    Text("Tenho autorização para clonar e usar esta voz.",
                        style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(onClick = { referencePicker() },
                    enabled = !working && consent && voiceName.isNotBlank()) {
                    Text("Importar WAV de 3 a 30 segundos")
                }
                HorizontalDivider()
                Text("2. Escolher voz salva", fontWeight = FontWeight.SemiBold)
                if (profiles.isEmpty()) Text("Nenhuma voz cadastrada.")
                profiles.forEach { profile ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()) {
                        RadioButton(selected = selectedId == profile.id,
                            onClick = { selectedId = profile.id }, enabled = !working)
                        Column(Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.bodyMedium)
                            Text(VoiceClonePolicy.label(profile.engine),
                                style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = { deleteTarget = profile }, enabled = !working) { Text("Excluir") }
                    }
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
                Text(if (local) "3. Gerar fala offline" else "3. Gerar fala no servidor", fontWeight = FontWeight.SemiBold)
                if (local) Text("O texto e a referência permanecem no aparelho. Use WAV PCM 16 bits; até 400 caracteres por fala.", style = MaterialTheme.typography.bodySmall)
                if (local) {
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
                    }, enabled = !working && localInstalled && PocketVoiceLocal.supported() && testText.isNotBlank()) {
                        Text("Gerar teste offline")
                    }
                    if (previewFile != null) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { runCatching { preview.play() }.onFailure { message = it.message ?: "Falha na reprodução." } }, enabled = !working) { Text("Ouvir teste") }
                        TextButton(onClick = { preview.stop() }) { Text("Parar") }
                        TextButton(onClick = { preview.clear(); previewFile = null }, enabled = !working) { Text("Apagar") }
                    }
                } else {
                Text("Configuração do servidor", fontWeight = FontWeight.SemiBold)
                Text("Serviço Python externo, HTTPS com certificado válido. O áudio de referência e o texto serão enviados somente ao servidor configurado após confirmar.",
                    style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = origin, onValueChange = { origin = it.take(200) },
                    label = { Text("Servidor HTTPS (ex.: https://voz.exemplo.com)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !working)
                OutlinedTextField(value = token, onValueChange = { token = it.take(256) },
                    label = { Text("Token do servidor (somente nesta sessão)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !working,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
                }
                Button(onClick = {
                    preview.stop()
                    val profile = active ?: return@Button
                    val currentCue = cue ?: return@Button
                    working = true
                    message = "Gerando. A chamada não será repetida automaticamente em caso de erro."
                    scope.launch {
                        var output: java.io.File? = null
                        try {
                            val generated = if (profile.engine == VoiceClonePolicy.POCKET) {
                                PocketVoiceLocal.synthesize(context, profile, currentCue.text)
                            } else {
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
                            val revised = current.copy(
                                originalVoiceCues = current.originalVoiceCues - currentCue.id,
                    clips = GeneratedVoiceMix.lowerOriginal(current.clips, audio.startMs, audio.durationMs),
                                audioTracks = current.audioTracks.filterNot {
                                    it.kind == VoiceIaPolicy.KIND && it.subtitleId == currentCue.id
                                } + audio)
                            if (!onSave(revised)) throw IllegalStateException("Falha ao salvar a faixa no projeto.")
                            output = null // Arquivo agora pertence ao projeto; não apagar.
                            message = "WAV inserido. O áudio original dos clipes com esta voz fica em até 10%."
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) {
                            message = (e.message ?: "Falha ao gerar a voz.") +
                                " Nenhuma repetição automática foi feita."
                        } finally { withContext(Dispatchers.IO) { output?.delete() }; working = false }
                    }
                }, enabled = !working && active != null && cue != null && (if (local) localInstalled && PocketVoiceLocal.supported() else origin.isNotBlank() && token.isNotBlank())) {
                    Text(if (working) "Gerando…" else "Gerar e inserir esta fala")
                }
                if (working) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary)
                Text("A voz clonada é uma aproximação. Coqui XTTS-v2 tem licença de modelo com restrições comerciais; verifique o uso antes de monetizar.",
                    style = MaterialTheme.typography.labelSmall)
                TextButton(onClick = onClose, enabled = !working) { Text("Fechar") }
            }
        }
    }
    deleteTarget?.let { profile ->
        AlertDialog(onDismissRequest = { deleteTarget = null },
            title = { Text("Excluir referência ${profile.name}?") },
            text = { Text("Projetos que usam esta voz perderão a referência para novas falas. Os WAVs já gerados permanecem.") },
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
