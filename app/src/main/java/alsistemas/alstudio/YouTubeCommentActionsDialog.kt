package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.AuthorizationResult
import kotlinx.coroutines.*

@Composable internal fun YouTubeCommentActionsDialog(channel: String, comment: ChannelComment, enabled: Boolean, onDismiss: () -> Unit, onChanged: (Boolean) -> Unit, video: YouTubeVideo? = null) {
    val context = LocalContext.current
    val activity = VisibleFrameCapture.findActivity(context)
    val client = remember(context) { YouTubeCommentActionsClient(YouTubeApiClient(context)) }
    val credentials = remember(context) { YouTubeCredentialStore(context) }
    val scope = rememberCoroutineScope()
    val allowed by rememberUpdatedState(enabled)
    var active by remember { mutableStateOf(true) }
    var token by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var reading by remember { mutableStateOf(false) }
    var readError by remember { mutableStateOf<String?>(null) }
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
                if (active && allowed) { token = access; message = null }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { fail((e as? IllegalStateException)?.message ?: "Não foi possível confirmar o proprietário.") }
            finally { busy = false }
        }
    }
    fun authorize() {
        if (busy || attempted || !active || !allowed) return
        busy = true; message = null; token = null
        YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.comments, onResult = { result ->
            if (active && allowed) {
                if (result.hasResolution()) { fail("Configure as permissões do YouTube para continuar.") }
                else accept(result)
            } else fail("Conta indisponível.")
        }, onError = { fail("Não foi possível recuperar a autorização. Confira as permissões e a conexão.") })
    }
    fun load(more: Boolean) {
        if (reading || !active || !allowed || (more && (next == null || pages >= 5))) return
        val cursor = if (more) next else null
        reading = true; readError = null
        scope.launch {
            try {
                val page = withContext(Dispatchers.IO) {
                    val key = credentials.read() ?: error("Configure a chave YouTube Data API.")
                    client.replies(key, channel, comment.id, cursor)
                }
                ensureActive()
                if (!active || !allowed) return@launch
                val seen = (if (more) visited else emptySet()) + listOfNotNull(cursor)
                check(page.next == null || page.next !in seen) { "Paginação repetida." }
                replies = ((if (more) replies else emptyList()) + page.rows).distinctBy { it.id }
                visited = seen; next = page.next; pages = if (more) pages + 1 else 1
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { readError = (e as? IllegalStateException)?.message ?: "Não foi possível carregar as respostas." }
            finally { reading = false }
        }
    }
    LaunchedEffect(channel, enabled) {
        if (enabled) {
            authorize()
            if (pages == 0 && !reading) load(false)
        }
    }
    fun execute(action: String) {
        val access = token ?: return
        if (busy || attempted || !active || !allowed || reading || action !in listOf("reply", "reject")) return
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
                message = if (action == "reply") "Resposta enviada. Atualizando respostas públicas." else "Comentário rejeitado pelo YouTube."
                draft = ""; onChanged(action == "reject")
                if (action == "reply") load(false) else onDismiss()
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = ((e as? IllegalStateException)?.message ?: "Resultado incerto.") + " Confira no YouTube antes de tentar novamente." }
            finally { token = null; busy = false }
        }
    }
    val videoTitle = video?.let(ChannelVideoListRules::compactTitle) ?: "Título indisponível"
    StatsCompactDialog("Respostas e moderação", onDismiss, busy, help = {
        Text("As respostas públicas são consultadas automaticamente, em até cinco páginas de 50. As permissões ficam em Canais → Configurações → Permissões do YouTube.")
        Text("Publicar ou rejeitar exige confirmação. Rejeitar pode retirar o comentário da exibição pública, mas não bane o autor. Não é possível desfazer aqui.")
        Text("Canal: $channel • Vídeo: ${comment.videoId} • Comentário: ${comment.id}", style = MaterialTheme.typography.labelSmall)
    }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CommentAuthorAvatar(comment)
            Column(Modifier.weight(1f)) {
                Text(comment.author.ifBlank { "Autor indisponível" }, style = MaterialTheme.typography.titleSmall)
                val published = runCatching { java.time.Instant.parse(comment.publishedAt).toEpochMilli() }.getOrNull()
                Text(published?.let(::statsDate) ?: "Data indisponível", style = MaterialTheme.typography.labelSmall)
            }
        }
        SelectionContainer { Text(comment.text.ifBlank { "Texto indisponível" }, style = MaterialTheme.typography.bodyMedium) }
        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
            Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChannelThumbnail(video, Modifier.size(width = 64.dp, height = 40.dp))
                Column(Modifier.weight(1f)) {
                    Text("No vídeo", style = MaterialTheme.typography.labelSmall)
                    Text(videoTitle, style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (!attempted) {
            OutlinedTextField(draft, { draft = it.take(10000) }, modifier = Modifier.fillMaxWidth(), label = { Text("Sua resposta") }, minLines = 2, maxLines = 4, enabled = allowed && !busy)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { confirm = "reject" }, enabled = allowed && !busy && !reading && token != null, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Rejeitar", maxLines = 1) }
                Button(onClick = { confirm = "reply" }, enabled = allowed && !busy && !reading && token != null && ChannelCommentActionRules.replyText(draft.trim()), modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Revisar resposta", maxLines = 1) }
            }
            if (token == null && !busy) Text("Para responder ou moderar, confira Canais → Configurações → Permissões do YouTube.", style = MaterialTheme.typography.bodySmall)
        }
        if (attempted) Text("Para outra alteração, feche esta janela e confira o estado atual do comentário.", style = MaterialTheme.typography.labelSmall)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(if (pages > 0) "Respostas públicas (${replies.size})" else "Respostas públicas", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            if (readError != null) TextButton(onClick = { load(false) }, enabled = allowed && !reading && !busy) { Text("Tentar novamente") }
        }
        if (reading) LinearProgressIndicator(Modifier.fillMaxWidth())
        readError?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
        if (pages > 0 && replies.isEmpty() && !reading && readError == null) Text("Nenhuma resposta pública encontrada.", style = MaterialTheme.typography.bodySmall)
        replies.forEach { reply ->
            Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(reply.author.ifBlank { "Autor indisponível" } + if (reply.owner) " • Você" else "", style = MaterialTheme.typography.labelMedium)
                    val published = runCatching { java.time.Instant.parse(reply.published).toEpochMilli() }.getOrNull()
                    Text(published?.let(::statsDate) ?: "Data indisponível", style = MaterialTheme.typography.labelSmall)
                    SelectionContainer { Text(reply.text, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
        if (next != null && pages < 5) TextButton(onClick = { load(true) }, enabled = allowed && !busy && !reading) { Text("Carregar mais respostas") }
        if (next != null && pages >= 5) Text("Lista parcial: limite de 250 respostas.", style = MaterialTheme.typography.labelSmall)
    }
    confirm?.let { action ->
        AlertDialog(onDismissRequest = { confirm = null }, title = { Text(if (action == "reply") "Publicar resposta?" else "Rejeitar comentário?") }, text = {
            Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Vídeo: $videoTitle", style = MaterialTheme.typography.labelMedium)
                Text("Comentário de ${comment.author}: ${comment.text.take(300)}")
                if (action == "reply") Text(draft.trim())
                else Text("O comentário poderá deixar de aparecer publicamente. O autor não será banido. Esta tela não permite desfazer a rejeição.")
            }
        }, confirmButton = { TextButton(onClick = { execute(action) }, enabled = allowed && !busy && !reading && token != null && !attempted) { Text(if (action == "reply") "Publicar agora" else "Confirmar rejeição") } }, dismissButton = { TextButton(onClick = { confirm = null }) { Text("Cancelar") } })
    }
}
