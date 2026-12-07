package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Central de acesso aos motores existentes, sem geração automática nem alteração de legendas. */
@Composable
internal fun SubtitleNarrationCenterScreen(project: VideoProject, cursorMs: Long,
    selectedId: String?, draft: GeminiNarrationDraft, scriptHasDraft: Boolean,
    onBack: () -> Unit, onOpenVoices: () -> Unit, onOpenScript: () -> Unit,
    onImportScript: (String, Long) -> Unit, onOpenGeminiSettings: () -> Unit,
    onSave: (VideoProject) -> Boolean, visualOptions: DocumentaryOptions = DocumentaryOptions(),
    onImportVisual: (String, Long) -> Unit = onImportScript,
    onImportDiary: (String, Long) -> Unit = onImportScript, onOpenMode: (() -> Unit)? = null) {
    var showDiary by remember(project.id) { mutableStateOf(false) }
    var showFinalCaptions by remember(project.id) { mutableStateOf(false) }
    var showVisual by remember(project.id, project.clips, project.subtitles) { mutableStateOf(false) }
    val batches = remember(project.subtitles, project.durationMs) {
        SubtitleNarrationCenterPolicy.batches(project.subtitles.map {
            NarrationSubtitleLine(it.id, it.text, it.startMs, it.endMs)
        }, project.durationMs)
    }
    var page by rememberSaveable(project.id, selectedId) {
        mutableIntStateOf(batches.indexOfFirst { batch -> batch.lines.any { it.id == selectedId } }.coerceAtLeast(0))
    }
    val index = page.coerceIn(0, (batches.size - 1).coerceAtLeast(0))
    val batch = batches.getOrNull(index)
    var pending by remember(project.id, project.subtitles, project.durationMs) {
        mutableStateOf<SubtitleNarrationCenterPolicy.Batch?>(null)
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 14.dp)) {
        Heading("Narração", onBack)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Estúdio de Narração", style = MaterialTheme.typography.titleLarge)
            Text("${batches.sumOf { it.lines.size }} falas válidas · Vídeo de ${formatMs(project.durationMs)}",
                style = MaterialTheme.typography.bodyMedium)
            Text("Escolha como narrar. As legendas originais continuam intactas. Nenhuma solicitação à IA é feita ao abrir esta tela.",
                style = MaterialTheme.typography.bodySmall)
            if (onOpenMode != null) ItemCard(Icons.Default.RecordVoiceOver, "Modo Narração",
                "Organize toda a produção do vídeo narrado.", onClick = onOpenMode)
            AudioPanelCard {
                Text("Narração sincronizada", style = MaterialTheme.typography.titleMedium)
                Text("Reutilize falas e horários das legendas no gerador Gemini. Escolha os trechos antes de gerar.",
                    style = MaterialTheme.typography.bodySmall)
                GeminiNarrationSection(project, cursorMs, { onSave(it) }, onOpenGeminiSettings,
                    draft = draft, onSaveToAudio = onSave)
            }
            ItemCard(Icons.Default.RecordVoiceOver, "Vozes por legenda",
                "Dublagem por fala, personagens, vozes e sincronização individuais.",
                enabled = batches.isNotEmpty(), onClick = onOpenVoices)
            ItemCard(Icons.Default.Edit, "Diário de viagem",
                "Registre fatos offline e use anotações como fonte para revisão documental.",
                onClick = { showDiary = true })
            ItemCard(Icons.Default.Movie, "Narrar pelas imagens",
                "Selecione quadros do vídeo e contexto das legendas para criar um roteiro com Gemini.",
                enabled = project.clips.any { !it.isImage }, onClick = { showVisual = true })
            ItemCard(Icons.Default.Subtitles, "Legendas da narração final",
                "Crie legendas estimadas a partir dos roteiros e dos tempos dos áudios já inseridos.",
                enabled = project.audioTracks.any { it.narration }, onClick = { showFinalCaptions = true })
            AudioPanelCard {
                Text("Roteiro livre / documental", style = MaterialTheme.typography.titleMedium)
                Text("Copie um lote para o Estúdio de Voz e escolha IA do roteiro → Revisão documental para melhorar a narração. O texto ficará separado das legendas. Para vídeos longos, abra o roteiro livre e escolha Narração por capítulos.",
                    style = MaterialTheme.typography.bodySmall)
                if (batch == null) {
                    Text("Nenhuma legenda válida. Você ainda pode escrever seu próprio roteiro.")
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { page = index - 1 }, enabled = index > 0) {
                            Icon(Icons.Default.ChevronLeft, "Lote anterior")
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Lote ${index + 1} de ${batches.size}")
                            Text("${formatMs(batch.startMs)} – ${formatMs(batch.endMs)}", style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { page = index + 1 }, enabled = index < batches.lastIndex) {
                            Icon(Icons.Default.ChevronRight, "Próximo lote")
                        }
                    }
                    Text("${batch.lines.size} falas · ${batch.text.length}/${SubtitleNarrationReuse.MAX_CHARACTERS} caracteres",
                        style = MaterialTheme.typography.labelMedium)
                    Text(batch.text, modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState()), style = MaterialTheme.typography.bodyMedium)
                    if (!batch.canImport) Text("Esta fala excede o limite. Divida-a em Legendas antes de importar.",
                        color = MaterialTheme.colorScheme.error)
                    Button(onClick = { pending = batch }, enabled = batch.canImport,
                        modifier = Modifier.fillMaxWidth()) { Text("Usar lote no roteiro") }
                }
                OutlinedButton(onClick = onOpenScript, modifier = Modifier.fillMaxWidth()) {
                    Text(if (scriptHasDraft) "Continuar roteiro" else "Abrir roteiro livre")
                }
                Text("O roteiro livre não mantém os tempos individuais das falas. A inserção do áudio usa o cursor do projeto e exige confirmação.",
                    style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
    if (showDiary) TravelDiaryDialog(project, cursorMs, { showDiary = false },
        onUse = { text, start -> showDiary = false; onImportDiary(text, start) },
        useLabel = "Usar no roteiro", scriptHasDraft = scriptHasDraft)
    if (showFinalCaptions) key(project.id, project.audioTracks, project.clips, project.subtitles) {
        FinalNarrationCaptionsDialog(project, onSave, { showFinalCaptions = false })
    }
    if (showVisual) key(project.id, project.clips, project.subtitles, cursorMs) {
        VisualNarrationDialog(project, cursorMs, visualOptions, scriptHasDraft, { showVisual = false }, onImportVisual)
    }
    pending?.let { chosen ->
        AlertDialog(onDismissRequest = { pending = null },
            title = { Text("Usar legendas no roteiro?") },
            text = { Text("${chosen.lines.size} falas serão copiadas para um roteiro editável. " +
                "O cursor irá para ${formatMs(chosen.startMs)}. " +
                (if (scriptHasDraft) "O roteiro em edição e a seleção de áudio serão substituídos; arquivos salvos não serão apagados. " else "") +
                "As legendas originais não serão alteradas. Nenhuma API será chamada agora.") },
            confirmButton = { TextButton(onClick = {
                pending = null
                if (chosen.canImport && chosen in batches) onImportScript(chosen.text, chosen.startMs)
            }) { Text("Confirmar") } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
    }
}
