package alsistemas.alstudio.music

import android.content.ClipData
import android.content.ClipboardManager
import android.os.PersistableBundle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.json.JSONObject

@Composable
internal fun RemoteMusicPanel() {
    val context = LocalContext.current
    val host by RemoteMusicHost.state.collectAsState()
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var connected by remember { mutableStateOf<RemoteMusicProtocol.Pairing?>(null) }
    var snapshot by remember { mutableStateOf<JSONObject?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var hostMessage by remember { mutableStateOf("") }
    fun send(pairing: RemoteMusicProtocol.Pairing, command: String) {
        if (busy) return
        busy = true; message = ""
        scope.launch {
            try {
                val reply = withContext(Dispatchers.IO) { JSONObject(RemoteMusicProtocol.request(pairing, command)) }
                snapshot = reply; connected = pairing
                if (!reply.optBoolean("accepted")) message = "Comando indisponível no outro celular."
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                connected = null; snapshot = null
                message = if (command == "status") "Não foi possível conectar. Confira o código e o Wi-Fi." else "Conexão perdida; comando sem confirmação. Conecte novamente."
            } finally { busy = false }
        }
    }
    LaunchedEffect(connected) {
        val target = connected ?: return@LaunchedEffect
        while (true) { delay(2500); if (!busy) send(target, "status") }
    }
    OutlinedCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Neste celular", style = MaterialTheme.typography.titleMedium)
            Text("Autorize o controle da fila deste player por outro aparelho na mesma rede Wi-Fi. O acesso dura até uma hora e pode ser revogado.", style = MaterialTheme.typography.bodySmall)
            if (host.code.isNotEmpty()) {
                Text("Controle autorizado · mantenha o código privado", color = MaterialTheme.colorScheme.primary)
                // O código é uma credencial; nunca persistido em preferências ou histórico.
                SelectionContainer { Text(host.code, style = MaterialTheme.typography.bodySmall) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val clip = ClipData.newPlainText("Controle musical", host.code)
                        if (android.os.Build.VERSION.SDK_INT >= 24) clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        hostMessage = if (clipboard == null) "Área de transferência indisponível." else { clipboard.setPrimaryClip(clip); "Código copiado. Compartilhe somente com o aparelho autorizado." }
                    }, modifier = Modifier.weight(1f)) { Text("Copiar código") }
                    Button(onClick = { PlaybackService.disableRemote(); hostMessage = "Acesso revogado." }, modifier = Modifier.weight(1f)) { Text("Desativar") }
                }
            } else {
                Button(onClick = { hostMessage = if (PlaybackService.enableRemote()) "" else "Abra o player e tente novamente." }, enabled = !host.starting, modifier = Modifier.fillMaxWidth()) { Text(if (host.starting) "Ativando…" else "Permitir controle remoto") }
            }
            if (host.message.isNotBlank()) Text(host.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (hostMessage.isNotBlank()) Text(hostMessage, style = MaterialTheme.typography.bodySmall)
        }
    }
    Spacer(Modifier.height(10.dp))
    OutlinedCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Controlar outro celular", style = MaterialTheme.typography.titleMedium)
            if (connected == null) {
                Text("Cole o código gerado no aparelho que reproduz a música.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = input, onValueChange = { input = it.take(100) }, label = { Text("Código de conexão") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    val target = runCatching { RemoteMusicProtocol.parse(input) }.getOrNull()
                    if (target == null) message = "Código inválido." else send(target, "status")
                }, enabled = !busy && input.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Conectando…" else "Conectar") }
            } else {
                val reply = snapshot
                val blocked = reply?.optBoolean("blocked") ?: true
                val tracks = (reply?.optInt("count") ?: 0) > 0
                val playing = reply?.optBoolean("playing") == true
                Text("Conectado", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                Text(reply?.optString("title").orEmpty().ifBlank { "Nenhuma música na fila" }, style = MaterialTheme.typography.titleLarge)
                Text(reply?.optString("artist").orEmpty(), style = MaterialTheme.typography.bodyMedium)
                if (blocked) Text("Player ocupado com arquivos.", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    IconButton(onClick = { connected?.let { send(it, "previous") } }, enabled = !busy && !blocked && reply?.optBoolean("previous") == true) { Icon(androidx.compose.ui.res.painterResource(alsistemas.alstudio.R.drawable.ic_previous), "Música anterior") }
                    Button(onClick = { connected?.let { send(it, if (playing) "pause" else "play") } }, enabled = !busy && !blocked && tracks) { Icon(androidx.compose.ui.res.painterResource(if (playing) alsistemas.alstudio.R.drawable.ic_pause else alsistemas.alstudio.R.drawable.ic_play), if (playing) "Pausar" else "Reproduzir") }
                    IconButton(onClick = { connected?.let { send(it, "next") } }, enabled = !busy && !blocked && reply?.optBoolean("next") == true) { Icon(androidx.compose.ui.res.painterResource(alsistemas.alstudio.R.drawable.ic_next), "Próxima música") }
                }
                TextButton(onClick = { connected = null; snapshot = null; input = ""; message = "" }, enabled = !busy) { Text("Desconectar") }
            }
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
