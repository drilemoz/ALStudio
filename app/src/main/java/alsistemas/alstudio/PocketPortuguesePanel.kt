package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

/** Separate diagnostic for the multilingual companion, with explicit registration into the ALStudio library. */
@Composable
internal fun PocketPortuguesePanel(onBusy: (Boolean) -> Unit, enabled: Boolean,
    onRegister: (String, String) -> Unit, showModels: Boolean = true) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preview = remember { PocketVoicePreview() }
    var voices by remember { mutableStateOf(emptyList<String>()) }
    var selected by remember { mutableStateOf<String?>(null) }
    var text by remember { mutableStateOf("Olá, este é um teste em português brasileiro.") }
    var status by remember { mutableStateOf("") }
    var hasPreview by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var label by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }
    DisposableEffect(preview) { onDispose { preview.close() } }
    if (showModels) {
        PocketCompanionPanel(onBusy = onBusy, enabled = enabled)
        HorizontalDivider()
    }
    Text("Pocket TTS português · motor auxiliar experimental", style = MaterialTheme.typography.titleSmall)
    Text("Instale o motor auxiliar oficial, importe o pacote português e cadastre nele um WAV autorizado. Defina-o como motor TTS preferencial do Android. Depois desligue todas as conexões e ative o modo avião. Nenhum texto é enviado pelo ALStudio à internet; o texto é entregue ao motor auxiliar instalado.", style = MaterialTheme.typography.bodySmall)
    TextButton(onClick = {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PocketPortugueseBridge.RELEASES))) }
            .onFailure { status = "Abra o site do Pocket TTS Android Engine no navegador." }
    }, enabled = enabled) { Text("Motor e pacotes de idioma") }
    OutlinedButton(onClick = {
        runCatching { context.startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            .onFailure { status = "Abra Configurações Android > Texto para fala." }
    }, enabled = enabled) { Text("Configurar motor TTS") }
    OutlinedButton(onClick = {
        onBusy(true); preview.clear(); hasPreview = false; voices = emptyList(); selected = null; consent = false
        job = scope.launch {
            try {
                voices = PocketPortugueseBridge.voices(context)
                status = if (voices.isEmpty()) "Nenhuma voz portuguesa local encontrada. Importe o pacote no motor auxiliar." else "Escolha uma voz portuguesa cadastrada no motor."
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { status = e.message ?: "Motor auxiliar indisponível." }
            finally { onBusy(false); job = null }
        }
    }, enabled = enabled) { Text("Buscar vozes em português") }
    voices.forEach { voice ->
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            RadioButton(selected = voice == selected, onClick = { selected = voice; consent = false; preview.clear(); hasPreview = false }, enabled = enabled)
            Text(voice, style = MaterialTheme.typography.bodySmall)
        }
    }
    if (voices.isNotEmpty()) {
        OutlinedTextField(value = text, onValueChange = { text = it.take(400) }, label = { Text("Texto de teste PT") }, modifier = Modifier.fillMaxWidth(), enabled = enabled)
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = consent, onCheckedChange = { consent = it }, enabled = enabled)
            Text("Tenho autorização para usar a voz selecionada.", style = MaterialTheme.typography.bodySmall)
        }
        OutlinedTextField(value = label, onValueChange = { label = it.take(60) },
            label = { Text("Nome da voz na biblioteca") }, modifier = Modifier.fillMaxWidth(),
            enabled = enabled, singleLine = true)
        OutlinedButton(onClick = {
            val voice = selected ?: return@OutlinedButton
            onRegister(label.trim(), voice)
        }, enabled = enabled && consent && selected != null && label.isNotBlank()) {
            Text("Salvar voz PT na biblioteca")
        }
        OutlinedButton(onClick = {
            val voice = selected ?: return@OutlinedButton
            val input = text.trim()
            preview.clear(); hasPreview = false; onBusy(true); status = "Gerando teste local…"
            job = scope.launch {
                var file: java.io.File? = null
                try {
                    val start = android.os.SystemClock.elapsedRealtime()
                    val generated = PocketPortugueseBridge.synthesize(context, voice, input)
                    file = generated; preview.setFile(generated); file = null; hasPreview = true
                    status = "Teste gerado em %.1f s. Confira pronúncia e timbre.".format((android.os.SystemClock.elapsedRealtime() - start) / 1000.0)
                } catch (e: CancellationException) { status = "Teste cancelado."; throw e }
                catch (e: Exception) { status = e.message ?: "Falha na geração." }
                finally { file?.delete(); onBusy(false); job = null }
            }
        }, enabled = enabled && consent && selected != null && text.isNotBlank()) { Text("Gerar teste em português") }
    }
    if (job != null) TextButton(onClick = { job?.cancel() }) { Text("Cancelar teste PT") }
    if (hasPreview) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(onClick = { runCatching { preview.play() }.onFailure { status = it.message ?: "Falha ao reproduzir." } }, enabled = enabled) { Text("Ouvir PT") }
        TextButton(onClick = { preview.stop() }) { Text("Parar") }
        TextButton(onClick = { preview.clear(); hasPreview = false }, enabled = enabled) { Text("Apagar") }
    }
    if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
    Text("O teste não altera a timeline. Salve a voz na biblioteca e selecione uma legenda para gerar a fala definitiva. Português ainda experimental.", style = MaterialTheme.typography.labelSmall)
}
