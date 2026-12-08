package alsistemas.alstudio

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.*

/** Explicit OAuth and single confirmed upload; credentials remain in this window. */
@Composable internal fun YouTubeUploadAuthorizationDialog(channel: String, title: String, enabled: Boolean,
    initialSource: ChannelUploadSource? = null, initialTitle: String = "", initialDescription: String = "",
    initialHashtags: String = "", queueAccount: String? = null, queuedDraft: QueuedChannelDraft? = null, onAttempted: () -> Unit = {}, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val activity = VisibleFrameCapture.findActivity(context)
    val auth = remember(context) { Identity.getAuthorizationClient(context) }
    val ownerClient = remember(context) { YouTubeCommentActionsClient(YouTubeApiClient(context)) }
    val scope = rememberCoroutineScope()
    val queue = remember(context) { ChannelPublicationQueue(context) }
    var queueId by remember { mutableStateOf(queuedDraft?.id) }
    val zone = java.time.ZoneId.systemDefault()
    var scheduled by remember { mutableStateOf(queuedDraft?.draft?.publishAt != null) }
    var scheduleText by remember { mutableStateOf(queuedDraft?.draft?.publishAt?.let { ChannelScheduleRules.label(it, zone) }.orEmpty()) }
    var scheduleConfirmed by remember { mutableStateOf(false) }
    val allowed by rememberUpdatedState(enabled)
    var active by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var verified by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var token by remember { mutableStateOf<String?>(null) }
    var uri by remember { mutableStateOf(initialSource?.uri) }
    var fileName by remember { mutableStateOf(initialSource?.name.orEmpty()) }
    var fileSize by remember { mutableStateOf(initialSource?.size ?: 0L) }
    var mime by remember { mutableStateOf(initialSource?.mime.orEmpty()) }
    var videoTitle by remember { mutableStateOf(queuedDraft?.draft?.title ?: initialTitle) }
    var description by remember { mutableStateOf(queuedDraft?.draft?.description ?: initialDescription) }
    var hashtags by remember { mutableStateOf(queuedDraft?.draft?.hashtags ?: initialHashtags) }
    var visibility by remember { mutableStateOf(queuedDraft?.draft?.visibility ?: "private") }
    var kids by remember { mutableStateOf(queuedDraft?.draft?.kids) }
    var synthetic by remember { mutableStateOf(queuedDraft?.draft?.synthetic) }
    var reviewing by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0L) }
    var resultId by remember { mutableStateOf<String?>(null) }
    var resultVisibility by remember { mutableStateOf<String?>(null) }
    var uploadJob by remember { mutableStateOf<Job?>(null) }
    var uploading by remember { mutableStateOf(false) }
    val client = remember(context) { YouTubeVideoUploadClient(context.contentResolver, ownerClient) }
    val publishAt = if (scheduled) ChannelScheduleRules.parse(scheduleText, zone) ?: "invalid" else null
    val draft = ChannelVideoUploadDraft(videoTitle, description, hashtags, visibility, kids, synthetic, publishAt)
    val editable = allowed && !busy && !reviewing && !attempted
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selected ->
        if (initialSource == null && selected != null && active && allowed && !attempted && !busy && !reviewing) {
            uri = null; fileSize = 0; busy = true; message = null
            scope.launch {
                try {
                    val details = withContext(Dispatchers.IO) { readChannelUploadSource(context.contentResolver, selected) }
                    if (active && allowed) { uri = details.uri; mime = details.mime; fileSize = details.size; fileName = details.name }
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "Selecione um vídeo legível, com tamanho conhecido e formato de vídeo." }
                finally { busy = false }
            }
        }
    }
    fun executeUpload() {
        val source = uri ?: return
        val access = token ?: return
        if (!active || !allowed || busy || attempted || !verified || !reviewing || !draft.valid()) return
        val id = queueId
        val account = queueAccount
        val size = fileSize; val type = mime
        if (!ChannelVideoUploadRules.validSize(size)) return
        attempted = true; reviewing = false; busy = true; uploading = true; progress = 0L; message = null
        token = null; verified = false
        onAttempted()
        uploadJob = scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (id != null && account != null) queue.begin(account, channel, id, draft, fileName)
                    client.upload(channel, access, source, size, type, draft) { bytes ->
                        withContext(Dispatchers.Main) { ensureActive(); progress = bytes }
                    }
                }
                resultId = result.id; resultVisibility = result.visibility; scheduleConfirmed = result.scheduledConfirmed
                if (id != null && account != null) withContext(Dispatchers.IO) { queue.accepted(account, channel, id) }
                message = "Envio aceito pelo YouTube. Processamento e visibilidade final podem depender da plataforma."
            } catch (e: CancellationException) { message = "Envio interrompido. Confira o YouTube Studio antes de tentar novamente."; throw e }
            catch (_: Exception) { message = "Envio não confirmado. Confira conexão, permissões e YouTube Studio antes de uma nova tentativa." }
            finally { busy = false; uploading = false; uploadJob = null }
        }
    }
    DisposableEffect(Unit) { onDispose { active = false; token = null } }
    fun fail(text: String) { if (active) { busy = false; verified = false; token = null; message = text } }
    fun accept(result: AuthorizationResult) {
        if (!active || !allowed || !busy) { fail("Conta indisponível."); return }
        val access = result.accessToken
        if (!ChannelUploadAuthorizationRules.granted(result.grantedScopes.orEmpty(), access) || access == null) {
            fail("Permissões de envio e leitura não concedidas integralmente."); return
        }
        scope.launch {
            try {
                withContext(Dispatchers.IO) { ownerClient.verifyOwner(channel, access) }
                ensureActive()
                if (active && allowed) { verified = true; token = access; message = "Permissões concedidas e canal confirmado nesta verificação. Nenhum vídeo enviado." }
            } catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { fail(e.message ?: "Não foi possível confirmar o canal.") }
            catch (_: Exception) { fail("Não foi possível confirmar o canal. Confira a conexão e as permissões.") }
            finally { if (active) busy = false }
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) fail("Autorização cancelada. Se houver 403 access_denied, confira os usuários de teste no Google Cloud.")
        else try { accept(auth.getAuthorizationResultFromIntent(result.data)) } catch (_: Exception) { fail("Não foi possível concluir a autorização Google.") }
    }
    fun authorize() {
        if (busy || !active || !allowed) return
        busy = true; verified = false; token = null; message = null
        try {
            val host = activity ?: error("Activity indisponível")
            val request = AuthorizationRequest.builder().setRequestedScopes(ChannelUploadAuthorizationRules.scopes.map { Scope(it) }).build()
            Identity.getAuthorizationClient(host).authorize(request).addOnSuccessListener { result ->
                if (active && busy) {
                    if (result.hasResolution()) {
                        val pending = result.pendingIntent
                        if (pending == null) fail("Autorização indisponível.")
                        else try { launcher.launch(IntentSenderRequest.Builder(pending.intentSender).build()) } catch (_: Exception) { fail("Não foi possível abrir o consentimento.") }
                    } else accept(result)
                }
            }.addOnFailureListener { fail("Confira Google Play Services, cliente OAuth Android, pacote, SHA-1 e permissões do projeto.") }
        } catch (_: Exception) { fail("Autorização indisponível neste aparelho.") }
    }
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }
    StatsCompactDialog("Enviar vídeo ao YouTube", onDismiss, busy, help = {
        Text("Ative a YouTube Data API no projeto Google Cloud. Configure o público, usuários de teste, os escopos youtube.upload e youtube.readonly e o cliente OAuth Android com pacote e SHA-1 da instalação. A permissão Google não substitui a verificação do canal nem a confirmação de cada envio. Confira a situação do projeto, cotas e requisitos oficiais antes de publicar.")
        TextButton(onClick = { open("https://console.cloud.google.com/auth/clients") }) { Text("Clientes OAuth") }
        TextButton(onClick = { open("https://console.cloud.google.com/auth/scopes") }) { Text("Acesso a dados") }
        TextButton(onClick = { open("https://console.cloud.google.com/auth/audience") }) { Text("Usuários de teste") }
        TextButton(onClick = { open("https://myaccount.google.com/connections") }) { Text("Gerenciar ou revogar acesso Google") }
    }) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        StatsCopyValue("ID do canal", channel)
        Text("Envio direto • YouTube", style = MaterialTheme.typography.labelMedium)
        Text("Categoria: Pessoas e blogs. O YouTube pode aplicar restrições de visibilidade e processamento. Confira as políticas, direitos de uso e o resultado no Studio.")
        HorizontalDivider()
        Text(if (verified && allowed) "Verificação concluída nesta janela" else "Autorização ainda não verificada", style = MaterialTheme.typography.titleSmall)
        Text("O acesso de envio é solicitado separadamente de Analytics e comentários. O token fica apenas nesta janela e é descartado ao iniciar o envio ou encerrar a autorização.")
        Button(onClick = { authorize() }, enabled = editable && activity != null, modifier = Modifier.fillMaxWidth()) { Text(if (verified) "Verificar novamente" else "Autorizar envio e verificar canal") }
        if (busy && !uploading) LinearProgressIndicator(Modifier.fillMaxWidth())
        HorizontalDivider()
        queuedDraft?.fileHint?.takeIf { it.isNotBlank() }?.let { Text("Selecione novamente o arquivo: $it", style = MaterialTheme.typography.labelSmall) }
        if (initialSource != null) Text("Arquivo da exportação concluída • revise os metadados antes de enviar.")
        else Button(onClick = { picker.launch(arrayOf("video/*")) }, enabled = editable, modifier = Modifier.fillMaxWidth()) { Text("Selecionar vídeo") }
        uri?.let { selected ->
            Text("$fileName • $fileSize bytes")
            TextButton(enabled = !busy, onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(selected, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) }
                    .onFailure { message = "Nenhum visualizador compatível disponível." }
            }) { Text("Visualizar vídeo") }
        }
        OutlinedTextField(videoTitle, { videoTitle = it }, enabled = editable, label = { Text("Título (até 100 caracteres)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(description, { description = it }, enabled = editable, label = { Text("Descrição") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(hashtags, { hashtags = it }, enabled = editable, label = { Text("Hashtags separadas por espaço") }, modifier = Modifier.fillMaxWidth())
        Text("Visibilidade solicitada")
        listOf("private" to "Privado", "unlisted" to "Não listado", "public" to "Público").forEach { (value, label) ->
            Row { RadioButton(selected = visibility == value, onClick = { visibility = value }, enabled = editable && !scheduled); Text(label, Modifier.padding(top = 12.dp)) }
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = scheduled, onCheckedChange = { scheduled = it; if (it) visibility = "private" }, enabled = editable)
            Text("Agendar publicação no YouTube")
        }
        if (scheduled) {
            OutlinedTextField(scheduleText, { scheduleText = it.take(16) }, label = { Text("DD/MM/AAAA HH:mm") }, singleLine = true, enabled = editable, modifier = Modifier.fillMaxWidth())
            Text("Horário local: ${zone.id}. Envie agora, com pelo menos 1 hora de antecedência e tempo suficiente para transferência. O YouTube controla a publicação.", style = MaterialTheme.typography.bodySmall)
            if (!ChannelScheduleRules.valid(publishAt, visibility)) Text("Informe data futura válida (mínimo 1 hora).", color = MaterialTheme.colorScheme.error)
        }
        Text("Feito para crianças?")
        Row { RadioButton(selected = kids == true, onClick = { kids = true }, enabled = editable); Text("Sim", Modifier.padding(top = 12.dp)); RadioButton(selected = kids == false, onClick = { kids = false }, enabled = editable); Text("Não", Modifier.padding(top = 12.dp)) }
        Text("Contém conteúdo realista alterado ou sintético que requer declaração?")
        Row { RadioButton(selected = synthetic == true, onClick = { synthetic = true }, enabled = editable); Text("Sim", Modifier.padding(top = 12.dp)); RadioButton(selected = synthetic == false, onClick = { synthetic = false }, enabled = editable); Text("Não", Modifier.padding(top = 12.dp)) }
        if (!draft.valid()) Text("Preencha o título, as duas declarações e use descrição/hashtags válidas (até 5.000 bytes).", style = MaterialTheme.typography.bodySmall)
        if (queueAccount != null && !reviewing && !attempted) OutlinedButton(onClick = {
            busy = true; message = null
            scope.launch {
                try {
                    queueId = withContext(Dispatchers.IO) { queue.save(queueAccount, channel, queueId, draft, fileName.ifBlank { queuedDraft?.fileHint.orEmpty() }) }
                    message = "Rascunho salvo na fila. Nenhum envio iniciado."
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "Não foi possível salvar o rascunho. Confira os campos e o limite da fila." }
                finally { busy = false }
            }
        }, enabled = editable && draft.valid(), modifier = Modifier.fillMaxWidth()) { Text("Salvar na fila") }
        if (!reviewing && !attempted) Button(onClick = { reviewing = true }, enabled = editable && verified && token != null && uri != null && draft.valid(), modifier = Modifier.fillMaxWidth()) { Text("Revisar envio") }
        if (reviewing && !attempted) {
            HorizontalDivider()
            Text("Confirme o envio para $title ($channel).", style = MaterialTheme.typography.titleMedium)
            Text("Arquivo: $fileName\nTítulo: ${draft.title}\nDescrição: ${draft.fullDescription}\nVisibilidade: ${draft.visibility}\nFeito para crianças: ${if (kids == true) "Sim" else "Não"}\nConteúdo sintético: ${if (synthetic == true) "Sim" else "Não"}\nCategoria: Pessoas e blogs")
            draft.publishAt?.let { Text("Publicação agendada: ${ChannelScheduleRules.label(it, zone)} (${zone.id}). O envio começa agora.") }
            Button(onClick = { executeUpload() }, enabled = allowed && verified && !busy, modifier = Modifier.fillMaxWidth()) { Text("Confirmar e enviar ao YouTube") }
            TextButton(onClick = { reviewing = false }) { Text("Voltar à edição") }
        }
        if (uploading) {
            LinearProgressIndicator(progress = { (progress.toDouble() / fileSize.coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            Text("$progress de $fileSize bytes enviados localmente; aguardando confirmação do servidor.")
            TextButton(onClick = { uploadJob?.cancel() }) { Text("Cancelar envio") }
        }
        resultId?.let { id ->
            StatsCopyValue("ID do vídeo enviado", id)
            Text("Visibilidade retornada: " + when (resultVisibility) { "private" -> "Privado"; "public" -> "Público"; "unlisted" -> "Não listado"; else -> "Não informada" })
            if (scheduled) Text(if (scheduleConfirmed) "Horário retornado pela API coincide com o solicitado. Confira o processamento no Studio." else "Agendamento não confirmado pela API. Confira o horário no Studio antes de qualquer nova tentativa.")
            TextButton(onClick = { open("https://www.youtube.com/watch?v=$id") }) { Text("Abrir vídeo") }
        }
        if (attempted && !uploading && resultId == null) TextButton(onClick = { open("https://studio.youtube.com/") }) { Text("Conferir YouTube Studio antes de nova tentativa") }
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        if (verified && editable) TextButton(onClick = { token = null; verified = false; message = "Verificação local encerrada. Para revogar o consentimento, use sua Conta Google." }) { Text("Encerrar verificação local") }
    }
}
