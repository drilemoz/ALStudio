package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
    val context = LocalContext.current
    val store = remember(context) { YouTubeVideosStore(context) }
    val client = remember(context) { YouTubeVideosClient(YouTubeApiClient(context)) }
    val credentials = remember(context) { YouTubeCredentialStore(context) }
    val scope = rememberCoroutineScope()
    var rounds by remember { mutableStateOf(emptyList<YouTubeVideoRound>()) }
    var pending by remember { mutableStateOf<YouTubeVideoRound?>(null) }
    var busy by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf(false) }
    var erase by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<YouTubeVideo?>(null) }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf("Recentes") }
    var menu by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    var collecting by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(brandId, channelId) {
        try { rounds = withContext(Dispatchers.IO) { store.load(brandId, channelId) }; ready = true }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível ler o cache de vídeos. Apague o cache para recuperar." }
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
    val visible = remember(latest, query, sort) {
        val filtered = latest?.videos.orEmpty().filter { it.title.contains(query, ignoreCase = true) || it.id.contains(query) }
        when (sort) {
            "Visualizações" -> filtered.sortedByDescending { it.views ?: -1 }
            "Curtidas" -> filtered.sortedByDescending { it.likes ?: -1 }
            "Comentários" -> filtered.sortedByDescending { it.comments ?: -1 }
            else -> filtered.sortedByDescending { it.publishedAt }
        }
    }
    Dialog(onDismissRequest = { if (!busy) onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().systemBarsPadding()) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Vídeos do YouTube", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss, enabled = !busy) { Text("Fechar") }
                }
                Text("YouTube Data API v3 • vídeos públicos • — = indisponível", style = MaterialTheme.typography.bodySmall)
                Button(onClick = { confirm = true }, enabled = ready && !busy, modifier = Modifier.fillMaxWidth()) { Text("Atualizar lista pela API") }
                if (busy) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Consultando ou salvando… $count vídeos encontrados", style = MaterialTheme.typography.bodySmall)
                    if (collecting) TextButton(onClick = { job?.cancel() }) { Text("Cancelar consulta") }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                latest?.let { r ->
                    Text("${r.videos.size} vídeos públicos retornados de ${r.scanned} IDs • ${statsDate(r.time)}", style = MaterialTheme.typography.bodySmall)
                    if (r.hasMore) Text("Lista parcial: limite de 500 vídeos por coleta. Existem outras páginas.", style = MaterialTheme.typography.bodySmall)
                    if (r.scanned != r.videos.size) Text("Alguns vídeos não estão disponíveis publicamente.", style = MaterialTheme.typography.bodySmall)
                }
                pending?.let { r ->
                    Button(onClick = { action { rounds = withContext(Dispatchers.IO) { store.append(brandId, channelId, r) }; pending = null } }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Confirmar e salvar coleta") }
                    TextButton(onClick = { pending = null }, enabled = !busy) { Text("Descartar coleta") }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(query, { query = it.take(200) }, label = { Text("Buscar vídeo") }, singleLine = true, modifier = Modifier.weight(1f))
                    Box { TextButton(onClick = { menu = true }) { Text(sort) }; DropdownMenu(menu, { menu = false }) {
                        listOf("Recentes", "Visualizações", "Curtidas", "Comentários").forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { sort = name; menu = false }) }
                    } }
                }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (visible.isEmpty()) item { Text(if (latest == null) "Nenhuma coleta salva." else "Nenhum vídeo encontrado.") }
                    items(visible, key = { it.id }) { v ->
                        OutlinedCard(onClick = { selected = v }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(v.title.ifBlank { v.id }, fontWeight = FontWeight.SemiBold)
                                Text(v.publishedAt.take(10), style = MaterialTheme.typography.bodySmall)
                                Text("${statsNumber(v.views)} views • ${statsNumber(v.likes)} curtidas")
                                Text("${statsNumber(v.comments)} comentários", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Text("Histórico: até 10 coletas / 30 dias. Sem dados privados ou Gemini.", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { erase = true }, enabled = !busy) { Text("Apagar histórico de vídeos") }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Consultar vídeos públicos?") },
        text = { Text("Consulta até 500 vídeos (10 páginas), em lotes de 50. Até 21 chamadas à API; usa a cota do Google Cloud. Não envia dados ao Gemini.") },
        confirmButton = { TextButton(onClick = { confirm = false; pending = null; count = 0; collecting = true; action {
            pending = withContext(Dispatchers.IO) { client.collect(credentials.read() ?: error("Configure a chave YouTube em Conexões de APIs."), channelId) { n -> withContext(Dispatchers.Main) { count = n } } }
        } }) { Text("Consultar") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
    if (erase) AlertDialog(onDismissRequest = { erase = false }, title = { Text("Apagar histórico de vídeos?") }, text = { Text("Remove somente os registros individuais desta marca.") },
        confirmButton = { TextButton(onClick = { erase = false; action { withContext(Dispatchers.IO) { store.clear(brandId) }; rounds = emptyList(); pending = null; ready = true } }) { Text("Apagar") } },
        dismissButton = { TextButton(onClick = { erase = false }) { Text("Cancelar") } })
    selected?.let { v -> YouTubeVideoDetail(v, rounds, onDismiss = { selected = null }) }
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
                Text("Publicado: ${video.publishedAt}", style = MaterialTheme.typography.bodySmall)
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

internal fun loadYouTubeThumbnail(raw: String?): android.graphics.Bitmap? = loadBoundedYouTubeImage(YouTubeVideoRules.thumbnail(raw.orEmpty()))
internal fun loadYouTubeAvatar(raw: String?): android.graphics.Bitmap? = loadBoundedYouTubeImage(YouTubeApiRules.avatar(raw.orEmpty()))
private fun loadBoundedYouTubeImage(validated: String?): android.graphics.Bitmap? = runCatching {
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
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } finally { conn.disconnect() }
}.getOrNull()
