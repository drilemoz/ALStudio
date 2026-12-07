package alsistemas.alstudio

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

private data class LevelRow(val id: String, val title: String, val before: Float,
    val after: Float? = null, val limited: Boolean = false, val error: String? = null)

@Composable
internal fun NarrationLevelControls(project: VideoProject, update: (VideoProject) -> Unit) {
    val context = LocalContext.current
    var snapshot by remember(project.id) { mutableStateOf<VideoProject?>(null) }
    var rows by remember(project.id) { mutableStateOf<List<LevelRow>?>(null) }
    var progress by remember(project.id) { mutableIntStateOf(0) }
    val candidates = remember(project) { val duration = project.durationMs; ClipAudioBindings.resolved(project).filter {
        it.narration && ExportAudioPolicy.audible(it.volume) && it.startMs in 0 until duration && it.durationMs > 0
    } }
    AudioTrackCard {
        Text("Normalizar volume da narração", style = MaterialTheme.typography.titleSmall)
        Text("${candidates.size} faixa(s) ativa(s) · WAV PCM 16 bits · sem alterar os arquivos",
            style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { rows = null; progress = 0; snapshot = project },
            enabled = candidates.isNotEmpty()) { Text("Analisar e comparar") }
    }
    val original = snapshot ?: return
    LaunchedEffect(original) {
        val projectDuration = original.durationMs
        val tracks = ClipAudioBindings.resolved(original).filter {
            it.narration && ExportAudioPolicy.audible(it.volume) && it.startMs in 0 until projectDuration && it.durationMs > 0
        }
        val result = mutableListOf<LevelRow>()
        var budget = NarrationLevelPolicy.MAX_TOTAL_MS
        for (track in tracks) {
            val duration = minOf(track.durationMs, projectDuration - track.startMs)
            val row = if (duration > budget || duration > NarrationLevelPolicy.MAX_TRACK_MS) {
                LevelRow(track.id, track.title, track.volume, error = "Limite de análise atingido.")
            } else {
                budget -= duration
                try {
                    val level = withContext(Dispatchers.IO) {
                        val jobContext = coroutineContext
                        val uri = Uri.parse(track.uri)
                        val input = context.contentResolver.openInputStream(uri) ?: error("Arquivo indisponível.")
                        input.use { NarrationLevelPolicy.inspect(it, track.sourceStartMs, duration) { jobContext.ensureActive() } }
                    }
                    val recommendation = NarrationLevelPolicy.recommend(level)
                    LevelRow(track.id, track.title, track.volume, recommendation.volume, recommendation.limited)
                } catch (cancel: CancellationException) { throw cancel }
                catch (e: Exception) { LevelRow(track.id, track.title, track.volume, error = e.message?.take(150) ?: "Não foi possível ler o WAV.") }
            }
            result += row
            progress = result.size
        }
        rows = result
    }
    val result = rows
    val changed = project != original
    AlertDialog(onDismissRequest = { snapshot = null }, title = { Text("Normalizar narração") },
        text = {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text("Alvo aproximado: −20 dBFS RMS em blocos ativos, com margem de pico. Limite de volume: 100%. Faixas mudas e comuns ficam intactas.") }
                if (result == null) {
                    item { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Analisadas: $progress") }
                } else {
                    item { Text("${result.count { it.after != null }} analisadas · ${result.count { it.after == null }} ignoradas") }
                    items(result) { row ->
                        HorizontalDivider()
                        Text(row.title, style = MaterialTheme.typography.titleSmall)
                        if (row.after != null) {
                            Text("${(row.before * 100).roundToInt()}% → ${(row.after * 100).roundToInt()}%")
                            if (row.limited) Text("Alvo limitado pelo pico ou volume máximo.", style = MaterialTheme.typography.bodySmall)
                        } else Text(row.error.orEmpty(), style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (changed) item { Text("O projeto mudou. Feche e analise novamente.") }
            }
        }, confirmButton = {
            TextButton(enabled = !changed && result?.any { it.after != null } == true, onClick = {
                val gains = result.orEmpty().mapNotNull { row -> row.after?.let { row.id to it } }.toMap()
                if (project == original) update(project.copy(audioTracks = project.audioTracks.map { track ->
                    gains[track.id]?.let { track.copy(volume = it) } ?: track
                }))
                snapshot = null
            }) { Text("Aplicar volumes") }
        }, dismissButton = { TextButton(onClick = { snapshot = null }) { Text("Cancelar") } })
}
