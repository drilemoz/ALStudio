package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Read-only, shared by the list, legacy history entry and recent publications. */
@Composable internal fun YouTubeVideoDetail(brandId: String, channelId: String, round: YouTubeVideoRound,
    videoId: String, preview: Boolean, onDismiss: () -> Unit) {
    var now by remember(brandId, channelId, videoId, round.time) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(brandId, channelId, videoId, round.time) {
        while (true) { delay(30_000); now = System.currentTimeMillis() }
    }
    val current = remember(round, channelId, videoId, now) { ChannelVideoDetailRules.observation(round, channelId, videoId, now) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().systemBarsPadding()) {
            Column {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.ArrowBack, "Voltar") }
                    Text("Detalhes da publicação", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                }
                HorizontalDivider()
                if (current == null) Text("Registro indisponível ou expirado. Volte à lista e atualize a coleta.", Modifier.padding(12.dp))
                else key(brandId, channelId, videoId, round.time, preview) {
                    VideoDetailContent(brandId, channelId, current, preview, now, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable private fun VideoDetailContent(brandId: String, channelId: String, current: ChannelVideoObservation,
    preview: Boolean, now: Long, modifier: Modifier) {
    val context = LocalContext.current
    val video = current.video
    var rounds by remember { mutableStateOf(emptyList<YouTubeVideoRound>()) }
    var loaded by remember { mutableStateOf(false) }
    var historyError by remember { mutableStateOf(false) }
    var externalError by remember { mutableStateOf(false) }
    LaunchedEffect(brandId, channelId) {
        try { rounds = withContext(Dispatchers.IO) { YouTubeVideosStore(context).load(brandId, channelId) } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { historyError = true }
        finally { loaded = true }
    }
    val history = remember(rounds, channelId, video.id, now) { ChannelVideoDetailRules.history(rounds, channelId, video.id, now) }
    val link = ChannelVideoDetailRules.watchUrl(video.id)
    LazyColumn(modifier.fillMaxWidth().padding(horizontal = 12.dp), contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            VideoDetailThumbnail(video)
            Text(video.title.ifBlank { video.id }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("YouTube • Público na coleta", style = MaterialTheme.typography.labelMedium)
            Text("Publicado: ${video.publishedAt.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
            Text("Duração: ${ChannelVideoListRules.durationLabel(video.durationSeconds)}", style = MaterialTheme.typography.bodySmall)
            Text(if (preview) "Prévia não salva • ${statsDate(current.time)}" else "Coleta oficial salva • ${statsDate(current.time)}",
                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        }
        item {
            Text("Métricas cumulativas", fontWeight = FontWeight.SemiBold)
            VideoDetailMetrics(video)
            Text("Totais do vídeo na data da coleta; — = indisponível. Não são métricas do período. Compartilhamentos não disponíveis nesta API.", style = MaterialTheme.typography.bodySmall)
        }
        item {
            if (link != null) {
                Button(onClick = {
                    externalError = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }.isFailure
                }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.OpenInNew, null); Spacer(Modifier.width(8.dp)); Text("Abrir no YouTube") }
                if (externalError) Text("Não foi possível abrir o vídeo. Copie o link abaixo.", color = MaterialTheme.colorScheme.error)
                StatsCopyValue("Link da publicação", link)
            }
            StatsCopyValue("ID do vídeo", video.id)
        }
        item {
            HorizontalDivider()
            Text("Descrição", fontWeight = FontWeight.SemiBold)
            if (video.description.isBlank()) Text("Descrição vazia ou indisponível no cache.", style = MaterialTheme.typography.bodySmall)
            else SelectionContainer { Text(video.description) }
            if (video.description.length >= YouTubeVideoRules.MAX_DESCRIPTION_CHARS) Text("Trecho armazenado (até 1.000 caracteres). Consulte a publicação original para ver mais.", style = MaterialTheme.typography.bodySmall)
        }
        item {
            HorizontalDivider()
            Text("Histórico salvo • ${history.size} coletas", fontWeight = FontWeight.SemiBold)
            Text("Até 10 coletas / 30 dias. Somente registros deste canal e vídeo; sem estimativas ou diferenças calculadas.", style = MaterialTheme.typography.bodySmall)
            if (preview) Text("A prévia acima não integra o histórico até confirmação na lista.", style = MaterialTheme.typography.bodySmall)
            if (!loaded) LinearProgressIndicator(Modifier.fillMaxWidth())
            else if (historyError) Text("Não foi possível ler o histórico salvo.", color = MaterialTheme.colorScheme.error)
            else if (history.isEmpty()) Text("Nenhuma coleta salva para esta publicação.")
        }
        items(history, key = { it.time }) { sample ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(statsDate(sample.time), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                    Text("${statsNumber(sample.video.views)} visualizações • ${statsNumber(sample.video.likes)} curtidas • ${statsNumber(sample.video.comments)} comentários", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable private fun VideoDetailMetrics(video: YouTubeVideo) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Visualizações" to video.views, "Curtidas" to video.likes, "Comentários" to video.comments).forEach { (label, count) ->
            OutlinedCard(Modifier.weight(1f)) {
                Column(Modifier.padding(8.dp)) {
                    Text(label, style = MaterialTheme.typography.labelSmall)
                    Text(statsNumber(count), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable private fun VideoDetailThumbnail(video: YouTubeVideo) {
    var attempt by remember(video.id, video.thumbnail) { mutableIntStateOf(if (video.thumbnail != null) 1 else 0) }
    var loading by remember(video.id, video.thumbnail) { mutableStateOf(video.thumbnail != null) }
    var image by remember(video.id, video.thumbnail) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(video.id, video.thumbnail, attempt) {
        if (attempt > 0) {
            loading = true
            try { image = withContext(Dispatchers.IO) { loadYouTubeThumbnail(video.thumbnail, maxDimension = 640)?.asImageBitmap() } }
            finally { loading = false }
        }
    }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f), contentAlignment = Alignment.Center) {
            val bitmap = image
            when {
                bitmap != null -> Image(bitmap, "Miniatura da publicação", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                loading -> CircularProgressIndicator()
                video.thumbnail != null -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Miniatura indisponível no momento", style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { attempt++ }) { Text("Tentar carregar novamente") }
                }
                else -> Text("Miniatura indisponível")
            }
        }
    }
}
