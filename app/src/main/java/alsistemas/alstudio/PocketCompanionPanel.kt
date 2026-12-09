package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun PocketCompanionPanel(onBusy: (Boolean) -> Unit, enabled: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val download by VoiceModelDownloads.state.collectAsState()
    val apk = PocketCompanionDownloads.Asset.APK
    val pt = PocketCompanionDownloads.Asset.PT
    var job by remember { mutableStateOf<Job?>(null) }
    val available = enabled && !download.active && job == null
    var installed by remember { mutableStateOf(PocketCompanionDownloads.installed(context)) }
    var apkSize by remember { mutableStateOf(PocketCompanionDownloads.bytes(context, apk)) }
    var ptSize by remember { mutableStateOf(PocketCompanionDownloads.bytes(context, pt)) }
    var status by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<PocketCompanionDownloads.Asset?>(null) }
    var delete by remember { mutableStateOf<PocketCompanionDownloads.Asset?>(null) }
    fun refresh() {
        apkSize = PocketCompanionDownloads.bytes(context, apk)
        ptSize = PocketCompanionDownloads.bytes(context, pt)
        installed = PocketCompanionDownloads.installed(context)
    }
    LaunchedEffect(download.active) { if (!download.active) refresh() }
    fun runTask(action: suspend () -> Unit) {
        if (job != null || VoiceModelDownloads.state.value.active) return
        onBusy(true)
        job = scope.launch {
            try { action() }
            catch (e: CancellationException) { status = "Operação cancelada."; throw e }
            catch (e: Exception) { status = e.message ?: "Falha na operação." }
            finally { refresh(); onBusy(false); job = null }
        }
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) runTask {
            status = "Salvando pacote português…"
            PocketCompanionDownloads.exportPortuguese(context, uri)
            status = "ZIP salvo. Abra o motor auxiliar e importe esse arquivo."
        }
    }
    pending?.let { asset ->
        AlertDialog(onDismissRequest = { pending = null }, title = { Text("Baixar arquivo verificado?") },
            text = { Text(if (asset == apk) "Motor auxiliar 0.5.7 · 23,6 MB. Projeto comunitário independente, ARM64. A instalação exige confirmação do Android." else "Português FP32 · 198 MB. Use Wi-Fi e reserve espaço também para a importação no motor auxiliar. Consulte a licença do modelo.") },
            confirmButton = { TextButton(onClick = {
                pending = null
                status = ""
                VoiceModelDownloads.start(context, if (asset == apk) VoiceModelDownloads.Model.ENGINE else VoiceModelDownloads.Model.PT)
            }) { Text("Baixar") } }, dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
    }
    delete?.let { asset ->
        AlertDialog(onDismissRequest = { delete = null }, title = { Text("Apagar download?") },
            text = { Text("Libera a cópia temporária do ALStudio. Não apaga modelos ou vozes já importados no motor auxiliar.") },
            confirmButton = { TextButton(onClick = { delete = null; runTask { PocketCompanionDownloads.remove(context, asset); status = "Download removido." } }) { Text("Apagar") } },
            dismissButton = { TextButton(onClick = { delete = null }) { Text("Cancelar") } })
    }
    Text("Central de modelos offline", style = MaterialTheme.typography.titleSmall)
    Text("Português · motor auxiliar e pacote separados. Apenas o download precisa de internet.", style = MaterialTheme.typography.bodySmall)
    val supported = PocketCompanionDownloads.supported()
    if (!supported) Text("O APK auxiliar requer Android ARM64 (API 26+).")
    Text(if (installed) "1. Motor auxiliar · assinatura reconhecida" else "1. Motor auxiliar · não encontrado ou assinatura inválida", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { pending = apk }, enabled = available && supported) { Text(if (apkSize > 0) "Baixar APK novamente" else "Baixar motor (23,6 MB)") }
    if (apkSize > 0) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { runTask {
                val intent = PocketCompanionDownloads.installIntent(context)
                context.startActivity(intent)
                status = if (intent.action == android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES) "Autorize esta fonte no Android, volte e toque em Instalar motor novamente." else "Confirme a instalação no Android. Volte e atualize o estado."
            } }, enabled = available && supported) { Text("Instalar motor") }
            TextButton(onClick = { delete = apk }, enabled = available) { Text("Apagar APK") }
        }
    }
    Text("2. Português FP32 · ${if (ptSize > 0) "ZIP baixado" else "não baixado"}", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { pending = pt }, enabled = available && supported) { Text(if (ptSize > 0) "Baixar português novamente" else "Baixar português (198 MB)") }
    if (ptSize > 0) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(onClick = { export.launch(pt.filename) }, enabled = available) { Text("Salvar ZIP para importar") }
        TextButton(onClick = { delete = pt }, enabled = available) { Text("Apagar ZIP") }
    }
    Text("3. No motor auxiliar, importe o ZIP salvo e cadastre uma referência WAV autorizada. Para remover modelos instalados, use o gerenciador do motor auxiliar.", style = MaterialTheme.typography.bodySmall)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(onClick = {
            runCatching { context.startActivity(context.packageManager.getLaunchIntentForPackage(PocketPortugueseBridge.PACKAGE) ?: error("Motor não disponível.")) }
                .onFailure { status = it.message ?: "Não foi possível abrir o motor." }
        }, enabled = available && installed) { Text("Abrir motor") }
        TextButton(onClick = { refresh() }, enabled = available) { Text("Atualizar estado") }
    }
    TextButton(onClick = {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/blob/main/MODEL_LICENSE.md"))) }.onFailure { status = "Não foi possível abrir a licença." }
    }, enabled = available) { Text("Licença e condições dos modelos") }
    VoiceDownloadStatus(showFinished = true)
    if (job != null) TextButton(onClick = { job?.cancel() }) { Text("Cancelar operação") }
    if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
}
