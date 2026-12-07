package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun ChapterSceneDialog(chapters: List<NarrationChapters.Chapter>, importer: ChapterSceneImport,
    onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var preferScenes by remember { mutableStateOf(true) }
    var preview by remember { mutableStateOf<ChapterSceneImport.Preview?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = { if (!busy) onClose() }, title = { Text("Sincronizar capítulos") },
        text = { Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("A partir de ${chapterTime(importer.cursor)} · intervalo de 0,5 s entre capítulos. Todos os WAVs precisam estar disponíveis. As faixas extras existentes são reservadas.")
            Row { Checkbox(checked = preferScenes, enabled = !busy, onCheckedChange = {
                preferScenes = it; preview = null; message = ""
            }); Text("Preferir início de cenas", Modifier.padding(top = 12.dp)) }
            Text("Se necessário, a fala atravessa clipes. O áudio não é acelerado nem cortado. Não analisa as imagens.")
            OutlinedButton(enabled = !busy, onClick = {
                busy = true; preview = null; message = ""
                scope.launch {
                    try {
                        preview = importer.preview(chapters, preferScenes)
                        message = if (preview == null) "Não foi possível encaixar todos os capítulos. Confira os WAVs, a posição do cursor e o espaço disponível. Encurte e gere novamente se necessário."
                            else if (preferScenes && preview?.plan?.aligned == false) "Encaixe contínuo utilizado para aproveitar os intervalos." else "Confira os horários antes de inserir."
                    } catch (cancel: CancellationException) { throw cancel }
                    catch (_: Exception) { message = "Falha ao ler os áudios." }
                    finally { busy = false }
                }
            }) { Text("Calcular horários") }
            preview?.plan?.placements?.forEachIndexed { i, p ->
                HorizontalDivider()
                Text("Capítulo ${i + 1} · ${chapterTime(p.start)} – ${chapterTime(p.end)}")
                Text("Cena ${p.firstScene}" + if (p.lastScene != p.firstScene) " até ${p.lastScene}" else "",
                    style = MaterialTheme.typography.bodySmall)
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
        } }, confirmButton = { TextButton(enabled = !busy && preview != null, onClick = {
            val selected = preview ?: return@TextButton
            busy = true
            scope.launch {
                try {
                    if (importer.apply(selected)) onClose()
                    else { preview = null; message = "Não inserido. Confira se o projeto mudou, se os WAVs já estão na timeline ou se há espaço." }
                } catch (cancel: CancellationException) { throw cancel }
                catch (_: Exception) { preview = null; message = "Falha na importação; nenhuma faixa nova foi confirmada." }
                finally { busy = false }
            }
        }) { Text("Inserir capítulos") } }, dismissButton = { TextButton(enabled = !busy, onClick = onClose) { Text("Cancelar") } })
}

private fun chapterTime(ms: Long): String = formatMs(ms) + "." + (ms % 1000).toString().padStart(3, '0')
