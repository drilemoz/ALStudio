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

@Composable internal fun StatisticsApiSettings(profile: StatsProfile?, onDismiss: () -> Unit, openGemini: () -> Unit, openGuide: () -> Unit, openFacebook: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { YouTubeCredentialStore(context) }
    val client = remember(context) { YouTubeApiClient(context) }
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf(false) }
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
            catch (e: IllegalStateException) { failed = true; message = e.message ?: "Falha na operação." }
            catch (_: Exception) { failed = true; message = "Não foi possível concluir a operação." }
            finally { busy = false }
        }
    }
    AlertDialog(onDismissRequest = { if (!busy) onDismiss() }, title = { Text("Conexões de APIs") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("YouTube Data API v3", fontWeight = FontWeight.Bold)
            Text(if (!loaded) "Verificando armazenamento…" else if (saved) "Chave armazenada neste aparelho" else "Nenhuma chave cadastrada")
            OutlinedTextField(key, { if (it.length <= 200) { key = it; result = null; message = null } }, label = { Text(if (saved) "Nova chave (opcional)" else "Chave API do YouTube") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(), enabled = loaded && !busy)
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/library/youtube.googleapis.com") }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("1. Ativar YouTube Data API") }
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/credentials") }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("2. Criar chave API") }
            Text("Restrinja a chave à YouTube Data API v3. Para restrições Android, use o pacote e a SHA-1 desta instalação; confira a aceitação da restrição no teste.", style = MaterialTheme.typography.bodySmall)
            Text("Pacote: ${context.packageName}\nSHA-1: ${fingerprint?.chunked(2)?.joinToString(":") ?: "Indisponível"}", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(channel, { if (it.length <= 500) { channel = it; result = null; message = null } }, label = { Text("@canal, ID ou link do canal") }, isError = channel.isNotBlank() && filter == null, singleLine = true, modifier = Modifier.fillMaxWidth(), enabled = !busy)
            Text("O teste consulta apenas a identidade pública do canal. Não grava métricas, não muda o perfil cadastrado e não usa Gemini.", style = MaterialTheme.typography.bodySmall)
            Button(onClick = {
                val selected = filter ?: return@Button
                val typed = key
                action {
                    result = withContext(Dispatchers.IO) { client.test(if (typed.isNotBlank()) typed else store.read() ?: error("Cadastre uma chave."), selected) }
                    message = "Conexão bem-sucedida. Confira se este é o seu canal."
                }
            }, enabled = loaded && !busy && filter != null && (keyValid || (key.isBlank() && saved)), modifier = Modifier.fillMaxWidth()) { Text("Testar conexão") }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            result?.let { Text("${it.title}\nID: ${it.id}", fontWeight = FontWeight.SemiBold) }
            message?.let { Text(it, color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) }
            OutlinedButton(onClick = { val typed = key; action { withContext(Dispatchers.IO) { store.save(typed) }; key = ""; saved = true; message = "Chave salva. Teste a conexão para conferir." } }, enabled = loaded && !busy && keyValid, modifier = Modifier.fillMaxWidth()) { Text("Salvar chave") }
            if (saved) TextButton(onClick = { removeConfirm = true }, enabled = !busy) { Text("Remover chave") }
            HorizontalDivider()
            Text("YouTube Analytics • autorização Google no painel após vincular o canal")
            OutlinedButton(onClick = openFacebook, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Facebook • configurar Meta Graph API") }
            Text("Instagram • API planejada")
            Text("TikTok • Display API (planejada)")
            Text("Kwai / Clapper • coleta complementar")
            HorizontalDivider()
            OutlinedButton(onClick = openGemini, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Configurar Gemini") }
            TextButton(onClick = openGuide, enabled = !busy) { Text("Tutorial completo das APIs") }
        }
    }, confirmButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Fechar") } })
    if (removeConfirm) AlertDialog(onDismissRequest = { removeConfirm = false }, title = { Text("Remover chave YouTube?") }, text = { Text("Remove a credencial local, sem apagar perfis nem históricos.") }, confirmButton = { TextButton(onClick = { removeConfirm = false; action { withContext(Dispatchers.IO) { store.remove() }; saved = false; key = ""; message = "Chave removida." } }) { Text("Remover") } }, dismissButton = { TextButton(onClick = { removeConfirm = false }) { Text("Cancelar") } })
}
