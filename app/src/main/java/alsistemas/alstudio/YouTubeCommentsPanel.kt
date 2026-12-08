package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

/** Temporary public reading session with explicit action dialog, disposed when leaving the account or tab. */
@Composable internal fun YouTubeCommentsPanel(channelId: String, videos: List<YouTubeVideo>, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val context = LocalContext.current
    val client = remember(context) { YouTubeCommentsClient(YouTubeApiClient(context)) }
    val credentials = remember(context) { YouTubeCredentialStore(context) }
    val scope = rememberCoroutineScope()
    var videoId by remember(channelId) { mutableStateOf<String?>(null) }
    var chosenTitle by remember(channelId) { mutableStateOf<String?>(null) }
    var chooser by remember { mutableStateOf(false) }
    var videoQuery by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(ChannelCommentSort.RECENT) }
    var sortMenu by remember { mutableStateOf(false) }
    var noReplies by remember { mutableStateOf(false) }
    var rows by remember(channelId) { mutableStateOf(emptyList<ChannelComment>()) }
    var next by remember(channelId) { mutableStateOf<String?>(null) }
    var seen by remember(channelId) { mutableStateOf(emptySet<String>()) }
    var pages by remember(channelId) { mutableIntStateOf(0) }
    var skipped by remember(channelId) { mutableIntStateOf(0) }
    var last by remember(channelId) { mutableLongStateOf(0L) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    var actionComment by remember { mutableStateOf<ChannelComment?>(null) }
    val titles = remember(videos) { videos.associate { it.id to it.title } }
    val visible = remember(rows, query, sort, noReplies, titles) { ChannelCommentRules.select(rows, query, sort, noReplies, titles) }
    fun reset() { rows = emptyList(); next = null; seen = emptySet(); pages = 0; skipped = 0; last = 0; error = null }
    fun choose(id: String?, title: String?) { if (!busy && videoId != id) { videoId = id; chosenTitle = title; reset() }; chooser = false }
    fun fetch(more: Boolean) {
        if (busy || !enabled || (more && (next == null || pages >= ChannelCommentRules.MAX_PAGES))) return
        val requestedVideo = videoId
        val token = if (more) next else null
        busy = true; error = null
        job = scope.launch {
            try {
                val page = withContext(Dispatchers.IO) {
                    val key = credentials.read() ?: throw IllegalStateException("Configure a chave YouTube Data API na engrenagem.")
                    client.page(key, channelId, requestedVideo, token)
                }
                ensureActive()
                if (videoId != requestedVideo) return@launch
                val prior = if (more) seen else emptySet()
                val visited = if (token != null) prior + token else prior
                check(page.next == null || page.next !in visited) { "Paginação repetida pelo YouTube." }
                rows = ((if (more) rows else emptyList()) + page.items).distinctBy { it.id }
                seen = visited; next = page.next; pages = if (more) pages + 1 else 1
                skipped = (if (more) skipped else 0) + page.skipped
                last = System.currentTimeMillis()
            } catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { error = e.message ?: "Consulta indisponível." }
            catch (_: Exception) { error = "Não foi possível consultar os comentários." }
            finally { busy = false }
        }
    }
    LaunchedEffect(channelId, videoId, enabled) {
        if (enabled && last == 0L) fetch(false)
    }
    LazyColumn(modifier.fillMaxWidth().padding(horizontal = 12.dp), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("Comentários públicos", fontWeight = FontWeight.SemiBold); Text("YouTube • leitura e ações autorizadas", style = MaterialTheme.typography.labelSmall) }
                IconButton(onClick = { fetch(false) }, enabled = enabled && !busy) { Icon(Icons.Default.Refresh, "Consultar comentários") }
                if (busy) TextButton(onClick = { job?.cancel() }) { Text("Cancelar") }
            }
            OutlinedButton(onClick = { videoQuery = ""; chooser = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(chosenTitle ?: "Todos os vídeos do canal", Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Default.ExpandMore, "Selecionar publicação")
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (last == 0L) Text("Carregamento automático com a chave configurada. Respostas exigem autorização e confirmação.", style = MaterialTheme.typography.bodySmall)
            else Text("Última consulta: ${statsDate(last)} • ${rows.size} comentários carregados", style = MaterialTheme.typography.labelSmall)
            OutlinedTextField(value = query, onValueChange = { query = it.take(300) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Pesquisar nos carregados") }, leadingIcon = { Icon(Icons.Default.Search, null) })
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box { TextButton(onClick = { sortMenu = true }) { Text(sort.label); Icon(Icons.Default.ExpandMore, null) }
                    DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) { ChannelCommentSort.entries.forEach { option -> DropdownMenuItem(text = { Text(option.label) }, onClick = { sort = option; sortMenu = false }) } }
                }
                FilterChip(selected = noReplies, onClick = { noReplies = !noReplies }, label = { Text("Sem respostas") })
            }
            if (noReplies) Text("Sem nenhuma resposta pública informada pela API; não verifica se o proprietário respondeu.", style = MaterialTheme.typography.labelSmall)
            if (pages > 0) Text("${visible.size} exibidos • ${pages} página(s) consultada(s)", style = MaterialTheme.typography.labelSmall)
            if (skipped > 0) Text("$skipped registro(s) descartado(s): sem vídeo válido, fora do canal ou duplicado.", style = MaterialTheme.typography.labelSmall)
            if (pages > 0 && visible.isEmpty()) Text("Nenhum comentário correspondente entre os registros carregados.")
        }
        items(visible, key = { it.id }) { c ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(c.author.ifBlank { "Autor indisponível" }, fontWeight = FontWeight.SemiBold)
                    val published = runCatching { java.time.Instant.parse(c.publishedAt).toEpochMilli() }.getOrNull()
                    Text(published?.let(::statsDate) ?: "Data indisponível", style = MaterialTheme.typography.labelSmall)
                    Text(titles[c.videoId]?.takeIf { it.isNotBlank() } ?: "Vídeo: ${c.videoId}", style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    SelectionContainer { Text(c.text.ifBlank { "Texto indisponível" }, style = MaterialTheme.typography.bodyMedium) }
                    Text("${statsNumber(c.likes)} curtidas • ${statsNumber(c.replies)} respostas públicas", style = MaterialTheme.typography.labelSmall)
                    TextButton(onClick = { actionComment = c }, enabled = enabled && !busy) { Text("Respostas e moderação") }
                    if (videoId == null) TextButton(onClick = { choose(c.videoId, titles[c.videoId] ?: "Vídeo: ${c.videoId}") }, enabled = !busy) { Text("Ver comentários deste vídeo") }
                }
            }
        }
        item {
            if (next != null && pages < ChannelCommentRules.MAX_PAGES) OutlinedButton(onClick = { fetch(true) }, enabled = enabled && !busy, modifier = Modifier.fillMaxWidth()) { Text("Carregar próxima página") }
            if (next != null && pages >= ChannelCommentRules.MAX_PAGES) Text("Limite de 250 comentários por sessão de consulta. Existem mais registros na API.", style = MaterialTheme.typography.bodySmall)
            if (pages > 0 && next == null) Text("Fim das páginas retornadas pela API.", style = MaterialTheme.typography.labelSmall)
        }
    }
    actionComment?.let { selected ->
        key(selected.id) { YouTubeCommentActionsDialog(channelId, selected, enabled && !busy, onDismiss = { actionComment = null }, onChanged = { rejected ->
            if (rejected) rows = rows.filterNot { it.id == selected.id }
            else rows = rows.map { if (it.id == selected.id) it.copy(replies = null) else it }
        }) }
    }
    if (chooser) AlertDialog(onDismissRequest = { chooser = false }, title = { Text("Escolher publicação") }, text = {
        Column {
            OutlinedTextField(value = videoQuery, onValueChange = { videoQuery = it.take(300) }, singleLine = true, label = { Text("Buscar vídeo salvo") })
            TextButton(onClick = { choose(null, null) }) { Text("Todos os vídeos do canal") }
            if (videos.isEmpty()) Text("Atualize e salve a lista na aba Vídeos para selecionar uma publicação, ou escolha a partir de um comentário carregado.")
            LazyColumn(Modifier.heightIn(max = 280.dp)) {
                items(videos.distinctBy { it.id }.filter { it.title.contains(videoQuery, ignoreCase = true) || it.id.contains(videoQuery) }, key = { it.id }) { v ->
                    TextButton(onClick = { choose(v.id, v.title.ifBlank { v.id }) }, modifier = Modifier.fillMaxWidth()) { Text(v.title.ifBlank { v.id }, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }, confirmButton = { TextButton(onClick = { chooser = false }) { Text("Fechar") } })
}
