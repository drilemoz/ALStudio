package alsistemas.alstudio

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable internal fun ChannelAlertsDialog(target: ChannelSyncTarget, title: String, snapshot: ChannelAlertSnapshot?,
    onChanged: () -> Unit, onQueue: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { ChannelAlertsStore(context) }
    val scope = rememberCoroutineScope()
    var optedIn by remember(target, snapshot?.optedIn) { mutableStateOf(snapshot?.optedIn ?: false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    fun save(value: Boolean) {
        busy = true; message = null
        scope.launch {
            try { withContext(Dispatchers.IO) { store.setEnabled(target, value) }; optedIn = value; onChanged() }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { message = "Não foi possível salvar a preferência." }
            finally { busy = false }
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) save(true) else { busy = false; message = "Permissão não concedida. Alertas continuam disponíveis nesta tela." }
    }
    StatsCompactDialog("Notificações e alertas", onDismiss, busy, help = {
        Text("Alertas locais por conta, sem novas consultas à API. Falhas de coleta podem gerar uma notificação Android por episódio, se ativado. Rascunhos são verificados somente ao abrir Canais; não há lembrete em segundo plano nem envio automático. Envio aceito não garante publicação.")
    }) {
        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Notificações Android", style = MaterialTheme.typography.bodyMedium)
                Text("Falhas de sincronização • opcionais", style = MaterialTheme.typography.labelSmall)
            }
            Switch(checked = optedIn, enabled = !busy && snapshot != null, onCheckedChange = { value ->
                if (value && Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    busy = true
                    try { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }
                    catch (_: Exception) { busy = false; message = "Não foi possível solicitar a permissão." }
                } else save(value)
            })
        }
        if (optedIn && !store.systemAllowed()) Text("Notificações bloqueadas pelo Android. Confira as permissões do aplicativo.", style = MaterialTheme.typography.labelSmall)
        message?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        HorizontalDivider()
        if (snapshot == null) Text("Alertas indisponíveis no momento. Reabra Canais para consultar.", style = MaterialTheme.typography.bodySmall)
        else if (snapshot.count == 0) Text("Nenhum alerta ativo.", style = MaterialTheme.typography.bodyMedium)
        else {
            Text("${snapshot.count} alertas ativos", style = MaterialTheme.typography.titleSmall)
            snapshot.failures.forEach { kind ->
                Text("${kind.label}: última coleta falhou. Dados salvos preservados.", style = MaterialTheme.typography.bodySmall)
            }
            snapshot.queue.forEach { (row, issue) ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(8.dp)) {
                        Text(row.draft.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                        Text(issue.label, style = MaterialTheme.typography.labelSmall)
                        row.draft.publishAt?.let { Text(ChannelScheduleRules.label(it, java.time.ZoneId.systemDefault()), style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
        TextButton(onClick = onQueue, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Abrir fila de publicações") }
    }
}
