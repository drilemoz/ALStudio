package alsistemas.alstudio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun EndingDefaultsScreen(back: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { EndingDefaultsStore(context.applicationContext) }
    var settings by remember { mutableStateOf(store.load()) }
    var entries by remember { mutableStateOf(EndingLaughLibrary.entries(context)) }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val engine = remember(context) { diagnosticPlayer(context) }
    var preview by remember { mutableStateOf("") }
    fun stop() { engine.stop(); preview = "" }
    fun update(next: EndingDefaults) {
        stop()
        settings = next
        store.save(next)
        error = ""
    }
    fun select(item: EndingLaughLibrary.Entry) {
        update(settings.copy(laugh = item, length = minOf(3000L, item.durationMs)))
    }
    fun play(video: Boolean) {
        stop()
        error = ""
        val uri = if (video) settings.video else settings.laugh?.uri ?: return
        engine.setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
        engine.volume = if (video) 1f else settings.gain
        preview = if (video) "video" else "laugh"
        engine.prepare()
        engine.play()
    }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(engine, owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) stop()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    DisposableEffect(engine) { onDispose { engine.release() } }
    LaunchedEffect(preview) {
        while (preview.isNotBlank()) {
            if (engine.playerError != null) { error = "Falha na prévia. Selecione outro arquivo."; stop() }
            else if (engine.playbackState == Player.STATE_ENDED ||
                (preview == "laugh" && engine.currentPosition >= settings.length)) stop()
            delay(40)
        }
    }
    fun importFile(uri: Uri?, video: Boolean) {
        if (uri == null || busy) return
        stop()
        busy = true
        error = ""
        scope.launch {
            try {
                if (video) {
                    val clip = store.video(uri)
                    update(settings.copy(video = clip.uri, title = clip.title))
                } else {
                    val item = EndingLaughLibrary.importAudio(context.applicationContext, uri)
                    entries = EndingLaughLibrary.entries(context)
                    select(item)
                }
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { error = "Não foi possível importar. Confira o arquivo e o espaço disponível." }
            finally { busy = false }
        }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { importFile(it, true) }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { importFile(it, false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp)) {
        Heading("Encerramento padrão", back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Os ajustes são salvos automaticamente. Marque o que quiser usar em Novo projeto.",
                style = MaterialTheme.typography.bodySmall)
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            Text("Vídeo final", style = MaterialTheme.typography.titleMedium)
            Text(settings.title.ifBlank { "Nenhum vídeo selecionado" }, maxLines = 2)
            OutlinedButton({ stop(); videoPicker.launch(arrayOf("video/*")) }, enabled = !busy) {
                Text(if (settings.video.isBlank()) "Escolher vídeo" else "Trocar vídeo")
            }
            if (settings.video.isNotBlank()) {
                if (preview == "video") AndroidView(factory = { host -> previewPlayer(host).apply { player = engine } },
                    modifier = Modifier.fillMaxWidth().height(210.dp))
                Row {
                    TextButton({ if (preview == "video") stop() else play(true) }, enabled = !busy) {
                        Text(if (preview == "video") "Parar" else "Ver vídeo")
                    }
                    TextButton({ update(settings.copy(video = "", title = "")) }, enabled = !busy) { Text("Desvincular") }
                }
            }
            HorizontalDivider()
            Text("Áudio de risadas", style = MaterialTheme.typography.titleMedium)
            Text("Toca nos últimos segundos do conteúdo, antes do vídeo final.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton({ stop(); audioPicker.launch(arrayOf("audio/*")) }, enabled = !busy) { Text("Importar risada") }
            var menu by remember { mutableStateOf(false) }
            if (entries.isNotEmpty()) Box {
                OutlinedButton({ menu = true }, enabled = !busy) { Text(settings.laugh?.title ?: "Escolher da biblioteca") }
                DropdownMenu(menu, { menu = false }) {
                    entries.forEach { item ->
                        DropdownMenuItem(text = { Text(item.title) }, onClick = { menu = false; select(item) })
                    }
                }
            }
            settings.laugh?.let { item ->
                Text("Duração · " + String.format(java.util.Locale("pt", "BR"), "%.2f s", settings.length / 1000.0))
                val limit = item.durationMs
                if (limit > AudioTrackTiming.MIN_TRIM_MS) Slider(settings.length.toFloat(),
                    { update(settings.copy(length = it.toLong().coerceIn(AudioTrackTiming.MIN_TRIM_MS, limit))) },
                    enabled = !busy, valueRange = AudioTrackTiming.MIN_TRIM_MS.toFloat()..limit.toFloat())
                Row {
                    TextButton({ update(settings.copy(length = maxOf(250L, settings.length - 250L))) },
                        enabled = !busy && settings.length > 250L) { Text("− 0,25 s") }
                    TextButton({ update(settings.copy(length = minOf(limit, settings.length + 250L))) },
                        enabled = !busy && settings.length < limit) { Text("+ 0,25 s") }
                }
                Text("Volume · ${(settings.gain * 100).roundToInt()}%")
                Slider(settings.gain, { update(settings.copy(gain = it)) }, enabled = !busy)
                Row {
                    TextButton({ if (preview == "laugh") stop() else play(false) }, enabled = !busy) {
                        Text(if (preview == "laugh") "Parar" else "Ouvir risada")
                    }
                    TextButton({ update(settings.copy(laugh = null)) }, enabled = !busy) { Text("Desvincular") }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
