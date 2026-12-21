package alsistemas.alstudio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
internal fun AutoSubtitleEngineCard(title: String, detail: String, icon: ImageVector,
    onResume: (() -> Unit)?, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = ALStudioShapes.card,
        color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodySmall)
                if (onResume != null) TextButton(onClick = onResume) { Text("Continuar revisão") }
            }
        }
    }
}

@Composable
internal fun AutoSubtitleSetup(sources: List<AudioTrack>, selected: String?, onSource: (String?) -> Unit,
    full: SubtitleSpeechRange, range: SubtitleSpeechRange, custom: Boolean,
    onCustom: (Boolean) -> Unit, onRange: (SubtitleSpeechRange) -> Unit) {
    var showSources by remember { mutableStateOf(false) }
    if (sources.isEmpty()) Text("Fonte · Áudio dos clipes", style = MaterialTheme.typography.titleSmall)
    else Box {
        OutlinedButton(onClick = { showSources = true }, enabled = sources.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()) {
            Text(sources.firstOrNull { it.id == selected }?.title?.ifBlank { "Narração escolhida" }
                ?: "Áudio dos clipes", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = showSources, onDismissRequest = { showSources = false },
            modifier = Modifier.heightIn(max = 260.dp)) {
            DropdownMenuItem(text = { Text("Áudio dos clipes") }, onClick = {
                onSource(null); showSources = false
            })
            sources.forEach { audio ->
                DropdownMenuItem(text = {
                    Text(audio.title.ifBlank { "Narração escolhida" }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }, onClick = { onSource(audio.id); showSources = false })
            }
        }
    }
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CompactIconTile("Projeto inteiro", Icons.Default.Movie, Modifier.weight(1f).fillMaxHeight(),
            selected = !custom, exclusive = true) { onCustom(false) }
        CompactIconTile("Escolher trecho", Icons.Default.ContentCut, Modifier.weight(1f).fillMaxHeight(),
            selected = custom, exclusive = true, enabled = full.durationMs > 0L) {
            if (!custom && range.durationMs > SubtitleSpeechDraft.MAX_OPERATION_MS)
                onRange(SubtitleSpeechRange(0L, SubtitleSpeechDraft.MAX_OPERATION_MS))
            onCustom(true)
        }
    }
    if (custom) SubtitleSpeechRangeFields(range, full, onRange)
    if (selected == null && range.durationMs > SubtitleSpeechDraft.MAX_OPERATION_MS)
        Text("Escolha um trecho de até 10 minutos.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error)
}

@Composable
private fun SubtitleSpeechRangeFields(range: SubtitleSpeechRange, limit: SubtitleSpeechRange,
    onRange: (SubtitleSpeechRange) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TimeDigitsField("Início", range.startMs, limit.endMs,
            valid = { it >= limit.startMs && it < range.endMs },
            onCommit = { onRange(range.copy(startMs = it)) }, modifier = Modifier.weight(1f), compact = true)
        TimeDigitsField("Fim", range.endMs, limit.endMs,
            valid = { it > range.startMs && it <= limit.endMs },
            onCommit = { onRange(range.copy(endMs = it)) }, modifier = Modifier.weight(1f), compact = true)
    }
}

@Composable
internal fun AutoSubtitleReviewList(results: List<SubtitleCue>, review: Set<String>, message: String,
    appearance: SubtitleAppearanceMode, onAppearance: (SubtitleAppearanceMode) -> Unit,
    size: Int, onSize: (Int) -> Unit, replace: Boolean, onReplace: (Boolean) -> Unit,
    project: VideoProject, range: SubtitleSpeechRange, decisions: Map<String, String>, names: Map<String, String>,
    onDecision: (String, String) -> Unit, onName: (String, String) -> Unit,
    onNew: () -> Unit, onRedo: () -> Unit, onEdit: (SubtitleCue) -> Unit,
    onMerge: (SubtitleCue) -> Unit = {}, onSplit: (SubtitleCue, Int) -> Unit = { _, _ -> },
    originalResults: List<SubtitleCue>? = null, language: String? = null, narration: AudioTrack? = null,
    translationControls: @Composable () -> Unit = {}) {
    var appearanceOpen by remember { mutableStateOf(false) }
    var expandedCueId by remember { mutableStateOf<String?>(null) }
    var previewCueId by remember { mutableStateOf<String?>(null) }
    val previewCue = remember(results, previewCueId, project.durationMs) {
        results.firstOrNull { it.id == previewCueId && SubtitleReviewPlaybackPolicy.window(it, project.durationMs, false) != null }
    }
    val listState = rememberLazyListState()
    var replayRequest by remember { mutableIntStateOf(0) }
    fun openPreview(cue: SubtitleCue) {
        expandedCueId = cue.id
        previewCueId = cue.id
        replayRequest++
    }
    LaunchedEffect(previewCueId) {
        val index = results.indexOfFirst { it.id == previewCueId }
        if (index >= 0 && previewCue != null) listState.scrollToItem(index + 1)
    }
    val previous = previewCue?.let { SubtitleReviewPlaybackPolicy.adjacent(results, it.id, -1, project.durationMs) }
    val nextPreview = previewCue?.let { SubtitleReviewPlaybackPolicy.adjacent(results, it.id, 1, project.durationMs) }
    var splitCue by remember { mutableStateOf<SubtitleCue?>(null) }
    splitCue?.let { cue ->
        val words = SubtitleWordEffects.wordRanges(cue.text)
        var boundary by remember(cue.id) { mutableStateOf(words.size / 2) }
        AlertDialog(onDismissRequest = { splitCue = null }, title = { Text("Dividir legenda") }, text = {
            Column {
                Text("Escolha a última palavra da primeira parte")
                Slider(value = boundary.toFloat(), onValueChange = { boundary = it.toInt().coerceIn(1, words.size - 1) },
                    valueRange = 1f..maxOf(2, words.size - 1).toFloat(), enabled = words.size > 2,
                    steps = (words.size - 3).coerceAtLeast(0))
                Text(cue.text.substring(0, words[boundary - 1].last + 1).trim())
                HorizontalDivider()
                Text(cue.text.substring(words[boundary].first).trim())
                if (!SubtitleWordEffects.hasIndividualTimes(cue)) Text("Horário estimado; confira pelo áudio.")
            }
        }, confirmButton = { TextButton(onClick = { onSplit(cue, boundary); splitCue = null }) { Text("Dividir") } },
            dismissButton = { TextButton(onClick = { splitCue = null }) { Text("Cancelar") } })
    }
    val hasSpeakers = remember(results) { results.any { it.speakerId != null } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val playerHeight = (maxHeight.value * .76f).coerceAtLeast(0f)
        val videoHeight = (maxHeight.value * .42f).coerceIn(100f, 310f)
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (previewCue != null) {
                SubtitleReviewPlayer(project, previewCue, results.indexOfFirst { it.id == previewCue.id }, results.size,
                    original = SubtitleReviewPlaybackPolicy.original(previewCue, originalResults),
                    translated = originalResults != null, language = language, narration = narration,
                    maxHeightDp = playerHeight, videoHeightDp = videoHeight, replayRequest = replayRequest,
                    onPrevious = previous?.let { cue -> { openPreview(cue) } },
                    onNext = nextPreview?.let { cue -> { openPreview(cue) } },
                    onClose = { previewCueId = null })
            }
            LazyColumn(Modifier.fillMaxWidth().weight(1f), state = listState, contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Text("Revisar ${results.size} legendas", style = MaterialTheme.typography.titleMedium)
                    if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
                    if (review.isNotEmpty()) Text("${review.size} com palavra alterada · confira o tempo pelo áudio",
                        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompactIconTile("Nova transcrição", Icons.Default.Refresh, Modifier.weight(1f).fillMaxHeight(), onClick = onNew)
                        CompactIconTile("Refazer intervalo", Icons.Default.ContentCut, Modifier.weight(1f).fillMaxHeight(), onClick = onRedo)
                        CompactIconTile("Aparência", Icons.Default.TextFields, Modifier.weight(1f).fillMaxHeight(),
                            detail = "$size sp", selected = appearanceOpen) { appearanceOpen = !appearanceOpen }
                    }
                    translationControls()
                    GeminiVoiceReviewUi(results, project.subtitleSpeakers, decisions, names, onDecision, onName)
                    if (appearanceOpen) {
                        listOf(SubtitleAppearanceMode.KARAOKE_ROSA to "Rosa do vídeo",
                            SubtitleAppearanceMode.CLASSIC_SRT to "Clássica (SRT)",
                            SubtitleAppearanceMode.KARAOKE_IA to "Karaokê IA").forEach { (mode, label) ->
                            FilterChip(appearance == mode, { onAppearance(mode) }, label = { Text(label) })
                        }
                        Text("Tamanho · $size sp")
                        Slider(value = size.toFloat(), onValueChange = { onSize(it.toInt().coerceIn(12, 30)) },
                            valueRange = 12f..30f)
                    }
                    if (project.subtitles.any(range::contains)) Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(replace, onReplace)
                        Text("Substituir só legendas inteiras dentro do trecho",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                itemsIndexed(results, key = { _, cue -> cue.id }) { index, cue ->
                    val expanded = expandedCueId == cue.id
                    fun selectCue() {
                        expandedCueId = if (expanded) null else cue.id
                    }
                    val next = results.getOrNull(index + 1)
                    val canSplit = SubtitleWordEffects.wordRanges(cue.text).size >= 2 && cue.endMs - cue.startMs >= 2
                    val canMerge = next != null && cue.speakerId == next.speakerId && cue.endMs <= next.startMs
                    Surface(modifier = Modifier.fillMaxWidth(), shape = ALStudioShapes.card,
                        color = if (previewCue?.id == cue.id) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f).clickable(onClickLabel = "Selecionar legenda") { selectCue() }
                                    .padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    if (hasSpeakers) {
                                        Text(GeminiDiarizationPolicy.reviewLabel(cue.speakerId, project.subtitleSpeakers,
                                            decisions, names), color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelMedium)
                                    }
                                    Text(cue.text, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    Text("${formatPipMs(cue.startMs)} – ${formatPipMs(cue.endMs)}",
                                        style = MaterialTheme.typography.labelSmall)
                                    if (cue.id in review) Text("Confira o karaokê", color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelSmall)
                                }
                                if (SubtitleReviewPlaybackPolicy.window(cue, project.durationMs, false) != null) {
                                    IconButton(onClick = { openPreview(cue) }) {
                                        Icon(Icons.Default.PlayArrow, if (previewCue?.id == cue.id) "Reouvir trecho" else "Ver trecho",
                                            tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                IconButton(onClick = { selectCue() }) {
                                    Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        if (expanded) "Recolher ações da legenda" else "Mostrar ações da legenda")
                                }
                            }
                            if (expanded) {
                                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    ReviewPlayerAction("Editar", Icons.Default.Edit, Modifier.weight(1f).fillMaxHeight()) { onEdit(cue) }
                                    ReviewPlayerAction("Dividir legenda", Icons.Default.ContentCut, Modifier.weight(1f).fillMaxHeight(),
                                        enabled = canSplit) { splitCue = cue }
                                    ReviewPlayerAction("Unir à próxima", Icons.Default.CallMerge, Modifier.weight(1f).fillMaxHeight(),
                                        enabled = canMerge) { onMerge(cue) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AutoSubtitleCueReview(project: VideoProject, cue: SubtitleCue, text: String, onText: (String) -> Unit,
    track: AudioTrack?, limits: SubtitleSpeechRange, cloud: Boolean, marked: Boolean, canUseGemini: Boolean,
    onSave: () -> Unit, onBack: () -> Unit, onLips: () -> Unit, onRun: (SubtitleSpeechRange, Boolean) -> Unit) {
    var playback by remember(cue.id) { mutableStateOf<Boolean?>(null) }
    val baseRange = SubtitleSpeechRange(cue.startMs, cue.endMs)
    val alignedWindow = SubtitleSpeechRange(maxOf(limits.startMs, cue.startMs - 450),
        minOf(limits.endMs, cue.endMs + 450))
    var range by remember(cue.id) { mutableStateOf(baseRange) }
    var showRedo by remember(cue.id) { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Revisar trecho", style = MaterialTheme.typography.titleMedium)
        Text("${formatPipMs(cue.startMs)} – ${formatPipMs(cue.endMs)}")
        OutlinedTextField(value = text, onValueChange = { onText(it.take(500)) }, label = { Text("Texto") },
            modifier = Modifier.fillMaxWidth(), maxLines = 5)
        if (marked || SubtitleTextRetiming.edit(cue, text).needsAlignment)
            Text("Palavras alteradas. Os tempos dessas palavras são aproximados até conferir pelo áudio.",
                style = MaterialTheme.typography.bodySmall)
        playback?.let { video ->
            key(video, cue.id) { AutoSubtitlePlayback(project, cue, text, baseRange, track, video) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { playback = if (playback == false) null else false },
                modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 5.dp)) {
                Icon(Icons.Default.PlayArrow, null, Modifier.size(16.dp))
                Text(if (playback == false) "Parar áudio" else "Ouvir trecho", maxLines = 1)
            }
            OutlinedButton(onClick = { playback = if (playback == true) null else true },
                modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 5.dp)) {
                Text(if (playback == true) "Fechar vídeo" else "Ver trecho", maxLines = 1)
            }
        }
        Text(if (track != null) "Ouvir trecho usa a narração selecionada. Ver trecho usa o som dos clipes."
            else "Ouça o trecho ou veja a legenda sobre os clipes.", style = MaterialTheme.typography.labelSmall)
        if (cloud) Text("Os ajustes pelo áudio abaixo enviam somente o trecho escolhido ao Gemini.",
            style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { onRun(alignedWindow, true) },
            enabled = alignedWindow.durationMs > 0 && text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()) {
            Text(if (cloud) "Enviar trecho e ajustar pelo áudio" else "Ajustar pelo áudio")
        }
        OutlinedButton(onClick = onLips, enabled = canUseGemini && text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()) { Text("Conferir pela boca · Gemini") }
        TextButton(onClick = { showRedo = !showRedo }) { Text(if (showRedo) "Ocultar intervalo" else "Refazer trecho") }
        if (showRedo) {
            SubtitleSpeechRangeFields(range, limits) { range = it }
            Text("As legendas fora deste intervalo não mudam.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { onRun(range, false) }, enabled = range.durationMs in
                1L..SubtitleSpeechDraft.MAX_OPERATION_MS, modifier = Modifier.fillMaxWidth()) {
                Text(if (cloud) "Enviar e refazer este trecho" else "Refazer este trecho offline")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onBack) { Text("Voltar") }
            Button(onClick = onSave, enabled = text.isNotBlank()) { Text("Salvar texto") }
        }
    }
}

@Composable
internal fun AutoSubtitleRedoReview(limit: SubtitleSpeechRange, cloud: Boolean,
    onBack: () -> Unit, onRedo: (SubtitleSpeechRange) -> Unit) {
    var range by remember(limit) { mutableStateOf(
        SubtitleSpeechRange(limit.startMs, minOf(limit.endMs, limit.startMs + 5000))) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Refazer intervalo", style = MaterialTheme.typography.titleMedium)
        Text("Use este ajuste inclusive se faltou uma fala. As legendas fora da janela ficam intactas.")
        SubtitleSpeechRangeFields(range, limit) { range = it }
        if (cloud) Text("Envia somente o áudio deste intervalo ao Gemini e pode consumir cota.",
            style = MaterialTheme.typography.bodySmall)
        Button(onClick = { onRedo(range) }, enabled = range.durationMs in 1L..SubtitleSpeechDraft.MAX_OPERATION_MS,
            modifier = Modifier.fillMaxWidth()) {
            Text(if (cloud) "Enviar e refazer intervalo" else "Refazer intervalo offline")
        }
        TextButton(onClick = onBack) { Text("Voltar à revisão") }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun AutoSubtitlePlayback(project: VideoProject, cue: SubtitleCue, text: String,
    range: SubtitleSpeechRange, track: AudioTrack?, video: Boolean) {
    val context = LocalContext.current
    val engine = remember { diagnosticPlayer(context) }
    var playAt by remember { mutableLongStateOf(range.startMs) }
    var problem by remember { mutableStateOf("") }
    val aspect by produceState(16f / 9f, range, video) {
        if (video) {
            val clip = subtitleSpeechSlice(project, range).clips.firstOrNull()
            if (clip != null) value = withContext(Dispatchers.IO) { mediaAspect(context, clip.uri, clip.isImage) }
        }
    }
    DisposableEffect(engine) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                problem = "Não foi possível reproduzir a fonte escolhida."
            }
        }
        engine.addListener(listener)
        onDispose { engine.removeListener(listener); engine.release() }
    }
    LaunchedEffect(engine, range, track, video) {
        try {
            val media = prepareSubtitleSpeechSource(context, project, if (video) null else track, range)
            engine.setMediaItems(media.project.clips.map(ClipMediaItems::playback))
            engine.prepare()
            engine.play()
            while (video) {
                playAt = media.offsetMs + projectPosition(engine, media.project.clips, media.project.durationMs)
                delay(40)
            }
        } catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) { problem = "Não foi possível reproduzir a fonte escolhida." }
    }
    if (problem.isNotBlank()) Text(problem, color = MaterialTheme.colorScheme.error)
    else if (video) InlineVideoPreview(aspect, maxHeightDp = 220f) {
        AndroidView(factory = { host -> previewPlayer(host).apply { useController = false; player = engine } },
            modifier = Modifier.fillMaxSize(), update = { it.player = engine })
        if (playAt >= cue.startMs && playAt < cue.endMs) SubtitleOverlayOnFrame(cue.copy(text = text), editable = false, playbackMs = playAt)
    } else Text("Reproduzindo a fonte escolhida…", style = MaterialTheme.typography.labelSmall)
}


@Composable
internal fun SubtitleTranslationDestination(value: String, modifier: Modifier = Modifier,
    enabled: Boolean = true, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier, propagateMinConstraints = true) {
        CompactIconTile("Destino", Icons.Default.Language, Modifier.fillMaxSize(),
            detail = SubtitleTranslationPolicy.destinations[value] ?: value, enabled = enabled) { expanded = true }
        DropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            SubtitleTranslationPolicy.destinations.forEach { (code, label) ->
                DropdownMenuItem(text = { Text(label) }, onClick = { onChange(code); expanded = false })
            }
        }
    }
}
