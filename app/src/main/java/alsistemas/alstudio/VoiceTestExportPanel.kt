package alsistemas.alstudio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private data class TestExportSource(val file: File, val reference: Boolean) {
    val maxBytes get() = if (reference) VoiceClonePolicy.MAX_REFERENCE else VoiceClonePolicy.MAX_OUTPUT
    fun suggestedName() = "ALStudio-${if (reference) "referencia" else "teste-voz"}-${UUID.randomUUID().toString().take(8)}.wav"
}

/** Explicit SAF export, independent of the temporary player and of the project timeline. */
@Composable
internal fun VoiceTestExportPanel(clone: File?, original: File?, authorized: Boolean,
    enabled: Boolean, onBusy: (Boolean) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<TestExportSource?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    var status by remember(clone, original) { mutableStateOf("") }
    val sources = listOfNotNull(clone?.let { TestExportSource(it, false) }, original?.let { TestExportSource(it, true) })
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
        val source = pending
        pending = null
        if (uri == null || source == null || !authorized || source !in sources || uri.scheme != "content") {
            status = if (uri == null) "Exportação cancelada. Áudios preservados." else "Exportação indisponível. Confira o destino selecionado."
            onBusy(false)
        } else {
            status = "Salvando WAV…"
            job = scope.launch {
                try {
                    val bytes = withContext(Dispatchers.IO) {
                        VoiceTestWavCopy.copy(source.file, source.maxBytes, { ensureActive() }) {
                            context.contentResolver.openOutputStream(uri, "wt") ?: error("Destino indisponível.")
                        }
                    }
                    status = "WAV salvo · ${bytes / 1024} KiB."
                } catch (e: CancellationException) {
                    status = "Exportação cancelada. Confira e remova eventual arquivo parcial."; throw e
                } catch (e: Exception) {
                    status = "Falha ao salvar WAV. Confira e remova eventual arquivo parcial."
                } finally { job = null; onBusy(false) }
            }
        }
    }
    if (sources.isNotEmpty()) {
        Text("Exportar teste", style = MaterialTheme.typography.titleSmall)
        Text("Salve uma cópia autorizada. Escolha uma pasta local; provedores de nuvem podem sincronizar o arquivo.", style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sources.forEach { source ->
                OutlinedButton(onClick = {
                    if (pending != null || job != null || !authorized || !enabled) return@OutlinedButton
                    pending = source; onBusy(true)
                    try { launcher.launch(source.suggestedName()) }
                    catch (_: Exception) { pending = null; onBusy(false); status = "Não foi possível abrir o seletor de arquivos." }
                }, enabled = enabled && authorized && pending == null && job == null, modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) {
                    Text(if (source.reference) "Salvar referência" else "Salvar teste WAV")
                }
            }
        }
        if (job != null) TextButton(onClick = { job?.cancel() }) { Text("Cancelar exportação") }
        if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
    }
}
