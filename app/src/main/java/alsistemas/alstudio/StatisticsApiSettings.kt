package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

@Composable internal fun StatisticsApiSettings(profile: StatsProfile?, onDismiss: () -> Unit, openGuide: () -> Unit, openProfile: () -> Unit, onBind: suspend (YouTubeConnection, String) -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { YouTubeCredentialStore(context) }
    val client = remember(context) { YouTubeApiClient(context) }
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf(false) }
    var editingKey by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var key by remember { mutableStateOf("") } // Never rememberSaveable for secrets.
    var channel by remember(profile?.url, profile?.youtubeChannelId) { mutableStateOf(profile?.youtubeChannelId ?: profile?.url.orEmpty()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<YouTubeConnection?>(null) }
    var failed by remember { mutableStateOf(false) }
    var fingerprint by remember { mutableStateOf<String?>(null) }
    var removeConfirm by remember { mutableStateOf(false) }
    LaunchedEffect(store) {
        try {
            val data = withContext(Dispatchers.IO) { store.hasKey() to client.certificateSha1() }
            saved = data.first; fingerprint = data.second; loaded = true
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { failed = true; message = "Armazenamento seguro indisponível." }
    }
    val keyValid = runCatching { YouTubeApiRules.key(key) }.isSuccess
    val filter = YouTubeApiRules.channel(channel)
    fun open(url: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: Exception) { Toast.makeText(context, "Não foi possível abrir o navegador.", Toast.LENGTH_SHORT).show() }
    }
    fun action(block: suspend () -> Unit) {
        if (busy) return
        busy = true; failed = false; message = null; result = null
        scope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: IllegalArgumentException) { failed = true; message = e.message ?: "Confira os dados informados." }
            catch (e: IllegalStateException) { failed = true; message = e.message ?: "Falha na operação." }
            catch (_: Exception) { failed = true; message = "Não foi possível concluir a operação." }
            finally { busy = false }
        }
    }
    var tutorial by remember { mutableStateOf(false) }
    var showIdentity by remember { mutableStateOf(false) }
    StatsCompactDialog("YouTube Data API", onDismiss, busy, help = {
        Text("Restrinja a chave à YouTube Data API v3. Confira se a restrição Android é aceita no teste.", style = MaterialTheme.typography.bodySmall)
        StatsCopyValue("Pacote Android", context.packageName)
        fingerprint?.let { StatsCopyValue("SHA-1", it.chunked(2).joinToString(":")) } ?: Text("SHA-1 indisponível")
        Text("O teste confirma apenas a identidade pública do canal. Não grava métricas; o vínculo requer confirmação separada. Não usa Gemini.", style = MaterialTheme.typography.bodySmall)
    }) {
        Text(if (!loaded) "Verificando armazenamento…" else if (saved) "Chave armazenada • teste para verificar" else "Nenhuma chave cadastrada", fontWeight = FontWeight.SemiBold)
        if (saved && !editingKey) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { editingKey = true; result = null; message = null }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Reconfigurar") }
                TextButton(onClick = { removeConfirm = true }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Remover chave") }
            }
        }
        if (!saved || editingKey) {
        StatsPasteField(key, { if (it.length <= 200) { key = it; result = null; message = null } }, if (saved) "Nova chave (opcional)" else "Chave API do YouTube", enabled = loaded && !busy, secret = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/library/youtube.googleapis.com") }, modifier = Modifier.weight(1f), enabled = !busy, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Ativar API") }
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/credentials") }, modifier = Modifier.weight(1f), enabled = !busy, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Criar chave") }
        }
            if (saved) TextButton(onClick = { editingKey = false; key = ""; result = null; message = null }, enabled = !busy) { Text("Cancelar troca") }
        }
        StatsPasteField(channel, { if (it.length <= 500) { channel = it; result = null; message = null } }, "@canal, ID ou link", enabled = !busy, isError = channel.isNotBlank() && filter == null)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                val selected = filter ?: return@OutlinedButton
                val typed = key
                action {
                    result = withContext(Dispatchers.IO) { client.test(if (typed.isNotBlank()) typed else store.read() ?: error("Cadastre uma chave."), selected) }
                    message = "Conexão bem-sucedida. Confira se este é o seu canal."
                }
            }, enabled = loaded && !busy && filter != null && (keyValid || (key.isBlank() && saved)), modifier = Modifier.weight(1f)) { Text("Testar") }
            if (!saved || editingKey) Button(onClick = {
                val typed = key; val tested = result
                action { withContext(Dispatchers.IO) { store.save(typed) }; key = ""; saved = true; editingKey = false; result = tested; message = if (tested != null) "Chave salva e canal verificado." else "Chave salva. Teste a conexão para conferir." }
            }, enabled = loaded && !busy && keyValid, modifier = Modifier.weight(1f)) { Text("Salvar") }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        result?.let { connection ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(connection.title, fontWeight = FontWeight.SemiBold)
                    StatsCopyValue("ID do canal", connection.id)
                    if (saved && key.isBlank() && (profile?.youtubeChannelId == null || profile.youtubeChannelId == connection.id)) Button(onClick = {
                        action { onBind(connection, YouTubeApiRules.profileUrl(channel)); message = "Canal vinculado." }
                    }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (profile?.youtubeChannelId == null) "Vincular canal confirmado" else "Atualizar identidade do canal") }
                }
            }
        }
        message?.let { Text(it, color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) }
        StatsActionRow("Identificação do aplicativo", "Copiar pacote, SHA-1 e SHA-256", enabled = !busy) { showIdentity = true }
        StatsActionRow(if (profile == null) "Cadastrar canal" else "Editar canal", "Vínculo com a marca", enabled = !busy, onClick = openProfile)
        HorizontalDivider()
        StatsHelpFooter { tutorial = !tutorial }
        if (tutorial) {
            Text("1. Crie ou selecione um projeto Google Cloud.\n2. Ative a YouTube Data API v3.\n3. Crie uma chave e restrinja ao serviço.\n4. Cole a chave e o canal, teste e salve.\n5. Com a chave salva e o teste confirmado, toque em Vincular canal confirmado. Atualize as métricas no painel.", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = openGuide, enabled = !busy) { Text("Tutorial completo") }
        }
    }
    if (showIdentity) AppIdentityDialog { showIdentity = false }
    if (removeConfirm) AlertDialog(onDismissRequest = { removeConfirm = false }, title = { Text("Remover chave YouTube?") }, text = { Text("Remove a credencial local, sem apagar perfis nem históricos.") }, confirmButton = { TextButton(onClick = { removeConfirm = false; action { withContext(Dispatchers.IO) { store.remove() }; saved = false; editingKey = false; key = ""; message = "Chave removida." } }) { Text("Remover") } }, dismissButton = { TextButton(onClick = { removeConfirm = false }) { Text("Cancelar") } })
}
