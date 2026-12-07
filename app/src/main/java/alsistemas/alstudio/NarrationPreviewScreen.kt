package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToLong

/** Reuses the existing editor playback, not a second compositor or project session. */
@Composable
internal fun NarrationPreviewScreen(project: VideoProject, position: Long, back: () -> Unit, onPosition: (Long) -> Unit) {
    EditorScreen(project, "", position, onSelected = {}, onPosition = onPosition, onBack = back,
        onEdit = {}, onUpdate = { false }, onAddVideo = {}, onAddImage = {}, onPiP = {},
        onSelectOverlay = {}, onTransition = {}, onSaveHome = {}, onSelectAudio = {},
        onSelectSubtitle = {}, onClipAudio = {}, onRepairMedia = {}, narrationPreview = true)
}

@Composable
internal fun NarrationPreviewControls(position: Long, total: Long, playing: Boolean, buffering: Boolean,
    volume: Float, narrated: Boolean, onPause: () -> Unit, onSeek: (Long) -> Unit,
    onToggle: () -> Unit, onVolume: (Float) -> Unit) {
    var drag by remember(total) { mutableStateOf<Float?>(null) }
    var volumeOpen by remember { mutableStateOf(false) }
    val end = total.coerceAtLeast(0L)
    val at = drag?.let { (it.toDouble() * end).roundToLong().coerceIn(0L, end) } ?: position.coerceIn(0L, end)
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${formatMs(at)} / ${formatMs(end)}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            Text(if (narrated) "Faixa narrada neste ponto" else "Sem faixa narrada neste ponto", style = MaterialTheme.typography.labelSmall)
        }
        Slider(value = drag ?: if (end > 0) (at.toDouble() / end).toFloat() else 0f,
            enabled = end > 0, onValueChange = { onPause(); drag = it },
            onValueChangeFinished = { drag?.let { onSeek((it.toDouble() * end).roundToLong().coerceIn(0L, end)) }; drag = null })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onPause(); onSeek(NarrationPreviewPolicy.jump(position, end, false)) }, enabled = end > 0) {
                Icon(Icons.Default.Replay10, "Voltar 10 segundos")
            }
            IconButton(onClick = onToggle, enabled = end > 0) {
                Icon(if (playing) Icons.Default.PauseCircle else Icons.Default.PlayCircle, if (playing) "Pausar" else "Reproduzir", Modifier.size(36.dp))
            }
            IconButton(onClick = { onPause(); onSeek(NarrationPreviewPolicy.jump(position, end, true)) }, enabled = end > 0) {
                Icon(Icons.Default.Forward10, "Avançar 10 segundos")
            }
            Box {
                IconButton(onClick = { volumeOpen = true }) {
                    Icon(if (volume == 0f) Icons.Default.VolumeOff else Icons.Default.VolumeUp, "Volume apenas da prévia")
                }
                DropdownMenu(expanded = volumeOpen, onDismissRequest = { volumeOpen = false }, modifier = Modifier.width(220.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Volume da prévia · ${(volume * 100).toInt()}%")
                        Slider(value = volume, onValueChange = onVolume)
                    }
                }
            }
        }
        if (buffering) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Prévia rápida; efeitos e sincronismo podem diferir do MP4. Confira um trecho renderizado na exportação.", style = MaterialTheme.typography.labelSmall)
    }
}
