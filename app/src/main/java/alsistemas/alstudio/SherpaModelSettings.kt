package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.*

/** Shared model settings for standalone and editor; no project or voice data. */
@Composable
internal fun SherpaModelSettings(enabled: Boolean, onBusy: (Boolean) -> Unit, onChanged: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val download by VoiceModelDownloads.state.collectAsState()
    var working by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var localInstalled by remember { mutableStateOf(PocketVoiceLocal.installed(context)) }
    var modelLabel by remember { mutableStateOf(PocketVoiceLocal.modelLabel(context)) }
    fun busy(value: Boolean) { working = value; onBusy(value); if (!value) onChanged() }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    val available = enabled && !working && !download.active
    LaunchedEffect(download.active) {
        if (!download.active) {
            localInstalled = PocketVoiceLocal.installed(context)
            modelLabel = PocketVoiceLocal.modelLabel(context)
            onChanged()
        }
    }
    var confirmDownload by remember { mutableStateOf(false) }
    var confirmRemoveModel by remember { mutableStateOf(false) }
    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null && available && !VoiceModelDownloads.state.value.active) {
            busy(true)
            message = "Importando modelo local…"
            downloadJob = scope.launch {
            try {
                PocketVoiceLocal.install(context, uri)
                message = "Arquivos do modelo instalados. Compatibilidade será testada na geração."
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = e.message ?: "Falha ao importar modelo." }
            finally { localInstalled = PocketVoiceLocal.installed(context); modelLabel = PocketVoiceLocal.modelLabel(context); busy(false); downloadJob = null }
            }
        }
    }
    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && available && !VoiceModelDownloads.state.value.active) {
            busy(true)
            message = "Verificando ZIP do modelo Sherpa…"
            downloadJob = scope.launch {
                try {
                    PocketVoiceLocal.installZip(context, uri)
                    message = "ZIP instalado. Idioma e compatibilidade neural ainda precisam de teste."
                } catch (e: CancellationException) { message = "Importação cancelada."; throw e }
                catch (e: Exception) { message = e.message ?: "ZIP incompatível ou inválido." }
                finally {
                    localInstalled = PocketVoiceLocal.installed(context)
                    modelLabel = PocketVoiceLocal.modelLabel(context)
                    busy(false); downloadJob = null
                }
            }
        }
    }
    if (confirmRemoveModel) AlertDialog(onDismissRequest = { confirmRemoveModel = false },
        title = { Text("Remover modelo Sherpa?") },
        text = { Text("Libera os pesos do modelo local. Mantém as referências e falas existentes; será necessário baixar ou importar um modelo para novas gerações.") },
        confirmButton = { TextButton(onClick = {
            confirmRemoveModel = false; busy(true)
            scope.launch {
                try { PocketVoiceLocal.removeModel(context); message = "Modelo local removido." }
                catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = e.message ?: "Falha ao remover modelo." }
                finally { localInstalled = PocketVoiceLocal.installed(context); modelLabel = PocketVoiceLocal.modelLabel(context); busy(false) }
            }
        }) { Text("Remover") } },
        dismissButton = { TextButton(onClick = { confirmRemoveModel = false }) { Text("Cancelar") } })
    if (confirmDownload) AlertDialog(onDismissRequest = { confirmDownload = false },
        title = { Text("Instalar modelo de teste em inglês?") },
        text = { Text("Download gratuito de aproximadamente 198 MB. Use Wi-Fi. Substitui o modelo local somente após a instalação completa. Nenhuma voz ou texto é enviado; depois funciona offline. Português ainda não validado.") },
        confirmButton = { TextButton(onClick = {
            confirmDownload = false
            message = ""
            VoiceModelDownloads.start(context, VoiceModelDownloads.Model.EN)
        }) { Text("Baixar") } },
        dismissButton = { TextButton(onClick = { confirmDownload = false }) { Text("Cancelar") } })
    Text(modelLabel, style = MaterialTheme.typography.bodySmall)
    Text("Baixe o modelo inglês para testar o motor ou importe um pacote Sherpa compatível. Português ainda não validado.", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { confirmDownload = true }, enabled = available && PocketVoiceLocal.supported()) {
        Text("Baixar modelo inglês (~198 MB)")
    }
    if (localInstalled) TextButton(onClick = { confirmRemoveModel = true }, enabled = available) { Text("Remover modelo Sherpa") }
    if (downloadJob != null) TextButton(onClick = { downloadJob?.cancel() }) { Text("Cancelar operação") }
    OutlinedButton(onClick = { modelPicker.launch(null) }, enabled = available && PocketVoiceLocal.supported()) { Text("Importar pasta do modelo") }
    OutlinedButton(onClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) }, enabled = available && PocketVoiceLocal.supported()) { Text("Importar ZIP Sherpa") }
    Text("ZIP do motor auxiliar português não é um modelo Sherpa. Importar não certifica a geração. Teste o áudio e confira idioma e timbre antes de usar.", style = MaterialTheme.typography.bodySmall)
    TextButton(onClick = {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PocketVoiceLocal.MODEL_PAGE))) }
            .onFailure { message = "Abra ${PocketVoiceLocal.MODEL_PAGE} no navegador." }
    }, enabled = available) { Text("Modelo oficial e instruções") }
    if (!PocketVoiceLocal.supported()) Text("Requer APK e processo de 64 bits.")
    VoiceDownloadStatus(showFinished = true)
    if (working) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
}
