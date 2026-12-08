package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable internal fun FacebookReelPublicationDialog(accountId: String, profile: StatsProfile,
    initialSource: ChannelUploadSource? = null, initialTitle: String = "", initialDescription: String = "", initialHashtags: String = "",
    onAttempted: () -> Unit = {}, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { StatisticsStore(context) }
    val credential = remember(context, accountId) { FacebookCredentialStore(context, accountId) }
    val client = remember(context) { FacebookReelUploadClient(context.contentResolver) }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<String?>(null) }
    var token by remember { mutableStateOf("") }
    var verified by remember { mutableStateOf<FacebookPage?>(null) }
    var source by remember { mutableStateOf(initialSource) }
    var title by remember { mutableStateOf(initialTitle) }; var description by remember { mutableStateOf(initialDescription) }; var hashtags by remember { mutableStateOf(initialHashtags) }
    var ai by remember { mutableStateOf<Boolean?>(null) }
    var busy by remember { mutableStateOf(true) }; var attempted by remember { mutableStateOf(false) }; var reviewing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }; var sessionId by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(0L) }; var job by remember { mutableStateOf<Job?>(null) }
    val draft = FacebookReelDraft(title, description, hashtags, ai)
    fun binding(): String? {
        val current = store.loadBrands().singleOrNull { it.id == accountId }?.profiles?.get(StatsPlatform.FACEBOOK)
        if (current != profile) return null
        return FacebookReelRules.pageFromProfile(profile, credential.read())
    }
    LaunchedEffect(accountId, profile) {
        try { page = withContext(Dispatchers.IO) { binding() } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { message = "Não foi possível recuperar o vínculo da Página." }
        finally { busy = false }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && !busy && !attempted) {
            busy = true; scope.launch {
                try { source = withContext(Dispatchers.IO) { readChannelUploadSource(context.contentResolver, uri) }; message = null }
                catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "Arquivo indisponível ou inválido." }
                finally { busy = false }
            }
        }
    }
    fun verify() {
        val id = page ?: return; val secret = token
        if (busy || attempted || reviewing) return
        busy = true; verified = null; message = null
        scope.launch {
            try { verified = withContext(Dispatchers.IO) { check(binding() == id); FacebookGraphClient.page(secret, id) } }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { message = "Identidade não confirmada. Confira o token da Página e suas permissões." }
            finally { busy = false }
        }
    }
    fun execute() {
        val id = page ?: return; val file = source ?: return; val secret = token; val reviewed = draft
        if (busy || attempted || !reviewing || verified?.id != id || !reviewed.valid() || !FacebookReelRules.validFile(file.size, file.mime)) return
        reviewing = false; attempted = true; busy = true; message = null; onAttempted()
        job = scope.launch {
            try {
                val video = withContext(Dispatchers.IO) {
                    check(readChannelUploadSource(context.contentResolver, file.uri) == file)
                    client.upload(id, secret, file, reviewed,
                        progress = { bytes -> withContext(Dispatchers.Main) { sent = bytes } },
                        onSession = { videoId -> withContext(Dispatchers.Main) { sessionId = videoId } },
                        verifyBinding = { check(binding() == id) })
                }
                sessionId = video; message = "Finalização aceita pela Meta. Confira processamento e visibilidade no painel da Página."
            } catch (e: CancellationException) { message = "Envio interrompido. Confira o painel da Página antes de repetir."; throw e }
            catch (_: Exception) { message = "Resultado não confirmado. Confira permissões, formato e painel da Página antes de repetir." }
            finally { token = ""; verified = null; busy = false; job = null }
        }
    }
    StatsCompactDialog("Publicar Reel • Facebook", onDismiss, busy, help = {
        Text("Integração experimental para Páginas, não perfis pessoais. Gere um token de Página autorizado para publicação (pages_manage_posts, pages_read_engagement, pages_show_list e permissões adicionais exigidas pela Meta). A conta precisa ter tarefa de criação de conteúdo. Pode exigir App Review e acesso avançado. A verificação de identidade não comprova permissão de escrita. Não cole App Secret.")
        TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://developers.facebook.com/tools/explorer/"))) } }) { Text("Graph API Explorer") }
    }) {
        Text(profile.name, style = MaterialTheme.typography.titleMedium)
        Text("Experimental • Reel público • API ${FacebookReelRules.VERSION}")
        val id = page
        if (id == null) Text("Vincule primeiro o ID da Página em Facebook Insights ou cadastre a URL com ID numérico.")
        else StatsCopyValue("ID da Página", id)
        if (!attempted) {
            StatsPasteField(token, { if (it.length <= 4096) { token = it; verified = null } }, "Token de publicação da Página", enabled = !busy && !reviewing, secret = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
            OutlinedButton(onClick = { verify() }, enabled = !busy && !reviewing && id != null && runCatching { FacebookGraphRules.token(token) }.isSuccess) { Text("Verificar identidade") }
            verified?.let { Text("Página confirmada: ${it.name} • ${it.id}") }
            OutlinedButton(onClick = { picker.launch(arrayOf("video/mp4")) }, enabled = !busy && !reviewing) { Text("Selecionar MP4") }
            source?.let { file ->
                Text("${file.name} • ${file.size / 1024} KiB")
                if (!FacebookReelRules.validFile(file.size, file.mime)) Text("Escolha um MP4 de até 1 GiB.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(file.uri, file.mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) } }, enabled = !busy && !reviewing) { Text("Visualizar") }
            }
            OutlinedTextField(title, { title = it }, label = { Text("Título (até 100 caracteres)") }, enabled = !busy && !reviewing, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Descrição") }, enabled = !busy && !reviewing, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(hashtags, { hashtags = it }, label = { Text("Hashtags") }, enabled = !busy && !reviewing, modifier = Modifier.fillMaxWidth())
            Text("Vídeo criado com IA?")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(true,false).forEach { value -> FilterChip(selected = ai == value, onClick = { ai = value }, enabled = !busy && !reviewing, label = { Text(if (value) "Sim" else "Não") }) } }
            Text("O Reel será solicitado como público. O token fica somente nesta janela. Revise o formato e as políticas da Meta.")
            Button(onClick = { reviewing = true }, enabled = !busy && !reviewing && verified != null && draft.valid() && source?.let { FacebookReelRules.validFile(it.size,it.mime) } == true, modifier = Modifier.fillMaxWidth()) { Text("Revisar publicação") }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (attempted) { Text("Transferência: $sent / ${source?.size ?: 0L} bytes"); job?.let { activeJob -> TextButton(onClick = { activeJob.cancel() }) { Text("Cancelar envio") } } }
        sessionId?.let { StatsCopyValue("ID do Reel (não confirma publicação)", it) }
        message?.let { Text(it) }
    }
    if (reviewing) AlertDialog(onDismissRequest = { reviewing = false }, title = { Text("Publicar Reel público?") }, text = {
        Column { Text("Página: ${verified?.name} • $page"); Text("Arquivo: ${source?.name}"); Text("Título: ${draft.title}"); Text(draft.text); Text("Criado com IA: ${if (ai == true) "Sim" else "Não"}") }
    }, confirmButton = { Button(onClick = { execute() }) { Text("Confirmar e publicar") } }, dismissButton = { TextButton(onClick = { reviewing = false }) { Text("Voltar") } })
}
