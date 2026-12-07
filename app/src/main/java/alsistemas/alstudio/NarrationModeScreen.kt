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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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
    storedGuide: NarrationGuideSession, progressIssue: String?, onGuideChange: (NarrationGuideSession) -> Unit,
    onBack: () -> Unit, onNavigate: (String) -> Unit, onSave: (VideoProject) -> Boolean,
    onPosition: (Long) -> Unit, protectingMedia: Boolean, onImportVisual: (String, Long) -> Unit, onImportDiary: (String, Long) -> Unit) {
    var showChecklist by remember(project.id) { mutableStateOf(false) }
    var showReset by remember(project.id) { mutableStateOf(false) }
    var showPreflight by remember(project.id) { mutableStateOf(false) }
    var showHelp by remember(project.id) { mutableStateOf(false) }
    var cursorExpanded by remember(project.id) { mutableStateOf(false) }
    var showVisual by remember(project.id) { mutableStateOf(false) }
    var showDiary by remember(project.id) { mutableStateOf(false) }
    var showPlanner by remember(project.id) { mutableStateOf(false) }
    var showCaptions by remember(project.id) { mutableStateOf(false) }
    val hasDraft = script.text.value.isNotBlank() || script.generated.value != null
    val duration = remember(project.clips) { project.durationMs }
    val hasMedia = duration > 0L
    val hasVideo = project.clips.any { !it.isImage && it.durationMs > 0L }
    val hasNarration = project.audioTracks.any { it.narration }
    val preflight = remember(project.clips, project.audioTracks, duration) {
        NarrationPreflight.inspect(duration, project.audioTracks.count { it.narration },
            ClipAudioBindings.resolved(project).filter { it.narration }.map {
                NarrationPreflight.Track(it.startMs, it.durationMs, it.volume, it.uri.isNotBlank())
            })
    }
    val hasActiveNarration = preflight.activeCount > 0
    // A recuperação nunca libera etapas obrigatórias sem evidência mínima atual.
    val guide = storedGuide.reconcileEvidence(hasMedia, hasActiveNarration)
    LaunchedEffect(storedGuide, guide) {
        if (guide != storedGuide && progressIssue == null) onGuideChange(guide)
    }
    fun visible(step: NarrationGuideStep) = !guide.guided || guide.step == step
    val blocker = guide.step.blocker(hasMedia, hasActiveNarration)
    val scroll = rememberScrollState()
    LaunchedEffect(guide.step, guide.guided) { scroll.scrollTo(0) }
    fun go(step: NarrationGuideStep) = onGuideChange(guide.copy(step = step))
    fun openScript(panel: NarrationEntryPanel) {
        script.entryPanel.value = panel
        onNavigate("narration_script")
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 14.dp)) {
        Heading("Modo Narração", onBack) {
            IconButton(onClick = { showHelp = true }) { Icon(Icons.Default.HelpOutline, "Ajuda do Modo Narração") }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (protectingMedia) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Criando cópias de segurança das mídias…", style = MaterialTheme.typography.bodySmall)
            }
            Text(project.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${project.clips.size} clipes · ${formatMs(duration)} · ${project.subtitles.size} legendas · ${project.audioTracks.count { it.narration }} faixas narradas",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onGuideChange(guide.copy(guided = !guide.guided)) }, modifier = Modifier.weight(1f)) {
                    Icon(if (guide.guided) Icons.Default.Apps else Icons.Default.FormatListNumbered, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (guide.guided) "Ferramentas livres" else "Modo guiado")
                }
                TextButton(onClick = { showChecklist = true }) {
                    Icon(Icons.Default.CheckCircleOutline, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Etapas")
                }
            }
            progressIssue?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { onGuideChange(guide) }, modifier = Modifier.fillMaxWidth()) { Text("Salvar checklist atual") }
            }
            if (guide.guided) AudioPanelCard {
                Text("${guide.step.ordinal + 1}/${NarrationGuideStep.entries.size} · ${guide.step.label}",
                    style = MaterialTheme.typography.titleMedium)
                val completed = guide.reviewed.size + guide.skipped.size
                LinearProgressIndicator(progress = { completed.toFloat() / NarrationGuideStep.entries.size },
                    modifier = Modifier.fillMaxWidth())
                Text("${guide.reviewed.size} conferidas · ${guide.skipped.size} dispensadas",
                    style = MaterialTheme.typography.bodySmall)
                Text(guide.step.hint, style = MaterialTheme.typography.bodySmall)
            }
            if (visible(NarrationGuideStep.MEDIA)) {
                if (!guide.guided) Text("1 · Preparar vídeo e contexto", style = MaterialTheme.typography.titleMedium)
                NarrationToolRow(Icons.Default.Movie, "Vídeos / editor completo", "Importar, cortar, organizar e conferir as cenas.", onClick = { onNavigate("editor") })
            }
            if ((visible(NarrationGuideStep.MEDIA) || visible(NarrationGuideStep.CONTEXT) || visible(NarrationGuideStep.VOICE)) && hasMedia) AudioPanelCard {
                TextButton(onClick = { cursorExpanded = !cursorExpanded }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Schedule, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cursor: ${formatMs(cursorMs.coerceIn(0L, duration))} / ${formatMs(duration)}", modifier = Modifier.weight(1f))
                    Icon(if (cursorExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        if (cursorExpanded) "Recolher cursor" else "Ajustar cursor")
                }
                if (cursorExpanded) {
                    Slider(value = (cursorMs.toDouble() / duration).coerceIn(0.0, 1.0).toFloat(),
                        onValueChange = { onPosition((it.toDouble() * duration).roundToLong().coerceIn(0L, duration)) })
                    Text("Referência para quadros, diário e áudio. Para precisão, use o editor.", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (visible(NarrationGuideStep.CONTEXT)) {
                NarrationToolRow(Icons.Default.Subtitles, "Legendas de origem", "Transcrever ou revisar falas antes de criar o roteiro.", enabled = hasMedia, onClick = { onNavigate("subtitles") })
                NarrationToolRow(Icons.Default.Movie, "Narrar pelas imagens", "Preparar quadros e conferir o contexto antes do envio ao Gemini.", enabled = hasVideo, onClick = { showVisual = true })
                NarrationToolRow(Icons.Default.Edit, "Diário de viagem", "Registrar fatos offline e selecionar anotações.", onClick = { showDiary = true })
            }
            if (visible(NarrationGuideStep.SCRIPT)) {
                if (!guide.guided) Text("2 · Roteiro e voz", style = MaterialTheme.typography.titleMedium)
                NarrationToolRow(Icons.Default.Schedule, "Planejar narração", "Estimar falas por clipe e reservar som ambiente.", enabled = hasMedia, onClick = { showPlanner = true })
                NarrationToolRow(Icons.Default.Edit, "Roteiro livre / revisão documental", "Escrever ou revisar e gerar a voz.", onClick = { openScript(NarrationEntryPanel.SCRIPT) })
            }
            if (visible(NarrationGuideStep.VOICE)) {
                if (guide.guided) NarrationToolRow(Icons.Default.Schedule, "Planejar narração", "Conferir duração estimada antes de gerar a voz.", enabled = hasMedia, onClick = { showPlanner = true })
                if (guide.guided) NarrationToolRow(Icons.Default.Edit, "Gerar voz do roteiro", "Escolher voz, gerar e inserir áudio.", onClick = { openScript(NarrationEntryPanel.SCRIPT) })
                NarrationToolRow(Icons.Default.RecordVoiceOver, "Perfis de narração", "Escolher e salvar voz e preferências.", onClick = { openScript(NarrationEntryPanel.PROFILES) })
                NarrationToolRow(Icons.Default.GraphicEq, "Capítulos e sincronização", "Dividir, recuperar, gerar e encaixar os capítulos nas cenas.", onClick = { openScript(NarrationEntryPanel.CHAPTERS) })
                NarrationToolRow(Icons.Default.Subtitles, "Narração a partir de legendas", "Copiar lotes, sincronizar falas ou dublar personagens.", enabled = hasMedia, onClick = { onNavigate("narration") })
            }
            if (visible(NarrationGuideStep.MIX) || visible(NarrationGuideStep.CAPTIONS) || visible(NarrationGuideStep.EXPORT)) {
                NarrationToolRow(Icons.Default.PlayCircle, "Prévia do vídeo narrado", "Conferir vídeo, voz, som ambiente e legendas sem editar.",
                    enabled = hasMedia && !protectingMedia, onClick = { onNavigate("narration_preview") })
            }
            if (visible(NarrationGuideStep.MIX)) {
                if (!guide.guided) Text("3 · Finalizar", style = MaterialTheme.typography.titleMedium)
                NarrationToolRow(Icons.Default.Tune, "Mixagem e normalização", "Conferir a voz e ajustar o som ambiente.", enabled = hasMedia, onClick = { onNavigate("audio") })
            }
            if (visible(NarrationGuideStep.CAPTIONS)) {
                NarrationToolRow(Icons.Default.Subtitles, "Legendas da narração final", "Gerar tempos estimados ou exportar SRT.", enabled = hasMedia && hasNarration, onClick = { showCaptions = true })
                if (!hasNarration) Text("Insira a narração no projeto para habilitar as legendas finais.", style = MaterialTheme.typography.bodySmall)
            }
            if (visible(NarrationGuideStep.EXPORT)) {
                NarrationToolRow(Icons.Default.CheckCircleOutline, "Verificação antes de exportar", "Conferir cobertura da voz, faixas inválidas e legendas.",
                    onClick = { showPreflight = true })
                if (guide.guided) NarrationToolRow(Icons.Default.Movie, "Conferir no editor", "Assista ao vídeo antes de exportar.", onClick = { onNavigate("editor") })
                Button(onClick = { onNavigate("export") }, enabled = hasMedia && (!guide.guided || blocker == null) && !protectingMedia,
                    modifier = Modifier.fillMaxWidth()) { Text("Conferir e exportar vídeo") }
            }
            if (guide.guided) {
                if (blocker != null) {
                    Text(blocker, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    if (!hasMedia && guide.step != NarrationGuideStep.MEDIA) {
                        OutlinedButton(onClick = { go(NarrationGuideStep.MEDIA) }, modifier = Modifier.fillMaxWidth()) { Text("Voltar à preparação") }
                    } else if (!hasActiveNarration && hasMedia && guide.step.ordinal > NarrationGuideStep.VOICE.ordinal) {
                        OutlinedButton(onClick = { go(NarrationGuideStep.VOICE) }, modifier = Modifier.fillMaxWidth()) { Text("Voltar à geração de voz") }
                    }
                }
                if (guide.step != NarrationGuideStep.EXPORT) Button(
                    onClick = { onGuideChange(guide.advance(false, hasMedia, hasActiveNarration)) }, enabled = blocker == null && !protectingMedia,
                    modifier = Modifier.fillMaxWidth()) { Text("Confirmar e continuar") }
                if (guide.step.optional) OutlinedButton(onClick = {
                    onGuideChange(guide.advance(true, hasMedia, hasActiveNarration))
                }, enabled = blocker == null && !protectingMedia, modifier = Modifier.fillMaxWidth()) { Text("Dispensar etapa") }
                if (guide.step == NarrationGuideStep.EXPORT) OutlinedButton(onClick = {
                    onGuideChange(guide.advance(false, hasMedia, hasActiveNarration))
                }, enabled = blocker == null && !protectingMedia, modifier = Modifier.fillMaxWidth()) { Text("Marcar revisão final como conferida") }
                if (guide.step != NarrationGuideStep.MEDIA) OutlinedButton(
                    onClick = { go(guide.step.previous()) }, modifier = Modifier.fillMaxWidth()) { Text("Etapa anterior") }
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Sair / salvar projeto") }
            Spacer(Modifier.height(8.dp))
        }
    }
    if (showPlanner) NarrationScenePlannerDialog(project, script, { showPlanner = false }, onOpenScript = {
        showPlanner = false
        openScript(NarrationEntryPanel.SCRIPT)
    })
    if (showHelp) NarrationModeHelpDialog { showHelp = false }
    if (showChecklist) NarrationChecklistDialog(guide, onClose = { showChecklist = false }, onSelect = {
        go(it)
        showChecklist = false
    }, onReset = { showChecklist = false; showReset = true })
    if (showReset) AlertDialog(onDismissRequest = { showReset = false },
        title = { Text("Reiniciar conferência?") },
        text = { Text("Somente o checklist será reiniciado. Vídeos, roteiros, áudios e legendas não serão alterados.") },
        confirmButton = { TextButton(onClick = { showReset = false; onGuideChange(guide.resetReview()) }) { Text("Reiniciar") } },
        dismissButton = { TextButton(onClick = { showReset = false }) { Text("Cancelar") } })
    if (showPreflight) NarrationPreflightDialog(preflight, project.subtitles.size, { showPreflight = false })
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
