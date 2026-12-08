package alsistemas.alstudio

import android.graphics.BitmapFactory
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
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
    enabled: Boolean = true, onClose: (() -> Unit)? = null, onCacheChanged: () -> Unit = {}, onBusyChanged: (Boolean) -> Unit = {}, cacheRevision: Int = 0) {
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
    var showHelp by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    var collecting by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(brandId, channelId, cacheRevision) {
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
    val listState = rememberLazyListState()
    LaunchedEffect(query, sort, filter, latest?.time) { listState.scrollToItem(0) }
    LazyColumn(modifier.padding(horizontal = 12.dp), state = listState,
        contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Vídeos (${visible.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { showHelp = true }) { Icon(Icons.Default.HelpOutline, "Informações sobre vídeos") }
                IconButton(onClick = {
                    if (onClose != null) confirm = true
                    else {
                        collecting = true
                        action {
                            val updated = withContext(Dispatchers.IO) {
                                val activeJob = coroutineContext[Job]!!
                                ChannelSyncCoordinator(context).refreshVideos(ChannelSyncTarget(brandId, channelId), false, true) { activeJob.isActive }
                            }
                            rounds = withContext(Dispatchers.IO) { store.load(brandId, channelId) }
                            if (updated) onCacheChanged() else error = "Consulta recente, em andamento ou indisponível."
                        }
                    }
                }, enabled = enabled && ready && !busy && pending == null) { Icon(Icons.Default.Refresh, "Atualizar lista pela API") }
                if (onClose != null) IconButton(onClick = onClose, enabled = !busy) { Icon(Icons.Default.Close, "Fechar") }
            }
            if (!ready && error == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (busy) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Consultando ou salvando… $count vídeos encontrados", style = MaterialTheme.typography.bodySmall)
                if (collecting) TextButton(onClick = { job?.cancel() }) { Text("Cancelar consulta") }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            latest?.let { r ->
                Text("Coleta de vídeos: ${statsDate(r.time)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.weight(1f), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Row(Modifier.heightIn(min = 48.dp).padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        BasicTextField(query, { query = it.take(200) }, singleLine = true,
                            modifier = Modifier.weight(1f).semantics { contentDescription = "Buscar título, descrição ou ID" },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorationBox = { inner ->
                                Box(Modifier.padding(vertical = 8.dp)) {
                                    if (query.isEmpty()) Text("Pesquisar vídeos", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    inner()
                                }
                            })
                        if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, "Limpar pesquisa", Modifier.size(18.dp)) }
                        else Spacer(Modifier.width(8.dp))
                    }
                }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.Sort, "Ordenar: ${sort.label}", tint = if (sort != ChannelVideoSort.RECENT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                    DropdownMenu(menu, { menu = false }) { ChannelVideoSort.entries.forEach { option -> DropdownMenuItem(text = { Text(option.label) }, onClick = { sort = option; menu = false }) } }
                }
                Box {
                    IconButton(onClick = { filterMenu = true }) { Icon(Icons.Default.FilterList, "Filtrar: ${filter.label}", tint = if (filter != ChannelVideoFilter.ALL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                    DropdownMenu(filterMenu, { filterMenu = false }) { ChannelVideoFilter.entries.forEach { option -> DropdownMenuItem(text = { Text(option.label) }, onClick = { filter = option; filterMenu = false }) } }
                }
            }
            Text("${sort.label} • ${filter.label} • ${visible.size} resultados", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (visible.isEmpty()) item { Text(if (latest == null) "Nenhuma coleta salva. Aguardando sincronização ou atualização manual." else "Nenhum vídeo corresponde aos filtros.") }
        items(visible, key = { it.id }) { v ->
            ChannelVideoRow(v) { selected = v }
        }
        item {
            if (onClose != null) TextButton(onClick = { erase = true }, enabled = enabled && !busy) { Text("Apagar histórico de vídeos") }
        }
    }
    if (showHelp) AlertDialog(onDismissRequest = { showHelp = false }, title = { Text("Sobre a lista de vídeos") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("YouTube Data API • vídeos públicos • totais cumulativos • compartilhamentos indisponíveis.")
            latest?.let { r -> Text("${r.videos.size} vídeos públicos de ${r.scanned} IDs • ${statsDate(r.time)}") }
            Text("Pesquisa local por título, descrição ou ID, inclusive hashtags. A lista rola continuamente pelos vídeos já coletados; não consulta a API durante a rolagem.")
            Text("A aba principal salva automaticamente coletas públicas conforme a sincronização configurada. O histórico permite revisão manual. Até 500 vídeos por coleta. Histórico: até 10 coletas / 30 dias. Sem dados privados ou Gemini. O título completo está nos detalhes.")
        } }, confirmButton = { TextButton(onClick = { showHelp = false }) { Text("Fechar") } })
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Consultar vídeos públicos?") },
        text = { Text("Consulta até 500 vídeos (10 páginas), em lotes de 50. Até 21 chamadas à API; usa a cota do Google Cloud. Não envia dados ao Gemini.") },
        confirmButton = { TextButton(onClick = { confirm = false; pending = null; count = 0; collecting = true; action {
            pending = withContext(Dispatchers.IO) { client.collect(credentials.read() ?: error("Configure a chave YouTube em Conexões de APIs."), channelId) { n -> withContext(Dispatchers.Main) { count = n } } }
        } }) { Text("Consultar") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
    if (erase) AlertDialog(onDismissRequest = { erase = false }, title = { Text("Apagar histórico de vídeos?") }, text = { Text("Remove os registros de vídeos desta marca e pausa a coleta automática de vídeos até uma nova atualização manual na aba ou reconfiguração da sincronização.") },
        confirmButton = { TextButton(onClick = { erase = false; action { withContext(Dispatchers.IO) { ChannelSyncStore(context).clearVideos(ChannelSyncTarget(brandId, channelId)) }; rounds = emptyList(); pending = null; ready = true; onCacheChanged() } }) { Text("Apagar") } },
        dismissButton = { TextButton(onClick = { erase = false }) { Text("Cancelar") } })
    selected?.let { v ->
        latest?.let { round ->
            YouTubeVideoDetail(brandId, channelId, round, v.id, pending != null, onDismiss = { selected = null })
        }
    }
}

@Composable private fun ChannelVideoRow(video: YouTubeVideo, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(7.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            ChannelThumbnail(video, Modifier.width(88.dp).aspectRatio(16f / 9f))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(ChannelVideoListRules.compactTitle(video), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${video.publishedAt.take(10).ifBlank { "—" }} • ${ChannelVideoListRules.durationLabel(video.durationSeconds)} • Público", style = MaterialTheme.typography.labelSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    VideoMetric(Icons.Default.Visibility, "Visualizações", video.views, Modifier.weight(1f))
                    VideoMetric(Icons.Default.ThumbUp, "Curtidas", video.likes, Modifier.weight(1f))
                    VideoMetric(Icons.Default.ChatBubbleOutline, "Comentários", video.comments, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable private fun VideoMetric(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: Long?, modifier: Modifier = Modifier) {
    Row(modifier.semantics { contentDescription = "$label: ${statsNumber(value)}" }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(icon, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(ChannelVideoListRules.compactCount(value), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

internal fun loadYouTubeAvatar(raw: String?): android.graphics.Bitmap? = loadBoundedYouTubeImage(YouTubeApiRules.avatar(raw.orEmpty()))
internal fun loadBoundedYouTubeImage(validated: String?, maxDimension: Int = 1024): android.graphics.Bitmap? = runCatching {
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
