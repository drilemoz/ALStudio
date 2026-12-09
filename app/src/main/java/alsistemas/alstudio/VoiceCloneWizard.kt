package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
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
    val preview = remember { PocketVoicePreview() }
    DisposableEffect(preview) { onDispose { preview.close() } }
    val pt = engine == VoiceClonePolicy.POCKET_PT
    val local = engine == VoiceClonePolicy.POCKET
    val idle = job == null
    val referencePicker = rememberDeviceAudioPicker(wavOnly = true) { uri ->
        if (uri != null && step == 1 && !pt && idle) { reference = uri; consent = false; status = "WAV selecionado." }
    }
    fun choose(value: String) {
        if (engine != value) { engine = value; reference = null; selected = null; voices = emptyList(); consent = false; status = "" }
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
            if (pt) Text("O português usa um aplicativo auxiliar. Baixe o pacote nos ajustes, importe-o e cadastre a referência nele.", style = MaterialTheme.typography.bodySmall)
            if (local && !PocketVoiceLocal.installed(context)) Text("Instale o modelo antes de gerar o teste.", style = MaterialTheme.typography.bodySmall)
            if (pt || local) OutlinedButton(onClick = { onModels(if (pt) "models" else "sherpa") }, enabled = idle) { Text("Preparar modelo nos ajustes") }
            if (VoiceClonePolicy.remoteEngine(engine)) Text("O cadastro é local; a geração no servidor é opcional e exige configuração no editor.", style = MaterialTheme.typography.bodySmall)
        }
        1 -> {
            if (pt) {
                Text("No motor auxiliar, importe o pacote português e cadastre um WAV autorizado. Selecione o motor TTS do Android, ative o modo avião e desligue o Wi-Fi.")
                OutlinedButton(onClick = { onModels("models") }, enabled = idle) { Text("Abrir preparação do motor") }
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
                        .onFailure { status = "Abra Ajustes Android > Texto para fala." }
                }, enabled = idle) { Text("Configurar motor TTS") }
                Button(onClick = {
                    selected = null; consent = false; voices = emptyList(); status = "Buscando vozes…"; onBusy(true)
                    job = scope.launch {
                        try {
                            voices = PocketPortugueseBridge.voices(context)
                            status = if (voices.isEmpty()) "Nenhuma voz PT disponível. Confira o motor auxiliar." else "Selecione a voz cadastrada."
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) { status = e.message ?: "Motor indisponível." }
                        finally { job = null; onBusy(false) }
                    }
                }, enabled = idle && !download.active) { Text("Buscar vozes em português") }
                voices.forEach { voice ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected == voice, onClick = { selected = voice; consent = false }, enabled = idle)
                        Text(voice, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                Text("Importe um WAV de 3 a 30 segundos, com fala limpa e sem música.")
                OutlinedButton(onClick = { referencePicker() }, enabled = idle) { Text(if (reference == null) "Importar WAV" else "Trocar WAV selecionado") }
                if (reference != null) Text("Referência selecionada; será validada ao salvar.", style = MaterialTheme.typography.bodySmall)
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
                OutlinedTextField(text, { text = it.take(400); preview.clear(); hasPreview = false }, label = { Text("Texto de teste") }, modifier = Modifier.fillMaxWidth(), enabled = idle, maxLines = 4)
                val ready = !download.active && (pt || (PocketVoiceLocal.supported() && PocketVoiceLocal.installed(context)))
                if (!ready) Text("Aguarde o download ou instale o modelo nos ajustes.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    val profile = saved ?: return@Button
                    val input = text.trim()
                    preview.clear(); hasPreview = false; status = "Gerando teste offline…"; onBusy(true)
                    job = scope.launch {
                        var output: java.io.File? = null
                        try {
                            val start = android.os.SystemClock.elapsedRealtime()
                            val generated = if (pt) PocketPortugueseBridge.synthesize(context, requireNotNull(profile.companionVoice), input)
                                else PocketVoiceLocal.synthesize(context, profile, input)
                            output = generated
                            val info = withContext(Dispatchers.IO) { PocketOutputWav.inspect(generated, VoiceClonePolicy.MAX_OUTPUT) }
                            preview.setFile(generated); output = null; hasPreview = true
                            status = "Geração: %.1f s · Áudio: %.1f s".format((android.os.SystemClock.elapsedRealtime() - start) / 1000.0, info.seconds)
                        } catch (e: CancellationException) { status = "Teste cancelado. Voz preservada."; throw e }
                        catch (e: Exception) { status = e.message ?: "Falha no teste." }
                        finally { output?.delete(); job = null; onBusy(false) }
                    }
                }, enabled = idle && ready && consent && text.isNotBlank()) { Text("Gerar teste offline") }
                if (hasPreview) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { runCatching { preview.play() }.onFailure { status = it.message ?: "Falha ao ouvir." } }) { Text("Ouvir") }
                    TextButton(onClick = { preview.stop() }) { Text("Parar") }
                }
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
