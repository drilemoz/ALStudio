package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class VoiceWizardDraft {
    val recordedFile = mutableStateOf<java.io.File?>(null)
    val handoffConsent = mutableStateOf(false)
    val handoffBaseline = mutableStateOf<List<String>?>(null)
    val handoffName = mutableStateOf<String?>(null)
    fun clearRecording() {
        recordedFile.value?.delete(); recordedFile.value = null
        handoffConsent.value = false; handoffBaseline.value = null; handoffName.value = null
    }
    val step = mutableStateOf(0)
    val engine = mutableStateOf(VoiceClonePolicy.POCKET_PT)
    val reference = mutableStateOf<Uri?>(null)
    val voices = mutableStateOf(emptyList<String>())
    val selected = mutableStateOf<String?>(null)
    val label = mutableStateOf("")
    val consent = mutableStateOf(false)
    val saved = mutableStateOf<VoiceCloneProfile?>(null)
    val text = mutableStateOf("Uai, sô! Este é um teste de voz.")
}

/** One shared flow. No project, paid request or remote synthesis is needed to register a reference. */
@Composable
internal fun VoiceCloneWizard(library: VoiceCloneLibrary, allowServer: Boolean,
    onBusy: (Boolean) -> Unit, onModels: (String) -> Unit,
    onSaved: (VoiceCloneProfile) -> Unit, onFinish: () -> Unit,
    draft: VoiceWizardDraft, onExit: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val download by VoiceModelDownloads.state.collectAsState()
    var step by draft.step
    var engine by draft.engine
    var reference by draft.reference
    var voices by draft.voices
    var selected by draft.selected
    var label by draft.label
    var consent by draft.consent
    var saved by draft.saved
    var text by draft.text
    var status by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }
    var hasPreview by remember { mutableStateOf(false) }
    var cloneInfo by remember { mutableStateOf<PocketOutputWav.Info?>(null) }
    val preview = remember { PocketVoicePreview() }
    DisposableEffect(preview) { onDispose { preview.close() } }
    val pt = engine == VoiceClonePolicy.POCKET_PT
    val local = engine == VoiceClonePolicy.POCKET
    var recordingBusy by remember { mutableStateOf(false) }
    var exportBusy by remember { mutableStateOf(false) }
    var pendingBaseline by remember { mutableStateOf<List<String>?>(null) }
    var pendingName by remember { mutableStateOf<String?>(null) }
    val idle = job == null && !recordingBusy && !exportBusy && pendingName == null
    fun choose(value: String) {
        if (engine != value) { draft.clearRecording(); engine = value; reference = null; selected = null; voices = emptyList(); consent = false; status = "" }
    }
    var handoffConsent by draft.handoffConsent
    var handoffBaseline by draft.handoffBaseline
    var handoffName by draft.handoffName
    val exportForPocket = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
        val file = draft.recordedFile.value
        val before = pendingBaseline
        val suggested = pendingName
        pendingBaseline = null; pendingName = null
        if (uri != null && file != null && before != null && suggested != null && handoffConsent && pt && job == null && !recordingBusy && !exportBusy && step == 1) {
            onBusy(true)
            status = "Salvando referência para o Pocket TTS…"
            job = scope.launch {
                try {
                    val exported = PocketReferenceHandoff.export(context, file, uri, suggested)
                    handoffBaseline = before; handoffName = exported
                    selected = null; consent = false; voices = emptyList()
                    status = "WAV salvo. Importe $exported no Pocket TTS e volte para buscar vozes."
                    runCatching { PocketPortugueseBridge.openRegistration(context) }
                        .onFailure { status = "WAV salvo: $exported. Abra o motor manualmente. ${it.message.orEmpty()}" }
                } catch (e: CancellationException) { status = "Exportação cancelada. Confira o arquivo de destino."; throw e }
                catch (e: Exception) { status = e.message ?: "Falha ao exportar a referência." }
                finally { job = null; onBusy(false) }
            }
        } else {
            status = if (uri == null) "Exportação cancelada. Referência preservada." else "Exportação indisponível. Confira o destino."
            onBusy(false)
        }
    }
    val steps = listOf("Motor", "Referência", "Identificação", "Teste")
    Text("Etapa ${step + 1} de ${steps.size} · ${steps[step]}", style = MaterialTheme.typography.titleMedium)
    LinearProgressIndicator(progress = { (step + 1f) / steps.size }, modifier = Modifier.fillMaxWidth())
    when (step) {
        0 -> {
            Text("Escolha como a voz será criada.")
            val choices = buildList {
                add(VoiceClonePolicy.POCKET_PT to "Português · offline (motor auxiliar)")
                add(VoiceClonePolicy.POCKET to "Inglês · offline (modelo local)")
                if (allowServer) {
                    add(VoiceClonePolicy.CHATTERBOX to "Chatterbox · servidor opcional")
                    add(VoiceClonePolicy.COQUI to "Coqui XTTS · servidor opcional")
                }
            }
            choices.forEach { (value, title) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = engine == value, onClick = { choose(value) }, enabled = idle && (value != VoiceClonePolicy.POCKET || PocketVoiceLocal.supported()))
                    Text(title)
                }
            }
            if (pt) Text("O português usa um aplicativo auxiliar. Prepare o modelo nos ajustes. O assistente guia a exportação e o cadastro no motor.", style = MaterialTheme.typography.bodySmall)
            if (local && !PocketVoiceLocal.installed(context)) Text("Instale o modelo antes de gerar o teste.", style = MaterialTheme.typography.bodySmall)
            if (pt || local) OutlinedButton(onClick = { onModels(if (pt) "models" else "sherpa") }, enabled = idle) { Text("Preparar modelo nos ajustes") }
            if (VoiceClonePolicy.remoteEngine(engine)) Text("O cadastro é local; a geração no servidor é opcional e exige configuração no editor.", style = MaterialTheme.typography.bodySmall)
        }
        1 -> {
            VoiceReferenceRecorder(draft, enabled = idle, onBusy = { recordingBusy = it; onBusy(it) }, onRecorded = { file ->
                val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.diagnostics", file)
                draft.clearRecording(); draft.recordedFile.value = file
                if (!pt) { reference = uri; consent = false } else { selected = null; voices = emptyList() }
                consent = false
            })
            HorizontalDivider()
            if (pt) {
                Text("Cadastro guiado · Pocket TTS", style = MaterialTheme.typography.titleSmall)
                Text("Prepare o pacote português, selecione Pocket TTS como motor preferencial e desligue todas as redes. O cadastro direto ainda não está integrado: o motor exige que você escolha o WAV e salve a voz nele.", style = MaterialTheme.typography.bodySmall)
                if (draft.recordedFile.value != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = handoffConsent, onCheckedChange = { handoffConsent = it }, enabled = idle)
                        Text("Autorizo exportar esta referência para cadastro local no Pocket TTS.", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Escolha uma pasta local, como Downloads. A cópia exportada permanece no destino até você apagá-la.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = {
                        onBusy(true); status = "Consultando vozes existentes…"
                        job = scope.launch {
                            try {
                                val before = PocketPortugueseBridge.voices(context)
                                val name = PocketReferenceHandoff.suggestedName()
                                pendingBaseline = before; pendingName = name
                                exportForPocket.launch(name)
                                status = "Escolha onde salvar o WAV localmente."
                            } catch (e: CancellationException) { throw e }
                            catch (e: Exception) { pendingBaseline = null; pendingName = null; status = e.message ?: "Motor indisponível." }
                            finally { job = null; onBusy(pendingName != null) }
                        }
                    }, enabled = idle && handoffConsent && !download.active && pendingName == null) { Text("Salvar WAV e abrir Pocket TTS") }
                }
                handoffName?.let { name ->
                    Text("WAV exportado: $name. No Pocket TTS, importe o WAV e salve com um nome distinto. Depois volte e busque as vozes.", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(onClick = {
                    runCatching { PocketPortugueseBridge.openRegistration(context) }.onFailure { status = it.message ?: "Motor indisponível." }
                }, enabled = idle && !download.active) { Text("Abrir Pocket TTS") }
                var showSetup by remember { mutableStateOf(false) }
                TextButton(onClick = { showSetup = !showSetup }, enabled = idle) {
                    Text(if (showSetup) "Ocultar ajustes do motor" else "Ajustes do motor")
                }
                if (showSetup) {
                    OutlinedButton(onClick = { onModels("models") }, enabled = idle) { Text("Abrir preparação do motor") }
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
                            .onFailure { status = "Abra Ajustes Android > Texto para fala." }
                    }, enabled = idle) { Text("Configurar motor TTS") }
                }
                Button(onClick = {
                    selected = null; consent = false; voices = emptyList(); status = "Buscando vozes…"; onBusy(true)
                    job = scope.launch {
                        try {
                            voices = PocketPortugueseBridge.voices(context)
                            val newIds = PocketHandoffPolicy.newVoices(handoffBaseline, voices)
                            status = when {
                                voices.isEmpty() -> "Nenhuma voz PT disponível. Confira o motor auxiliar."
                                handoffName != null && newIds.isEmpty() -> "Nenhum identificador novo. Confira se salvou a voz. Se substituiu uma existente, selecione-a manualmente."
                                newIds.isNotEmpty() -> "${newIds.size} voz(es) nova(s). Confirme qual corresponde à sua referência."
                                else -> "Selecione a voz cadastrada."
                            }
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) { status = e.message ?: "Motor indisponível." }
                        finally { job = null; onBusy(false) }
                    }
                }, enabled = idle && !download.active) { Text("Buscar vozes em português") }
                val newIds = PocketHandoffPolicy.newVoices(handoffBaseline, voices)
                voices.sortedBy { it !in newIds }.forEach { voice ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected == voice, onClick = { selected = voice; consent = false }, enabled = idle)
                        Text(if (voice in newIds) "Nova · $voice" else voice, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                if (reference != null) Text("Referência WAV pronta; avance para identificar a voz.", style = MaterialTheme.typography.bodySmall)
            }
        }
        2 -> {
            OutlinedTextField(label, { label = it.take(60) }, label = { Text("Nome da voz ou personagem") }, modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = idle)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = consent, onCheckedChange = { consent = it }, enabled = idle)
                Text("Tenho autorização para clonar e utilizar esta voz.")
            }
            Text("Ao salvar, a voz entra na biblioteca compartilhada. Você poderá testar a seguir, sem modificar projetos.", style = MaterialTheme.typography.bodySmall)
        }
        3 -> {
            Text("Voz salva: ${saved?.name.orEmpty()}", style = MaterialTheme.typography.titleSmall)
            if (VoiceClonePolicy.remoteEngine(engine)) Text("Referência cadastrada. A geração de servidor continua no editor; nenhum texto foi enviado.")
            else {
                OutlinedTextField(text, { text = it.take(400); preview.clear(); hasPreview = false; cloneInfo = null }, label = { Text("Texto de teste") }, modifier = Modifier.fillMaxWidth(), enabled = idle, maxLines = 4)
                val ready = !download.active && (pt || (PocketVoiceLocal.supported() && PocketVoiceLocal.installed(context)))
                if (!ready) Text("Aguarde o download ou instale o modelo nos ajustes.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    val profile = saved ?: return@Button
                    val input = text.trim()
                    preview.clear(); hasPreview = false; cloneInfo = null; status = "Gerando teste offline…"; onBusy(true)
                    job = scope.launch {
                        var output: java.io.File? = null
                        try {
                            val start = android.os.SystemClock.elapsedRealtime()
                            val generated = if (pt) PocketPortugueseBridge.synthesize(context, requireNotNull(profile.companionVoice), input)
                                else PocketVoiceLocal.synthesize(context, profile, input)
                            output = generated
                            val info = withContext(Dispatchers.IO) { PocketOutputWav.inspect(generated, VoiceClonePolicy.MAX_OUTPUT) }
                            preview.setFile(generated); output = null; cloneInfo = info; hasPreview = true
                            status = "Geração: %.1f s · Áudio: %.1f s".format((android.os.SystemClock.elapsedRealtime() - start) / 1000.0, info.seconds)
                        } catch (e: CancellationException) { status = "Teste cancelado. Voz preservada."; throw e }
                        catch (e: Exception) { status = e.message ?: "Falha no teste." }
                        finally { output?.delete(); job = null; onBusy(false) }
                    }
                }, enabled = idle && ready && consent && text.isNotBlank()) { Text("Gerar teste offline") }
                val original = if (pt) draft.recordedFile.value else saved?.let { library.reference(it) }
                if (pt && original != null) Text("Confirme se a voz selecionada corresponde à referência. O motor auxiliar não informa esse vínculo ao ALStudio.", style = MaterialTheme.typography.bodySmall)
                VoiceComparisonPanel(original, preview, cloneInfo, hasPreview, enabled = idle && consent)
                if (hasPreview) VoiceTestExportPanel(
                    clone = preview.currentFile(), original = original, authorized = consent,
                    enabled = idle, onBusy = { exportBusy = it; onBusy(it) })
            }
        }
    }
    if (job != null && step != 2) TextButton(onClick = { job?.cancel() }) { Text("Cancelar operação") }
    if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
    HorizontalDivider()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        if (step < 3) OutlinedButton(onClick = {
            if (step == 0) onExit() else { step--; status = "" }
        }, enabled = idle) { Text(if (step == 0) "Sair" else "Voltar") }
        val hasReference = if (pt) selected != null else reference != null
        Button(onClick = {
            when (step) {
                0, 1 -> { step++; status = "" }
                2 -> {
                    if (!consent || !hasReference || label.isBlank()) return@Button
                    val name = label.trim(); val voice = selected; val uri = reference; val chosenEngine = engine
                    onBusy(true); status = "Salvando referência…"
                    job = scope.launch {
                        try {
                            val profile = if (chosenEngine == VoiceClonePolicy.POCKET_PT) {
                                require(voice != null && voice in PocketPortugueseBridge.voices(context)) { "Voz PT indisponível." }
                                withContext(Dispatchers.IO) { library.addCompanion(name, voice) }
                            } else library.add(context, requireNotNull(uri), name, chosenEngine)
                            saved = profile; onSaved(profile); step = 3; status = ""
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) { status = e.message ?: "Falha ao salvar voz." }
                        finally { job = null; onBusy(false) }
                    }
                }
                3 -> onFinish()
            }
        }, enabled = idle && when (step) { 1 -> hasReference; 2 -> hasReference && consent && label.isNotBlank(); else -> true }) {
            Text(when (step) { 2 -> "Salvar voz"; 3 -> "Concluir"; else -> "Avançar" })
        }
    }
}
