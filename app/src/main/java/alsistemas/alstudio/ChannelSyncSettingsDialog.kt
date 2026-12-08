package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable internal fun ChannelSyncSettingsDialog(target: ChannelSyncTarget, title: String, onDismiss: () -> Unit, onSaved: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { ChannelSyncStore(context) }
    val scope = rememberCoroutineScope()
    var config by remember(target) { mutableStateOf<ChannelSyncSettings?>(null) }
    var background by remember(target) { mutableStateOf(false) }
    var anotherBackground by remember(target) { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(target) {
        try {
            val (settings, selected) = withContext(Dispatchers.IO) { store.settings(target) to store.background() }
            config = settings; background = selected == target; anotherBackground = selected != null && selected != target
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível ler as preferências." }
    }
    StatsCompactDialog("Sincronização", onDismiss, busy, help = {
        Text("Atualiza totais públicos e, com Visão geral ou Vídeos aberta, a lista de vídeos públicos do YouTube usando a chave e o ID confirmado. Cada lista pode consumir até 21 chamadas. O agendamento em segundo plano atualiza somente totais públicos. Não consulta Analytics privado ou Gemini. A atualização em segundo plano depende do Android, da rede, da bateria e da cota do projeto. O intervalo não é horário garantido.")
    }, footer = {
        TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") }
        Button(onClick = {
            val selected = config ?: return@Button
            busy = true; error = null
            scope.launch {
                try {
                    val ok = withContext(Dispatchers.IO) { store.save(target, selected, background) }
                    if (ok) onSaved() else { background = false; error = "O Android recusou o agendamento. Preferências salvas; segundo plano não ativo." }
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { error = "Não foi possível salvar as preferências." }
                finally { busy = false }
            }
        }, enabled = !busy && config != null) { Text("Salvar") }
    }) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text("Intervalo de atualização", style = MaterialTheme.typography.labelLarge)
        config?.let { settings ->
            ChannelSyncRules.intervals.forEach { minutes ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = settings.minutes == minutes, enabled = !busy, onClick = {
                        config = settings.copy(minutes = minutes); if (minutes == 0) background = false
                    })
                    Text(ChannelSyncRules.label(minutes))
                }
            }
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Somente Wi-Fi (automática)", Modifier.weight(1f))
                Switch(checked = settings.wifiOnly, onCheckedChange = { config = settings.copy(wifiOnly = it) }, enabled = !busy && settings.minutes > 0)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Atualizar com o aplicativo fechado", Modifier.weight(1f))
                Switch(checked = background, onCheckedChange = { background = it }, enabled = !busy && settings.minutes > 0)
            }
            Text("Segundo plano: uma conta escolhida por vez. ${if (anotherBackground && background) "Ao salvar, esta conta substituirá a anterior." else "Não exige manter o aplicativo aberto."}", style = MaterialTheme.typography.bodySmall)
            Text("A consulta manual continua disponível e exige confirmação quando o canal ainda não está vinculado.", style = MaterialTheme.typography.bodySmall)
        }
        if (busy || config == null && error == null) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
