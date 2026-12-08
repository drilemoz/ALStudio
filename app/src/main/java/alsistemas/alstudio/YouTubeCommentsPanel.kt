package alsistemas.alstudio

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

/** Temporary public reading session with explicit action dialog, disposed when leaving the account or tab. */
@Composable internal fun YouTubeCommentsPanel(channelId: String, videos: List<YouTubeVideo>, modifier: Modifier = Modifier, enabled: Boolean = true, refreshRequest: Int = 0) {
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
    var filterMenu by remember { mutableStateOf(false) }
    var help by remember { mutableStateOf(false) }
    var repliedHere by remember(channelId) { mutableStateOf(emptySet<String>()) }
    val listState = rememberLazyListState()
    var rows by remember(channelId) { mutableStateOf(emptyList<ChannelComment>()) }
    var next by remember(channelId) { mutableStateOf<String?>(null) }
    var seen by remember(channelId) { mutableStateOf(emptySet<String>()) }
    var pages by remember(channelId) { mutableIntStateOf(0) }
    var skipped by remember(channelId) { mutableIntStateOf(0) }
    var last by remember(channelId) { mutableLongStateOf(0L) }
    var busy by remember { mutableStateOf(false) }
    var autoPaging by remember(channelId) { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    var actionComment by remember { mutableStateOf<ChannelComment?>(null) }
    val videosById = remember(videos) { videos.associateBy { it.id } }
    val titles = remember(videos) { videos.associate { it.id to it.title } }
    val visible = remember(rows, query, sort, noReplies, titles, repliedHere) {
        ChannelCommentRules.select(rows, query, sort, noReplies, titles, repliedHere)
    }
    fun reset() { rows = emptyList(); next = null; seen = emptySet(); pages = 0; skipped = 0; last = 0; error = null }
    fun choose(id: String?, title: String?) { if (!busy && videoId != id) { videoId = id; chosenTitle = title; reset() }; chooser = false }
    fun fetch(more: Boolean) {
        if (busy || !enabled || (more && (next == null || pages >= ChannelCommentRules.MAX_PAGES))) return
        if (!more) autoPaging = true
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
    var handledRefresh by remember(channelId) { mutableIntStateOf(refreshRequest) }
    LaunchedEffect(refreshRequest, enabled, busy) {
        if (enabled && !busy && handledRefresh != refreshRequest) {
            handledRefresh = refreshRequest
            fetch(false)
        }
    }
    LaunchedEffect(videoId, query, sort, noReplies) { listState.scrollToItem(0) }
    LazyColumn(modifier.fillMaxWidth().padding(horizontal = 10.dp), state = listState, contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Comentários", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { help = true }) { Icon(Icons.Default.HelpOutline, "Sobre comentários") }
                IconButton(onClick = { fetch(false) }, enabled = enabled && !busy) { Icon(Icons.Default.Refresh, "Consultar comentários") }
                if (busy) IconButton(onClick = { autoPaging = false; job?.cancel() }) { Icon(Icons.Default.Close, "Cancelar consulta") }
            }
            TextButton(onClick = { videoQuery = ""; chooser = true }, enabled = !busy, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp)) {
                if (videoId == null) Icon(Icons.Default.VideoLibrary, null, Modifier.size(24.dp))
                else ChannelThumbnail(videoId?.let { videosById[it] }, Modifier.size(width = 44.dp, height = 26.dp))
                Spacer(Modifier.width(6.dp))
                Text(videoId?.let { videosById[it]?.let(ChannelVideoListRules::compactTitle) } ?: chosenTitle ?: "Todos os vídeos do canal", Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Default.ExpandMore, "Selecionar publicação")
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.weight(1f), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Row(Modifier.heightIn(min = 48.dp).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        BasicTextField(query, { query = it.take(300) }, singleLine = true, modifier = Modifier.weight(1f).semantics { contentDescription = "Pesquisar comentários carregados" },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface), cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorationBox = { inner -> Box { if (query.isEmpty()) Text("Pesquisar comentários", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis); inner() } })
                        if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, "Limpar pesquisa", Modifier.size(18.dp)) }
                        else Spacer(Modifier.width(8.dp))
                    }
                }
                Box {
                    IconButton(onClick = { sortMenu = true }) { Icon(Icons.Default.Sort, "Ordenar: ${sort.label}") }
                    DropdownMenu(sortMenu, { sortMenu = false }) { ChannelCommentSort.entries.forEach { option -> DropdownMenuItem(text = { Text(option.label) }, onClick = { sort = option; sortMenu = false }) } }
                }
                Box {
                    IconButton(onClick = { filterMenu = true }) { Icon(Icons.Default.FilterList, if (noReplies) "Filtro: sem respostas públicas" else "Filtro: todos", tint = if (noReplies) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                    DropdownMenu(filterMenu, { filterMenu = false }) {
                        DropdownMenuItem(text = { Text("Todos") }, onClick = { noReplies = false; filterMenu = false })
                        DropdownMenuItem(text = { Text("Sem respostas públicas") }, onClick = { noReplies = true; filterMenu = false })
                    }
                }
            }
            Text("${visible.size}/${rows.size} • ${sort.label}${if (noReplies) " • Sem respostas públicas" else ""}", style = MaterialTheme.typography.labelSmall)
            if (last > 0L) Text("Consulta: ${statsDate(last)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (pages > 0 && visible.isEmpty()) Text("Nenhum comentário correspondente entre os registros carregados.")
        }
        items(visible, key = { it.id }) { c ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CommentAuthorAvatar(c)
                        Column(Modifier.weight(1f)) {
                            Text(c.author.ifBlank { "Autor indisponível" }, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val published = runCatching { java.time.Instant.parse(c.publishedAt).toEpochMilli() }.getOrNull()
                            Text(published?.let(::statsDate) ?: "Data indisponível", style = MaterialTheme.typography.labelSmall)
                        }
                        if (c.id in repliedHere) Icon(Icons.Default.CheckCircle, "Respondido por você nesta sessão", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                    SelectionContainer { Text(c.text.ifBlank { "Texto indisponível" }, style = MaterialTheme.typography.bodyMedium) }
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChannelThumbnail(videosById[c.videoId], Modifier.size(width = 56.dp, height = 32.dp))
                            Column(Modifier.weight(1f)) {
                                Text("No vídeo", style = MaterialTheme.typography.labelSmall)
                                Text(videosById[c.videoId]?.let(ChannelVideoListRules::compactTitle) ?: "Título indisponível", style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.ThumbUp, "Curtidas", Modifier.size(14.dp)); Text(statsNumber(c.likes), style = MaterialTheme.typography.labelSmall)
                        Icon(Icons.Default.Comment, "Respostas públicas", Modifier.size(14.dp)); Text(statsNumber(c.replies), style = MaterialTheme.typography.labelSmall)
                        if (c.id in repliedHere) Text("Respondido nesta sessão", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { actionComment = c }, enabled = enabled && !busy, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) { Text("Responder", maxLines = 1) }
                        if (videoId == null) TextButton(onClick = { choose(c.videoId, titles[c.videoId] ?: "Vídeo selecionado") }, enabled = !busy, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) { Text("Ver comentários", maxLines = 1) }
                    }
                }
            }
        }
        item {
            if (next != null && pages < ChannelCommentRules.MAX_PAGES && query.isBlank() && !noReplies && visible.isNotEmpty() && error == null && enabled && !busy && autoPaging) {
                LaunchedEffect(next, videoId) { if (!busy) fetch(true) }
            }
            if (next != null && pages < ChannelCommentRules.MAX_PAGES) OutlinedButton(onClick = { autoPaging = true; fetch(true) }, enabled = enabled && !busy, modifier = Modifier.fillMaxWidth()) { Text("Carregar próxima página") }
            if (next != null && pages >= ChannelCommentRules.MAX_PAGES) Text("Limite de 250 comentários por sessão de consulta. Existem mais registros na API.", style = MaterialTheme.typography.bodySmall)
            if (pages > 0 && next == null) Text("Fim das páginas retornadas pela API.", style = MaterialTheme.typography.labelSmall)
        }
    }
    actionComment?.let { selected ->
        key(selected.id) { YouTubeCommentActionsDialog(channelId, selected, enabled && !busy, onDismiss = { actionComment = null }, onChanged = { rejected ->
            if (rejected) rows = rows.filterNot { it.id == selected.id }
            else { repliedHere = repliedHere + selected.id; rows = rows.map { if (it.id == selected.id) it.copy(replies = null) else it } }
        }, video = videosById[selected.videoId]) }
    }
    if (help) AlertDialog(onDismissRequest = { help = false }, title = { Text("Sobre os comentários") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Comentários públicos do YouTube. A primeira página é consultada automaticamente; ao rolar sem filtros, até cinco páginas de 50 registros podem ser consultadas. A pesquisa atua nos registros carregados.")
            Text("Sem respostas públicas: nenhuma resposta informada pela API. Não verifica o autor das respostas anteriores. O selo de resposta confirma apenas ações realizadas nesta sessão.")
            Text("Miniaturas dependem dos vídeos coletados. Fotos dos autores são públicas e mantidas temporariamente em memória. Responder e moderar exige autorização e confirmação.")
            Text("${pages} página(s) consultada(s) • $skipped registro(s) descartado(s)")
        }
    }, confirmButton = { TextButton(onClick = { help = false }) { Text("Fechar") } })
    if (chooser) AlertDialog(onDismissRequest = { chooser = false }, title = { Text("Escolher publicação") }, text = {
        Column {
            OutlinedTextField(value = videoQuery, onValueChange = { videoQuery = it.take(300) }, singleLine = true, label = { Text("Buscar vídeo salvo") })
            TextButton(onClick = { choose(null, null) }) { Text("Todos os vídeos do canal") }
            if (videos.isEmpty()) Text("Atualize e salve a lista na aba Vídeos para selecionar uma publicação, ou escolha a partir de um comentário carregado.")
            LazyColumn(Modifier.heightIn(max = 280.dp)) {
                items(videos.distinctBy { it.id }.filter { it.title.contains(videoQuery, ignoreCase = true) || it.id.contains(videoQuery) }, key = { it.id }) { v ->
                    TextButton(onClick = { choose(v.id, v.title.ifBlank { v.id }) }, modifier = Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { ChannelThumbnail(v, Modifier.size(width = 52.dp, height = 30.dp)); Text(ChannelVideoListRules.compactTitle(v), Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis) } }
                }
            }
        }
    }, confirmButton = { TextButton(onClick = { chooser = false }) { Text("Fechar") } })
}

@Composable internal fun CommentAuthorAvatar(comment: ChannelComment) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, comment.avatar) {
        value = null
        if (comment.avatar != null) value = ChannelThumbnailCache.avatar(comment.avatar)
    }
    Surface(Modifier.size(32.dp), shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
        Box(contentAlignment = Alignment.Center) {
            val image = bitmap
            if (image != null) Image(remember(image) { image.asImageBitmap() }, null, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
            else Text(comment.author.trimStart('@').take(1).uppercase().ifBlank { "?" }, style = MaterialTheme.typography.labelMedium)
        }
    }
}
