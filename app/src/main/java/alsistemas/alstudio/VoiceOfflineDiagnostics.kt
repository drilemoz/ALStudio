package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Read-only local checks. A successful scan is not a successful neural synthesis. */
@Composable
internal fun VoiceOfflineDiagnostics(profiles: List<VoiceCloneProfile>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val download by VoiceModelDownloads.state.collectAsState()
    var revision by remember { mutableIntStateOf(0) }
    var scan by remember { mutableStateOf<List<String>?>(null) }
    var message by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }
    val snapshot = remember(revision, download.active) {
        listOf(
            "Android 64 bits" to if (PocketVoiceLocal.supported()) "Compatível" else "Incompatível com Sherpa",
            "Motor auxiliar PT" to if (PocketCompanionDownloads.installed(context)) "Assinatura reconhecida" else "Ausente ou assinatura não reconhecida",
            "Pacote português" to if (PocketCompanionDownloads.bytes(context, PocketCompanionDownloads.Asset.PT) > 0) "Arquivo no cache · importação não confirmada" else "Sem ZIP no cache · pode estar importado no auxiliar",
            "Modelo Sherpa" to PocketVoiceLocal.modelLabel(context),
            "Memória" to if (runCatching { PocketVoiceLocal.requireMemory(context) }.isSuccess) "Sem alerta de memória baixa" else "Memória baixa ou verificação indisponível"
        )
    }
    Text("Diagnóstico local", style = MaterialTheme.typography.titleMedium)
    Text("Nenhum áudio é gerado ou enviado nesta tela. Faça a síntese no laboratório para confirmar o funcionamento.", style = MaterialTheme.typography.bodySmall)
    snapshot.forEach { (label, value) ->
        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.bodySmall)
        }
    }
    Text("Biblioteca: ${profiles.count { it.engine == VoiceClonePolicy.POCKET_PT }} PT · ${profiles.count { it.engine == VoiceClonePolicy.POCKET }} Sherpa", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { revision++; scan = null; message = "" }, enabled = job == null, modifier = Modifier.fillMaxWidth()) { Text("Atualizar verificações") }
    HorizontalDivider()
    Text("Detectar vozes portuguesas", style = MaterialTheme.typography.titleSmall)
    Text("Ative o modo avião, desligue o Wi-Fi e selecione Pocket TTS como motor preferencial do Android.", style = MaterialTheme.typography.bodySmall)
    Button(onClick = {
        scan = null
        message = "Verificando motor local…"
        val task = scope.launch(start = CoroutineStart.LAZY) {
            try {
                scan = PocketPortugueseBridge.voices(context)
                message = if (scan.isNullOrEmpty()) "Nenhuma voz PT local detectada. Confira a importação e o cadastro no auxiliar." else "Vozes detectadas; síntese ainda não testada."
            } catch (e: CancellationException) { message = "Verificação cancelada."; throw e }
            catch (e: Exception) { message = e.message ?: "Não foi possível verificar o motor." }
            finally { job = null }
        }
        job = task
        task.start()
    }, enabled = job == null && !download.active, modifier = Modifier.fillMaxWidth()) { Text("Buscar vozes PT offline") }
    if (job != null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        TextButton(onClick = { job?.cancel() }) { Text("Cancelar verificação") }
    }
    if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
    scan?.let { voices ->
        Text("${voices.size} vozes locais detectadas", style = MaterialTheme.typography.labelLarge)
        val available = voices.toSet()
        val registered = profiles.filter { it.engine == VoiceClonePolicy.POCKET_PT }
        Text("${registered.count { it.companionVoice?.let(available::contains) == true }} de ${registered.size} perfis PT ainda disponíveis no motor.", style = MaterialTheme.typography.bodySmall)
    }
}
