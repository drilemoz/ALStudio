package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.*
import java.net.URL
import javax.net.ssl.HttpsURLConnection

@Composable internal fun YouTubeVideosDialog(brandId: String, channelId: String, onDismiss: () -> Unit) {
    var busy by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = { if (!busy) onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().systemBarsPadding()) {
            YouTubeVideosPanel(brandId, channelId, Modifier.fillMaxSize(), onClose = onDismiss, onBusyChanged = { busy = it })
        }
    }
}

/** Shared by the channel tab and the legacy history entry. No nested vertical scrolling. */
@Composable internal fun YouTubeVideosPanel(brandId: String, channelId: String, modifier: Modifier = Modifier,
    enabled: Boolean = true, onClose: (() -> Unit)? = null, onCacheChanged: () -> Unit = {}, onBusyChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val store = remember(context) { YouTubeVideosStore(context) }
    val client = remember(context) { YouTubeVideosClient(YouTubeApiClient(context)) }
    val credentials = remember(context) { YouTubeCredentialStore(context) }
    val scope = rememberCoroutineScope()
    var rounds by remember { mutableStateOf(emptyList<YouTubeVideoRound>()) }
    var pending by remember { mutableStateOf<YouTubeVideoRound?>(null) }
    var busy by remember { mutableStateOf(false) }
    SideEffect { onBusyChanged(busy) }
    var ready by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf(false) }
    var erase by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<YouTubeVideo?>(null) }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(ChannelVideoSort.RECENT) }
    var filter by remember { mutableStateOf(ChannelVideoFilter.ALL) }
    var menu by remember { mutableStateOf(false) }
    var filterMenu by remember { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(0) }
    var thumbnails by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    var collecting by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(brandId, channelId) {
        try { rounds = withContext(Dispatchers.IO) { store.load(brandId, channelId) }; ready = true }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível ler o cache de vídeos. Use o histórico de vídeos nas configurações para recuperar." }
    }
    fun action(block: suspend () -> Unit) {
        if (busy) return
        busy = true; error = null
        job = scope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { error = e.message ?: "Falha na consulta." }
            catch (_: Exception) { error = "Não foi possível concluir a operação." }
            finally { busy = false; collecting = false }
        }
    }
    val latest = pending ?: rounds.lastOrNull()
    val visible = remember(latest, query, sort, filter) {
        ChannelVideoListRules.select(latest?.videos.orEmpty(), query, sort, filter, System.currentTimeMillis())
    }
    val pages = ChannelVideoListRules.pageCount(visible.size)
    val currentPage = page.coerceIn(0, pages - 1)
    val pageVideos = remember(visible, currentPage) { ChannelVideoListRules.page(visible, currentPage) }
    val listState = rememberLazyListState()
    LaunchedEffect(query, sort, filter, latest?.time) { page = 0 }
    LaunchedEffect(currentPage) { listState.scrollToItem(0) }
    // Explicit opt-in: only this page, sequential bounded HTTPS downloads, memory only.
    var images by remember(pageVideos, thumbnails) { mutableStateOf(emptyMap<String, androidx.compose.ui.graphics.ImageBitmap>()) }
    LaunchedEffect(pageVideos, thumbnails) {
        if (thumbnails) for (v in pageVideos) {
            val image = withContext(Dispatchers.IO) { loadYouTubeThumbnail(v.thumbnail)?.asImageBitmap() }
            if (image != null) images = images + (v.id to image)
        }
    }
    LazyColumn(modifier.padding(horizontal = 12.dp), state = listState,
        contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Vídeos do YouTube", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { confirm = true }, enabled = enabled && ready && !busy && pending == null) { Icon(Icons.Default.Refresh, "Atualizar lista pela API") }
                if (onClose != null) IconButton(onClick = onClose, enabled = !busy) { Icon(Icons.Default.Close, "Fechar") }
            }
            Text("YouTube Data API • totais cumulativos • — = indisponível", style = MaterialTheme.typography.labelSmall)
            Text("Apenas vídeos públicos; compartilhamentos não disponíveis nesta consulta.", style = MaterialTheme.typography.labelSmall)
            if (!ready && error == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (busy) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Consultando ou salvando… $count vídeos encontrados", style = MaterialTheme.typography.bodySmall)
                if (collecting) TextButton(onClick = { job?.cancel() }) { Text("Cancelar consulta") }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            latest?.let { r ->
                Text("${r.videos.size} vídeos públicos de ${r.scanned} IDs • ${statsDate(r.time)}", style = MaterialTheme.typography.bodySmall)
                if (r.hasMore) Text("Lista parcial: limite de 500 vídeos por coleta; existem outras páginas na API.", style = MaterialTheme.typography.bodySmall)
                if (r.scanned != r.videos.size) Text("Alguns vídeos não estão disponíveis publicamente.", style = MaterialTheme.typography.bodySmall)
            }
            pending?.let { r ->
                Text("Prévia não salva • confirme antes de sair ou trocar de conta.", color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { action { rounds = withContext(Dispatchers.IO) { store.append(brandId, channelId, r) }; pending = null; onCacheChanged() } }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Confirmar e salvar coleta") }
                    TextButton(onClick = { pending = null }, enabled = !busy) { Text("Descartar") }
                }
            }
            OutlinedTextField(query, { query = it.take(200); page = 0 }, label = { Text("Buscar título, descrição ou ID") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, null) }, trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = ""; page = 0 }) { Icon(Icons.Default.Close, "Limpar pesquisa") } })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) { Text(sort.label, maxLines = 1, overflow = TextOverflow.Ellipsis); Icon(Icons.Default.ExpandMore, "Ordenar") }
                    DropdownMenu(menu, { menu = false }) { ChannelVideoSort.entries.forEach { option -> DropdownMenuItem(text = { Text(option.label) }, onClick = { sort = option; page = 0; menu = false }) } }
                }
                Box(Modifier.weight(1f)) {
                    OutlinedButton(onClick = { filterMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(filter.label, maxLines = 1, overflow = TextOverflow.Ellipsis); Icon(Icons.Default.FilterList, "Filtrar") }
                    DropdownMenu(filterMenu, { filterMenu = false }) { ChannelVideoFilter.entries.forEach { option -> DropdownMenuItem(text = { Text(option.label) }, onClick = { filter = option; page = 0; filterMenu = false }) } }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${visible.size} resultados", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                FilterChip(selected = thumbnails, onClick = { thumbnails = !thumbnails }, label = { Text("Miniaturas") })
            }
            VideoPageControls(currentPage, pages) { page = it }
        }
        if (pageVideos.isEmpty()) item { Text(if (latest == null) "Nenhuma coleta salva. Toque em Atualizar para consultar." else "Nenhum vídeo corresponde aos filtros.") }
        items(pageVideos, key = { it.id }) { v ->
            ChannelVideoRow(v, images[v.id], thumbnails) { selected = v }
        }
        item {
            VideoPageControls(currentPage, pages) { page = it }
            Text("Histórico: até 10 coletas / 30 dias. Sem dados privados ou Gemini.", style = MaterialTheme.typography.bodySmall)
            if (onClose != null) TextButton(onClick = { erase = true }, enabled = enabled && !busy) { Text("Apagar histórico de vídeos") }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Consultar vídeos públicos?") },
        text = { Text("Consulta até 500 vídeos (10 páginas), em lotes de 50. Até 21 chamadas à API; usa a cota do Google Cloud. Não envia dados ao Gemini.") },
        confirmButton = { TextButton(onClick = { confirm = false; pending = null; count = 0; collecting = true; action {
            pending = withContext(Dispatchers.IO) { client.collect(credentials.read() ?: error("Configure a chave YouTube em Conexões de APIs."), channelId) { n -> withContext(Dispatchers.Main) { count = n } } }
        } }) { Text("Consultar") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
    if (erase) AlertDialog(onDismissRequest = { erase = false }, title = { Text("Apagar histórico de vídeos?") }, text = { Text("Remove somente os registros individuais desta marca.") },
        confirmButton = { TextButton(onClick = { erase = false; action { withContext(Dispatchers.IO) { store.clear(brandId) }; rounds = emptyList(); pending = null; ready = true; onCacheChanged() } }) { Text("Apagar") } },
        dismissButton = { TextButton(onClick = { erase = false }) { Text("Cancelar") } })
    selected?.let { v -> YouTubeVideoDetail(v, rounds, onDismiss = { selected = null }) }
}

@Composable private fun VideoPageControls(page: Int, pages: Int, onPage: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onPage(page - 1) }, enabled = page > 0) { Icon(Icons.Default.ChevronLeft, "Página anterior") }
        Text("Página ${page + 1} de $pages", style = MaterialTheme.typography.labelMedium)
        IconButton(onClick = { onPage(page + 1) }, enabled = page + 1 < pages) { Icon(Icons.Default.ChevronRight, "Próxima página") }
    }
}

@Composable private fun ChannelVideoRow(video: YouTubeVideo, image: androidx.compose.ui.graphics.ImageBitmap?, thumbnails: Boolean, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.width(96.dp).aspectRatio(16f / 9f).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                if (image != null) Image(image, "Miniatura do vídeo", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Icon(Icons.Default.PlayCircleOutline, if (thumbnails) "Miniatura indisponível ou carregando" else "Miniatura desativada")
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(video.title.ifBlank { video.id }, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (video.description.isNotBlank()) Text(video.description, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${video.publishedAt.take(10).ifBlank { "—" }} • ${ChannelVideoListRules.durationLabel(video.durationSeconds)} • Público", style = MaterialTheme.typography.labelSmall)
                Text("${statsNumber(video.views)} views • ${statsNumber(video.likes)} curtidas", style = MaterialTheme.typography.bodySmall)
                Text("${statsNumber(video.comments)} comentários", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable private fun YouTubeVideoDetail(video: YouTubeVideo, rounds: List<YouTubeVideoRound>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var showThumbnail by remember(video.id) { mutableStateOf(false) }
    var bitmap by remember(video.id) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(video.id, showThumbnail) {
        if (showThumbnail) bitmap = withContext(Dispatchers.IO) { loadYouTubeThumbnail(video.thumbnail)?.asImageBitmap() }
    }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Detalhes do vídeo") }, text = {
        LazyColumn(Modifier.heightIn(max = 440.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(video.title, fontWeight = FontWeight.Bold)
                Text("Publicado: ${video.publishedAt} • Duração: ${ChannelVideoListRules.durationLabel(video.durationSeconds)} • Público", style = MaterialTheme.typography.bodySmall)
                if (video.description.isNotBlank()) Text(video.description + if (video.description.length >= YouTubeVideoRules.MAX_DESCRIPTION_CHARS) "…" else "")
                Text("Views: ${statsNumber(video.views)}\nCurtidas: ${statsNumber(video.likes)}\nComentários: ${statsNumber(video.comments)}")
                if (video.thumbnail != null && !showThumbnail) TextButton(onClick = { showThumbnail = true }) { Text("Carregar miniatura") }
                bitmap?.let { Image(it, contentDescription = "Miniatura do vídeo", modifier = Modifier.fillMaxWidth().height(120.dp)) }
                if (showThumbnail && bitmap == null) Text("Miniatura ainda não disponível.", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.id}"))) } }) { Text("Abrir no YouTube") }
                HorizontalDivider(); Text("Histórico salvo", fontWeight = FontWeight.SemiBold)
            }
            items(rounds.asReversed(), key = { it.time }) { r ->
                r.videos.firstOrNull { it.id == video.id }?.let { old ->
                    Text("${statsDate(r.time)}\n${statsNumber(old.views)} views • ${statsNumber(old.likes)} curtidas • ${statsNumber(old.comments)} comentários", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } })
}

internal fun loadYouTubeThumbnail(raw: String?): android.graphics.Bitmap? = loadBoundedYouTubeImage(YouTubeVideoRules.thumbnail(raw.orEmpty()), maxDimension = 320)
internal fun loadYouTubeAvatar(raw: String?): android.graphics.Bitmap? = loadBoundedYouTubeImage(YouTubeApiRules.avatar(raw.orEmpty()))
private fun loadBoundedYouTubeImage(validated: String?, maxDimension: Int = 1024): android.graphics.Bitmap? = runCatching {
    val url = validated ?: return null
    val conn = URL(url).openConnection() as HttpsURLConnection
    try {
        conn.instanceFollowRedirects = false; conn.connectTimeout = 8000; conn.readTimeout = 8000
        if (conn.responseCode != 200) return null
        val bytes = conn.inputStream.use { input ->
            val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(4096)
            while (true) { val n = input.read(buffer); if (n < 0) break; if (out.size() + n > 256 * 1024) return null; out.write(buffer, 0, n) }
            out.toByteArray()
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth !in 1..1024 || bounds.outHeight !in 1..1024) return null
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxDimension) sample *= 2
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
    } finally { conn.disconnect() }
}.getOrNull()
