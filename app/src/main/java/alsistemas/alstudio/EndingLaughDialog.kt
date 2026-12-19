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
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlin.math.roundToLong

/** Imports once, previews a selected excerpt, then explicitly saves the project. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun EndingLaughDialog(project: VideoProject, onDismiss: () -> Unit,
                               onSave: (VideoProject) -> Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestProject by rememberUpdatedState(project)
    val latestSave by rememberUpdatedState(onSave)
    val player = remember { diagnosticPlayer(context) }
    var entries by remember { mutableStateOf(EndingLaughLibrary.entries(context)) }
    var selected by remember { mutableStateOf<EndingLaughLibrary.Entry?>(null) }
    var durationMs by remember { mutableLongStateOf(EndingLaughPolicy.DEFAULT_MS) }
    var volume by remember { mutableFloatStateOf(0.55f) }
    var playing by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    fun stop() { player.pause(); playing = false }
    fun select(entry: EndingLaughLibrary.Entry) {
        stop()
        selected = entry
        durationMs = minOf(EndingLaughPolicy.DEFAULT_MS, entry.durationMs, project.durationMs)
        error = ""
    }
    DisposableEffect(player) { onDispose { player.release() } }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, player) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) stop()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && !busy) {
            stop()
            busy = true
            error = ""
            scope.launch {
                try {
                    val entry = EndingLaughLibrary.importAudio(context.applicationContext, uri)
                    entries = EndingLaughLibrary.entries(context)
                    select(entry)
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { error = e.message ?: "Não foi possível importar a risada." }
                finally { busy = false }
            }
        }
    }
    val entry = selected
    val placement = entry?.let { EndingLaughPolicy.window(project.durationMs, it.durationMs, durationMs) }
    LaunchedEffect(playing, placement?.durationMs) {
        while (playing) {
            if (player.playerError != null) {
                stop(); error = "Não foi possível ouvir o arquivo."
            } else if (player.playbackState == Player.STATE_ENDED ||
                player.currentPosition >= (placement?.durationMs ?: 0L)) {
                stop()
            }
            delay(50L)
        }
    }
    fun seconds(ms: Long) = String.format(java.util.Locale("pt", "BR"), "%.2f s", ms / 1000.0)

    AlertDialog(onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Risadas no final") },
        text = {
            Column(Modifier.heightIn(max = 470.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Importe áudios de risadas uma vez e reutilize em outros vídeos.",
                    style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { stop(); picker.launch(arrayOf("audio/*")) },
                    enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Importar risada") }
                if (entries.isEmpty()) Text("Sua biblioteca está vazia.")
                else entries.forEach { item ->
                    OutlinedButton(onClick = { select(item) }, enabled = !busy,
                        modifier = Modifier.fillMaxWidth()) {
                        Text((if (entry?.uri == item.uri) "✓ " else "") + item.title,
                            maxLines = 2)
                    }
                }
                if (entry != null && placement != null) {
                    HorizontalDivider()
                    Text("Duração: ${seconds(placement.durationMs)}")
                    val maxDuration = minOf(entry.durationMs, project.durationMs)
                    if (maxDuration > AudioTrackTiming.MIN_TRIM_MS) {
                        Slider(value = placement.durationMs.toFloat(), onValueChange = {
                            stop(); durationMs = it.roundToLong()
                        }, valueRange = AudioTrackTiming.MIN_TRIM_MS.toFloat()..maxDuration.toFloat(),
                            enabled = !busy)
                    }
                    Text("Início: ${seconds(placement.startMs)} · Fim: ${seconds(project.durationMs)}",
                        style = MaterialTheme.typography.bodySmall)
                    Text("Volume: ${(volume * 100).toInt()}%")
                    Slider(volume, { volume = it; player.volume = it }, enabled = !busy)
                    OutlinedButton(onClick = {
                        if (playing) stop() else runCatching {
                            player.setMediaItem(MediaItem.fromUri(Uri.parse(entry.uri)))
                            player.volume = volume
                            player.prepare(); player.play(); playing = true
                        }.onFailure { error = "Não foi possível iniciar a pré-escuta."; stop() }
                    }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Text(if (playing) "Parar" else "Ouvir risada")
                    }
                    Text("A risada termina junto com o vídeo, sem aumentar sua duração.",
                        style = MaterialTheme.typography.bodySmall)
                } else if (entry != null) Text("O vídeo é curto demais para inserir esta risada.")
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(enabled = !busy && placement != null && entry != null, onClick = {
                val chosen = selected ?: return@Button
                val length = durationMs
                val gain = volume
                stop(); busy = true; error = ""
                scope.launch {
                    try {
                        val verified = EndingLaughLibrary.checkDuration(context.applicationContext, chosen)
                        val current = latestProject
                        val next = if (current.id == project.id)
                            EndingLaughPolicy.attach(current, chosen.uri, chosen.title, verified, length, gain)
                        else null
                        if (next == null) error = "Não foi possível posicionar a risada neste vídeo."
                        else if (latestSave(next)) onDismiss()
                        else error = "Não foi possível salvar o projeto."
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { error = e.message ?: "Áudio indisponível." }
                    finally { busy = false }
                }
            }) { Text("Salvar no vídeo") }
        },
        dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text("Cancelar") } })
}
