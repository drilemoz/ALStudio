package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToLong

/** Selects the usual project, never creates a second project catalog. */
@Composable
internal fun NarrationProjectPicker(projects: List<VideoProject>, onBack: () -> Unit,
    onNew: () -> Unit, onOpen: (VideoProject) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 14.dp)) {
        Heading("Modo Narração", onBack)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)) {
            item { Text("Escolha um projeto para produzir um vídeo narrado. O editor completo continua disponível.") }
            item { ItemCard(Icons.Default.AddCircleOutline, "Novo vídeo narrado", "Importar vídeos e começar", onClick = onNew) }
            item { Text("Projetos existentes", style = MaterialTheme.typography.titleMedium) }
            if (projects.isEmpty()) item { Text("Nenhum projeto salvo. Crie um vídeo narrado para começar.") }
            items(projects, key = { it.id }) { project ->
                ItemCard(Icons.Default.Movie, project.title,
                    "${project.clips.size} clipes · ${formatMs(project.durationMs)}", onClick = { onOpen(project) })
            }
        }
    }
}

internal enum class NarrationEntryPanel { SCRIPT, PROFILES, CHAPTERS }

/** Navigation-only workspace: all changes/confirmations belong to the existing tools. */
@Composable
internal fun NarrationModeScreen(project: VideoProject, cursorMs: Long, script: StandaloneVoiceDraft,
    onBack: () -> Unit, onNavigate: (String) -> Unit, onSave: (VideoProject) -> Boolean,
    onPosition: (Long) -> Unit, protectingMedia: Boolean, onImportVisual: (String, Long) -> Unit, onImportDiary: (String, Long) -> Unit) {
    var showVisual by remember(project.id) { mutableStateOf(false) }
    var showDiary by remember(project.id) { mutableStateOf(false) }
    var showCaptions by remember(project.id) { mutableStateOf(false) }
    val hasDraft = script.text.value.isNotBlank() || script.generated.value != null
    val duration = remember(project.clips) { project.durationMs }
    val hasMedia = duration > 0L
    val hasVideo = project.clips.any { !it.isImage && it.durationMs > 0L }
    val hasNarration = project.audioTracks.any { it.narration }
    fun openScript(panel: NarrationEntryPanel) {
        script.entryPanel.value = panel
        onNavigate("narration_script")
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 14.dp)) {
        Heading("Modo Narração", onBack)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (protectingMedia) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Criando cópias de segurança das mídias…", style = MaterialTheme.typography.bodySmall)
            }
            Text(project.title, style = MaterialTheme.typography.titleLarge)
            Text("${project.clips.size} clipes · ${formatMs(duration)} · ${project.subtitles.size} legendas · ${project.audioTracks.count { it.narration }} faixas narradas",
                style = MaterialTheme.typography.bodyMedium)
            Text("Siga as etapas que precisar. Abra cada ferramenta para conferir e confirmar as alterações. Nenhuma API é chamada ao abrir o modo.",
                style = MaterialTheme.typography.bodySmall)
            Text("1 · Preparar vídeo e contexto", style = MaterialTheme.typography.titleMedium)
            ItemCard(Icons.Default.Movie, "Vídeos / editor completo", "Importar, cortar, organizar e conferir as cenas.", onClick = { onNavigate("editor") })
            if (hasMedia) AudioPanelCard {
                Text("Cursor: ${formatMs(cursorMs.coerceIn(0L, duration))} / ${formatMs(duration)}")
                Slider(value = (cursorMs.toDouble() / duration).coerceIn(0.0, 1.0).toFloat(),
                    onValueChange = { onPosition((it.toDouble() * duration).roundToLong().coerceIn(0L, duration)) })
                Text("Posição de referência para quadros, anotações e inserção de áudio. Para precisão, use o editor.", style = MaterialTheme.typography.bodySmall)
            }
            ItemCard(Icons.Default.Subtitles, "Legendas de origem", "Transcrever ou revisar falas antes de criar o roteiro.", enabled = hasMedia, onClick = { onNavigate("subtitles") })
            ItemCard(Icons.Default.Movie, "Narrar pelas imagens", "Preparar quadros e conferir o contexto antes do envio ao Gemini.", enabled = hasVideo, onClick = { showVisual = true })
            ItemCard(Icons.Default.Edit, "Diário de viagem", "Registrar fatos offline e selecionar anotações.", onClick = { showDiary = true })
            Text("2 · Roteiro e voz", style = MaterialTheme.typography.titleMedium)
            ItemCard(Icons.Default.Edit, "Roteiro livre / revisão documental", "Escrever ou revisar e gerar a voz.", onClick = { openScript(NarrationEntryPanel.SCRIPT) })
            ItemCard(Icons.Default.RecordVoiceOver, "Perfis de narração", "Escolher e salvar voz e preferências.", onClick = { openScript(NarrationEntryPanel.PROFILES) })
            ItemCard(Icons.Default.GraphicEq, "Capítulos e sincronização", "Dividir, recuperar, gerar e encaixar os capítulos nas cenas.", onClick = { openScript(NarrationEntryPanel.CHAPTERS) })
            ItemCard(Icons.Default.Subtitles, "Narração a partir de legendas", "Copiar lotes, sincronizar falas ou dublar personagens.", enabled = hasMedia, onClick = { onNavigate("narration") })
            Text("3 · Finalizar", style = MaterialTheme.typography.titleMedium)
            ItemCard(Icons.Default.Tune, "Mixagem e normalização", "Conferir a voz e ajustar o som ambiente.", enabled = hasMedia, onClick = { onNavigate("audio") })
            ItemCard(Icons.Default.Subtitles, "Legendas da narração final", "Gerar tempos estimados ou exportar SRT.", enabled = hasMedia && hasNarration, onClick = { showCaptions = true })
            if (!hasNarration) Text("Insira a narração no projeto para habilitar as legendas finais.", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onNavigate("export") }, enabled = hasMedia, modifier = Modifier.fillMaxWidth()) { Text("Conferir e exportar vídeo") }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Sair / salvar projeto") }
            Spacer(Modifier.height(8.dp))
        }
    }
    if (showDiary) TravelDiaryDialog(project, cursorMs, { showDiary = false },
        onUse = { text, start -> showDiary = false; onImportDiary(text, start) },
        useLabel = "Usar no roteiro", scriptHasDraft = hasDraft)
    if (showVisual) key(project.id, project.clips, project.subtitles, cursorMs) {
        VisualNarrationDialog(project, cursorMs, script.documentary.value, hasDraft, { showVisual = false }, onImportVisual)
    }
    if (showCaptions) key(project.id, project.audioTracks, project.clips, project.subtitles) {
        FinalNarrationCaptionsDialog(project, onSave, { showCaptions = false })
    }
}
