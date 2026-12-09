package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import java.io.File

private enum class ComparisonTrack { ORIGINAL, CLONE }

/** Audition one track at a time. The original is borrowed, the wizard owns its generated WAV. */
@Composable
internal fun VoiceComparisonPanel(original: File?, clone: PocketVoicePreview,
    cloneInfo: PocketOutputWav.Info?, hasClone: Boolean, enabled: Boolean) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val originalPlayer = remember { PocketVoicePreview(ownsFile = false) }
    var originalInfo by remember(original) { mutableStateOf<PocketOutputWav.Info?>(null) }
    var referenceError by remember(original) { mutableStateOf<String?>(null) }
    var active by remember { mutableStateOf<ComparisonTrack?>(null) }
    var playback by remember { mutableStateOf<PocketVoicePreview.Playback?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    fun stopAll() {
        originalPlayer.stop(); clone.stop(); active = null; playback = null
    }
    LaunchedEffect(original) {
        stopAll(); originalPlayer.clear()
        originalInfo = null; referenceError = null
        if (original != null) {
            try {
                val info = withContext(Dispatchers.IO) {
                    val ctx = coroutineContext
                    PocketOutputWav.inspect(original, VoiceClonePolicy.MAX_REFERENCE) { ctx.ensureActive() }
                }
                originalPlayer.setFile(original); originalInfo = info
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { referenceError = "Referência original indisponível ou inválida." }
        }
    }
    LaunchedEffect(hasClone, cloneInfo, enabled) { stopAll(); error = null }
    DisposableEffect(lifecycle, originalPlayer, clone) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) stopAll()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); originalPlayer.close(); clone.stop() }
    }
    fun play(track: ComparisonTrack) {
        if (!enabled || !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        stopAll(); error = null; active = track
        val player = if (track == ComparisonTrack.ORIGINAL) originalPlayer else clone
        try {
            player.play { state ->
                if (active == track) {
                    playback = state
                    if (state == PocketVoicePreview.Playback.FINISHED || state == PocketVoicePreview.Playback.ERROR) {
                        active = null; playback = null
                        if (state == PocketVoicePreview.Playback.ERROR) error = "Falha ao reproduzir o áudio."
                    }
                }
            }
        } catch (_: Exception) { stopAll(); error = "Não foi possível reproduzir o áudio." }
    }
    fun duration(info: PocketOutputWav.Info?) = info?.let { "%.1f s · %d Hz".format(it.seconds, it.rate) }
    Text("Comparar original e clone", style = MaterialTheme.typography.titleSmall)
    Text("Ouça alternadamente. Use um texto semelhante ao original para comparar timbre e naturalidade.", style = MaterialTheme.typography.bodySmall)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ComparisonAudioCard("Original", duration(originalInfo) ?: (referenceError ?: if (original == null) "Sem referência nesta sessão" else "Validando referência…"),
            active == ComparisonTrack.ORIGINAL, playback, enabled && originalInfo != null,
            onPlay = { play(ComparisonTrack.ORIGINAL) }, onStop = { stopAll() }, modifier = Modifier.weight(1f))
        ComparisonAudioCard("Clone", duration(cloneInfo) ?: "Gere um teste offline", active == ComparisonTrack.CLONE,
            playback, enabled && hasClone && cloneInfo != null,
            onPlay = { play(ComparisonTrack.CLONE) }, onStop = { stopAll() }, modifier = Modifier.weight(1f))
    }
    if (original == null) Text("Vozes cadastradas diretamente no auxiliar podem não ter o WAV original no ALStudio.", style = MaterialTheme.typography.bodySmall)
    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
}

@Composable
private fun ComparisonAudioCard(title: String, detail: String, active: Boolean,
    playback: PocketVoicePreview.Playback?, enabled: Boolean, onPlay: () -> Unit,
    onStop: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(modifier) {
        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall)
            if (active) Text(if (playback == PocketVoicePreview.Playback.PREPARING) "Preparando…" else "Reproduzindo…",
                style = MaterialTheme.typography.labelSmall)
            OutlinedButton(onClick = if (active) onStop else onPlay, enabled = enabled || active,
                modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) {
                Text(if (active) "Parar" else "Ouvir")
            }
        }
    }
}
