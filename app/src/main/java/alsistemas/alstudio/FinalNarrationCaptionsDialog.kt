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
import kotlinx.coroutines.launch
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

@Composable
internal fun FinalNarrationCaptionsDialog(project: VideoProject, onSave: (VideoProject) -> Boolean,
    onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tracks = remember(project) { val duration = project.durationMs; ClipAudioBindings.resolved(project).filter {
        it.narration && ExportAudioPolicy.audible(it.volume) && it.sourceStartMs == 0L && it.durationMs > 0L &&
            it.startMs >= 0L && it.startMs < duration && it.durationMs <= duration - it.startMs
    }.sortedBy { it.startMs } }
    val known = remember(tracks) { tracks.filter { it.narrationText.isNotBlank() &&
        it.narrationSourceDurationMs == it.durationMs } }
    var index by remember { mutableIntStateOf(0) }
    val track = tracks.getOrNull(index)
    var text by remember(track) { mutableStateOf(track?.takeIf { it in known }?.narrationText.orEmpty()) }
    var preview by remember { mutableStateOf<List<FinalNarrationCaptions.Line>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val original = remember(project.subtitles) { project.subtitles.filter { it.endMs > it.startMs }
        .map { FinalNarrationCaptions.Line(it.text, it.startMs, it.endMs) } }
    val conflict = remember(preview, original) { FinalNarrationCaptions.overlaps(preview, original) }
    fun build(selected: List<Pair<AudioTrack, String>>) {
        if (busy) return
        busy = true; preview = emptyList(); message = ""
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    val inspected = mutableMapOf<String, Long>()
                    if (selected.size > 120 || selected.sumOf { it.second.length.toLong() } > FinalNarrationCaptions.MAX_TOTAL ||
                        selected.any { (t, _) ->
                            ensureActive()
                            inspected.getOrPut(t.uri) { verifiedMediaDuration(context, Uri.parse(t.uri)) } != t.durationMs
                        }) null
                    else FinalNarrationCaptions.plan(selected.map { (t, script) ->
                        FinalNarrationCaptions.Source(script, t.startMs, t.durationMs) }, project.durationMs)
                }
                preview = result.orEmpty()
                message = if (result == null) "Não foi possível gerar. Confira duração, recortes, sobreposição entre faixas e limites do texto."
                    else "${result.size} legendas estimadas. Confira os tempos antes de usar."
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { message = "Não foi possível ler os arquivos de áudio." }
            finally { busy = false }
        }
    }
    val cues = remember(preview) { preview.map { SubtitleCue(text = it.text, startMs = it.start, endMs = it.end) } }
    AlertDialog(onDismissRequest = { if (!busy) onClose() }, title = { Text("Legendas da narração final") },
        text = { LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("Tempos aproximados pelo texto e duração do WAV; não há reconhecimento de fala. Confira a sincronização. As legendas originais não serão substituídas.")
                Text("${tracks.size} faixas disponíveis · ${known.size} com roteiro vinculado. Faixas mudas, recortadas ou fora do vídeo não são elegíveis para geração automática.", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(enabled = !busy && known.isNotEmpty(), onClick = { build(known.map { it to it.narrationText }) }) {
                    Text("Preparar todas com roteiro (${known.size})")
                }
            }
            if (track != null) item {
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(enabled = !busy && index > 0, onClick = { index--; preview = emptyList(); message = "" }) { Text("Anterior") }
                    Text("${index + 1}/${tracks.size}", Modifier.padding(top = 12.dp))
                    TextButton(enabled = !busy && index < tracks.lastIndex, onClick = { index++; preview = emptyList(); message = "" }) { Text("Próxima") }
                }
                Text(track.title, style = MaterialTheme.typography.titleSmall)
                Text("${formatMs(track.startMs)} · duração ${formatMs(track.durationMs)}")
                OutlinedTextField(value = text, onValueChange = { if (it.length <= FinalNarrationCaptions.MAX_TEXT) { text = it; preview = emptyList(); message = "" } },
                    enabled = !busy, label = { Text("Texto realmente falado") }, supportingText = { Text("${text.length}/4000 · informe o roteiro integral, sem instruções de voz") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 5)
                OutlinedButton(enabled = !busy && text.isNotBlank(), onClick = { build(listOf(track to text)) }) { Text("Preparar esta faixa") }
            }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (message.isNotBlank()) item { Text(message) }
            if (conflict) item { Text("Há legendas originais nesses horários. A inserção está bloqueada; exporte o SRT separado para preservar o original.", color = MaterialTheme.colorScheme.error) }
            items(preview) { line ->
                Text("${captionTime(line.start)} – ${captionTime(line.end)}", style = MaterialTheme.typography.labelMedium)
                Text(line.text)
                HorizontalDivider()
            }
            if (cues.isNotEmpty()) item {
                OutlinedButton(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        try {
                            val name = SubtitleDocumentWriter.save(context, cues, SubtitleFileExport.Format.SRT, project.title + " - narração")
                            message = "SRT separado salvo em Download/ALStudio: $name"
                        } catch (cancel: CancellationException) { throw cancel }
                        catch (_: Exception) { message = "Não foi possível salvar o SRT." }
                        finally { busy = false }
                    }
                }) { Text("Exportar SRT separado") }
            }
        } }, confirmButton = { TextButton(enabled = !busy && cues.isNotEmpty() && !conflict && project.subtitles.size + cues.size <= 20_000,
            onClick = {
                if (onSave(project.copy(subtitles = (project.subtitles + cues).sortedBy { it.startMs }))) onClose()
                else message = "Não foi possível salvar. O projeto original foi preservado."
            }) { Text("Adicionar sem substituir") } }, dismissButton = { TextButton(enabled = !busy, onClick = onClose) { Text("Fechar") } })
}

private fun captionTime(ms: Long): String = formatMs(ms) + "." + (ms % 1000).toString().padStart(3, '0')
