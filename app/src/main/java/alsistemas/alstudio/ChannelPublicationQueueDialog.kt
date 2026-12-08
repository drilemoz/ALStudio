package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable internal fun ChannelPublicationQueueDialog(account: String, channel: String, title: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { ChannelPublicationQueue(context) }
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf(emptyList<QueuedChannelDraft>()) }
    var selected by remember { mutableStateOf<QueuedChannelDraft?>(null) }
    var creating by remember { mutableStateOf(false) }
    var remove by remember { mutableStateOf<QueuedChannelDraft?>(null) }
    var revision by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(account, channel, revision) {
        busy = true; error = null
        try { rows = withContext(Dispatchers.IO) { store.load(account, channel) } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível ler a fila."; rows = emptyList() }
        finally { busy = false }
    }
    val item = selected
    if (creating || item != null) {
        key(item?.id) {
            YouTubeUploadAuthorizationDialog(channel, title, true, queueAccount = account, queuedDraft = item,
                onDismiss = { creating = false; selected = null; revision++ })
        }
    } else StatsCompactDialog("Fila de publicações", onDismiss, busy, help = {
        Text("Rascunhos locais por conta. Selecione novamente o arquivo e revise a autorização para enviar. O horário é de publicação no YouTube, não de início do upload. Não há envio em segundo plano nem repetição automática.")
    }) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Button(onClick = { creating = true }, enabled = !busy && error == null, modifier = Modifier.fillMaxWidth()) { Text("Novo rascunho") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (!busy && rows.isEmpty() && error == null) Text("Nenhum rascunho salvo.")
        rows.forEach { row ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp)) {
                    Text(row.draft.title, style = MaterialTheme.typography.titleSmall)
                    Text(when (row.state) { "pending" -> "Aguardando envio"; "accepted" -> "Envio aceito • confira no Studio"; else -> "Resultado não confirmado • confira no Studio" }, style = MaterialTheme.typography.labelSmall)
                    row.draft.publishAt?.let { Text("Horário solicitado: ${ChannelScheduleRules.label(it, java.time.ZoneId.systemDefault())}", style = MaterialTheme.typography.labelSmall) }
                    if (row.fileHint.isNotBlank()) Text("Arquivo: ${row.fileHint}", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (row.state == "pending") TextButton(onClick = { selected = row }, enabled = !busy) { Text("Revisar") }
                        TextButton(onClick = { remove = row }, enabled = !busy) { Text("Remover") }
                    }
                }
            }
        }
    }
    remove?.let { row -> AlertDialog(onDismissRequest = { remove = null }, title = { Text("Remover rascunho?") }, text = { Text("Remove apenas o registro local. Não cancela nem altera um vídeo no YouTube.") },
        confirmButton = { TextButton(onClick = { remove = null; busy = true; scope.launch {
            try { withContext(Dispatchers.IO) { store.remove(account, channel, row.id) }; revision++ }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { error = "Não foi possível remover o rascunho."; busy = false }
        } }) { Text("Remover") } }, dismissButton = { TextButton(onClick = { remove = null }) { Text("Cancelar") } }) }
}
