package alsistemas.alstudio

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.*

@Composable internal fun YouTubeCommentActionsDialog(channel: String, comment: ChannelComment, enabled: Boolean, onDismiss: () -> Unit, onChanged: (Boolean) -> Unit) {
    val context = LocalContext.current
    val activity = VisibleFrameCapture.findActivity(context)
    val auth = remember(context) { Identity.getAuthorizationClient(context) }
    val client = remember(context) { YouTubeCommentActionsClient(YouTubeApiClient(context)) }
    val credentials = remember(context) { YouTubeCredentialStore(context) }
    val scope = rememberCoroutineScope()
    val allowed by rememberUpdatedState(enabled)
    var active by remember { mutableStateOf(true) }
    var token by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf<String?>(null) }
    var attempted by remember { mutableStateOf(false) }
    var replies by remember { mutableStateOf(emptyList<ChannelReply>()) }
    var next by remember { mutableStateOf<String?>(null) }
    var visited by remember { mutableStateOf(emptySet<String>()) }
    var pages by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) { onDispose { active = false; token = null } }
    fun fail(text: String) { if (active) { busy = false; token = null; message = text } }
    fun accept(result: AuthorizationResult) {
        if (!active || !allowed) { fail("Conta indisponível."); return }
        val access = result.accessToken
        if (access.isNullOrBlank() || ChannelCommentActionRules.SCOPE !in result.grantedScopes.orEmpty()) { fail("Permissão de comentários não concedida."); return }
        scope.launch {
            try {
                withContext(Dispatchers.IO) { client.verifyOwner(channel, access) }
                ensureActive()
                if (active && allowed) { token = access; message = "Canal proprietário confirmado. Nenhuma alteração realizada." }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { fail((e as? IllegalStateException)?.message ?: "Não foi possível confirmar o proprietário.") }
            finally { busy = false }
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) fail("Autorização cancelada. Confira usuários de teste e acesso a dados no Google Cloud.")
        else try { accept(auth.getAuthorizationResultFromIntent(result.data)) } catch (_: Exception) { fail("Não foi possível concluir a autorização.") }
    }
    fun authorize() {
        if (busy || attempted || !allowed) return
        busy = true; message = null; token = null
        try {
            val host = activity ?: error("Activity indisponível")
            val request = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(ChannelCommentActionRules.SCOPE))).build()
            Identity.getAuthorizationClient(host).authorize(request).addOnSuccessListener { result ->
                if (active) {
                    if (result.hasResolution()) {
                        val pending = result.pendingIntent
                        if (pending == null) fail("Autorização indisponível.")
                        else try { launcher.launch(IntentSenderRequest.Builder(pending.intentSender).build()) } catch (_: Exception) { fail("Não foi possível abrir a autorização.") }
                    } else accept(result)
                }
            }.addOnFailureListener { fail("Confira Google Play Services, cliente OAuth Android, pacote, SHA-1 e usuários de teste.") }
        } catch (_: Exception) { fail("Autorização indisponível neste aparelho.") }
    }
    fun load(more: Boolean) {
        if (busy || !allowed || (more && (next == null || pages >= 5))) return
        val cursor = if (more) next else null
        busy = true; message = null
        scope.launch {
            try {
                val page = withContext(Dispatchers.IO) {
                    val key = credentials.read() ?: error("Configure a chave YouTube Data API.")
                    client.replies(key, channel, comment.id, cursor)
                }
                ensureActive()
                val seen = (if (more) visited else emptySet()) + listOfNotNull(cursor)
                check(page.next == null || page.next !in seen) { "Paginação repetida." }
                replies = ((if (more) replies else emptyList()) + page.rows).distinctBy { it.id }
                visited = seen; next = page.next; pages = if (more) pages + 1 else 1
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = (e as? IllegalStateException)?.message ?: "Não foi possível carregar as respostas." }
            finally { busy = false }
        }
    }
    fun execute(action: String) {
        val access = token ?: return
        if (busy || attempted || !active || !allowed || action !in listOf("reply", "reject")) return
        val text = draft.trim()
        if (action == "reply" && !ChannelCommentActionRules.replyText(text)) return
        // Single attempt per dialog; never repeat after an uncertain response.
        confirm = null; busy = true; attempted = true; message = null
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (action == "reply") client.reply(channel, access, comment.id, text)
                    else client.reject(channel, access, comment.id)
                }
                ensureActive()
                message = if (action == "reply") "Resposta enviada. Consulte novamente para conferir a exibição pública." else "Comentário rejeitado pelo YouTube."
                draft = ""; onChanged(action == "reject")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = ((e as? IllegalStateException)?.message ?: "Resultado incerto.") + " Confira no YouTube antes de tentar novamente." }
            finally { token = null; busy = false }
        }
    }
    StatsCompactDialog("Respostas e moderação", onDismiss, busy, help = {
        Text("Leitura com chave pública. Ações exigem OAuth youtube.force-ssl, canal proprietário e confirmação individual. O escopo Google é amplo; este módulo só usa resposta e rejeição de comentário. Nenhum token é salvo. Rejeitar pode remover a exibição pública; não bane o autor.")
        TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://console.cloud.google.com/auth/scopes"))) } }) { Text("Configurar acesso a dados") }
        TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://console.cloud.google.com/auth/audience"))) } }) { Text("Usuários de teste") }
        TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://myaccount.google.com/connections"))) } }) { Text("Revogar acesso Google") }
    }) {
        Text(comment.author.ifBlank { "Autor indisponível" }, style = MaterialTheme.typography.titleSmall)
        SelectionContainer { Text(comment.text) }
        Text("Canal: $channel • Vídeo: ${comment.videoId}", style = MaterialTheme.typography.labelSmall)
        HorizontalDivider()
        OutlinedButton(onClick = { load(false) }, enabled = allowed && !busy, modifier = Modifier.fillMaxWidth()) { Text("Consultar respostas públicas") }
        if (pages > 0) Text("${replies.size} respostas carregadas • $pages página(s)", style = MaterialTheme.typography.labelSmall)
        replies.forEach { reply ->
            Text(reply.author.ifBlank { "Autor indisponível" } + if (reply.owner) " • Proprietário" else "", style = MaterialTheme.typography.titleSmall)
            Text(reply.published, style = MaterialTheme.typography.labelSmall)
            SelectionContainer { Text(reply.text) }
            HorizontalDivider()
        }
        if (next != null && pages < 5) TextButton(onClick = { load(true) }, enabled = allowed && !busy) { Text("Carregar mais respostas") }
        if (next != null && pages >= 5) Text("Lista parcial: limite de 250 respostas.")
        if (replies.any { it.owner }) Text("Uma resposta do proprietário foi encontrada nas páginas carregadas.")
        else if (pages > 0) Text("Nenhuma resposta do proprietário identificada nos registros carregados; pode haver respostas não visíveis.")
        HorizontalDivider()
        if (token == null && !attempted) Button(onClick = { authorize() }, enabled = allowed && !busy && activity != null, modifier = Modifier.fillMaxWidth()) { Text("Autorizar resposta e moderação") }
        if (token != null && !attempted) {
            Text("Canal autorizado nesta sessão.", style = MaterialTheme.typography.labelSmall)
            OutlinedTextField(draft, { draft = it.take(10000) }, modifier = Modifier.fillMaxWidth(), label = { Text("Sua resposta") }, minLines = 2, maxLines = 5, enabled = !busy)
            Button(onClick = { confirm = "reply" }, enabled = allowed && !busy && ChannelCommentActionRules.replyText(draft.trim()), modifier = Modifier.fillMaxWidth()) { Text("Revisar resposta") }
            OutlinedButton(onClick = { confirm = "reject" }, enabled = allowed && !busy, modifier = Modifier.fillMaxWidth()) { Text("Rejeitar comentário") }
            TextButton(onClick = { token = null }, enabled = !busy) { Text("Encerrar autorização local") }
        }
        if (attempted) Text("Para outra alteração, feche esta janela e confira o estado atual do comentário.", style = MaterialTheme.typography.labelSmall)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
    confirm?.let { action ->
        AlertDialog(onDismissRequest = { confirm = null }, title = { Text(if (action == "reply") "Publicar resposta?" else "Rejeitar comentário?") }, text = {
            Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Canal: $channel")
                Text("Vídeo: ${comment.videoId} • ID do comentário: ${comment.id}", style = MaterialTheme.typography.labelSmall)
                Text("Comentário de ${comment.author}: ${comment.text.take(300)}")
                if (action == "reply") Text(draft.trim())
                else Text("O comentário poderá deixar de aparecer publicamente. O autor não será banido. Esta tela não permite desfazer a rejeição.")
            }
        }, confirmButton = { TextButton(onClick = { execute(action) }, enabled = allowed && !busy && token != null && !attempted) { Text(if (action == "reply") "Publicar agora" else "Confirmar rejeição") } }, dismissButton = { TextButton(onClick = { confirm = null }) { Text("Cancelar") } })
    }
}
