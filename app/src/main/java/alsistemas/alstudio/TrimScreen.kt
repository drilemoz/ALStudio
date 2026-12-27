package alsistemas.alstudio

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private data class TrimHistoryFrame(val project: VideoProject, val selectedId: String, val marks: Map<String, TrimWindow>)

/** Editor de cortes de uma tela: prévia, faixa de quadros e três verbos simples.
 * Toda edição passa pelo projeto, nunca altera a mídia original. */
@OptIn(UnstableApi::class)
@Composable
internal fun TrimScreen(
    p: VideoProject, selectedId: String, globalMs: Long, back: () -> Unit,
    update: (VideoProject) -> Boolean, selected: (String) -> Unit,
    onDone: (VideoProject) -> Unit
) {
    val context = LocalContext.current
    val clip = p.clips.firstOrNull { it.id == selectedId } ?: p.clips.firstOrNull()
    val undo = remember(p.id) { mutableStateListOf<TrimHistoryFrame>() }
    val redo = remember(p.id) { mutableStateListOf<TrimHistoryFrame>() }
    var editStart by remember(selectedId) { mutableStateOf<Boolean?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var showPrecise by remember { mutableStateOf(false) }
    var askDeleteClip by remember { mutableStateOf(false) }
    var askRemove by remember { mutableStateOf(false) }
    val marks = remember(p.id) { mutableStateMapOf<String, TrimWindow>() }
    val currentWindow = clip?.let(TrimMarksPolicy::clipWindow) ?: TrimWindow(0L, 0L)
    val keep = clip?.id?.let { marks[it] } ?: currentWindow
    var removing by remember(clip?.id, currentWindow) { mutableStateOf<TrimWindow?>(null) }
    val shownRange = removing ?: keep
    val hasMarks = clip != null && keep != currentWindow
    val canRemove = removing?.let { TrimMarksPolicy.canRemove(keep, it, p.clips.size > 1) } ?: false
    var playbackRequest by remember(clip?.id) { mutableIntStateOf(0) }
    var removeRequest by remember(clip?.id) { mutableIntStateOf(0) }
    var speed by remember(clip?.id) { mutableFloatStateOf(1f) }
    var loop by remember(clip?.id) { mutableStateOf(false) }
    fun checkpoint() {
        undo.add(TrimHistoryFrame(p, clip?.id.orEmpty(), marks.toMap()))
        if (undo.size > 15) undo.removeAt(0)
        redo.clear()
    }
    fun setKeep(id: String, changed: TrimWindow, saveHistory: Boolean = true) {
        if (changed == keep) return
        if (saveHistory) checkpoint()
        if (changed == currentWindow) marks.remove(id) else marks[id] = changed
    }
    fun notifyUser(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    fun commit(next: VideoProject, targetId: String): Boolean {
        if (next == p) return false
        if (!update(next)) {
            notifyUser("Não foi possível salvar a edição. Tente novamente.")
            return false
        }
        checkpoint()
        selected(targetId)
        return true
    }
    fun restore(history: SnapshotStateList<TrimHistoryFrame>, inverse: SnapshotStateList<TrimHistoryFrame>) {
        if (history.isEmpty()) return
        val snapshot = history.last()
        if (snapshot.project == p || update(snapshot.project)) {
            history.removeAt(history.lastIndex)
            inverse.add(TrimHistoryFrame(p, clip?.id.orEmpty(), marks.toMap()))
            marks.clear()
            marks.putAll(snapshot.marks)
            playbackRequest++
            selected(snapshot.selectedId)
        } else notifyUser("Não foi possível recuperar a edição.")
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
        .background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back, modifier = Modifier.size(46.dp)) {
                Icon(Icons.Default.ArrowBack, "Voltar ao editor")
            }
            Column(Modifier.weight(1f).padding(start = 3.dp)) {
                Text("Cortar vídeo", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium)
            }
            IconButton(onClick = {
                if (removing != null) { removing = null; playbackRequest++ }
                else restore(undo, redo)
            }, enabled = undo.isNotEmpty() || removing != null) {
                Icon(Icons.Default.Undo, "Desfazer")
            }
            IconButton(onClick = { restore(redo, undo) }, enabled = redo.isNotEmpty() && removing == null) {
                Icon(Icons.Default.Redo, "Refazer")
            }
            Box {
                IconButton(onClick = { menuOpen = true }, enabled = removing == null) {
                    Icon(Icons.Default.MoreVert, "Mais ferramentas")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    if (clip != null && !clip.isImage) {
                        DropdownMenuItem(text = { Text("Repetir o resultado") },
                            leadingIcon = { Icon(if (loop) Icons.Default.Check else Icons.Default.Repeat, null) },
                            onClick = { menuOpen = false; loop = !loop })
                        PreviewPlayback.SPEEDS.forEach { factor ->
                            DropdownMenuItem(text = { Text("Velocidade ${PreviewPlayback.label(factor)}") },
                                leadingIcon = { Icon(if (speed == factor) Icons.Default.Check else Icons.Default.Speed, null) },
                                onClick = { menuOpen = false; speed = factor })
                        }
                        HorizontalDivider()
                    }
                    DropdownMenuItem(text = { Text("Ajuste preciso") },
                        leadingIcon = { Icon(Icons.Default.Edit, null) },
                        onClick = { menuOpen = false; showPrecise = true }, enabled = clip != null && !clip.isImage && removing == null)
                    DropdownMenuItem(text = { Text("Mover clipe para antes") },
                        leadingIcon = { Icon(Icons.Default.ArrowBack, null) },
                        onClick = {
                            menuOpen = false
                            clip?.let { current ->
                                val i = p.clips.indexOfFirst { it.id == current.id }
                                if (i > 0) {
                                    val reordered = p.clips.toMutableList()
                                    val displaced = reordered.removeAt(i)
                                    reordered.add(i - 1, displaced)
                                    commit(p.copy(clips = reordered), current.id)
                                }
                            }
                        }, enabled = clip != null && p.clips.indexOfFirst { it.id == clip.id } > 0)
                    DropdownMenuItem(text = { Text("Mover clipe para depois") },
                        leadingIcon = { Icon(Icons.Default.ArrowForward, null) },
                        onClick = {
                            menuOpen = false
                            clip?.let { current ->
                                val i = p.clips.indexOfFirst { it.id == current.id }
                                if (i >= 0 && i < p.clips.lastIndex) {
                                    val reordered = p.clips.toMutableList()
                                    val displaced = reordered.removeAt(i)
                                    reordered.add(i + 1, displaced)
                                    commit(p.copy(clips = reordered), current.id)
                                }
                            }
                        }, enabled = clip != null && p.clips.indexOfFirst { it.id == clip.id } in 0 until p.clips.lastIndex)
                    if (clip != null && !clip.isImage) DropdownMenuItem(
                        text = { Text("Selecionar intervalo para remover") },
                        leadingIcon = { Icon(Icons.Default.DeleteSweep, null) },
                        onClick = {
                            menuOpen = false
                            removeRequest++
                        }, enabled = keep.durationMs >= 2 * TrimLogic.MIN_SEGMENT_MS)
                    DropdownMenuItem(text = { Text("Excluir clipe") },
                        leadingIcon = { Icon(Icons.Default.DeleteOutline, null) },
                        onClick = { menuOpen = false; askDeleteClip = true }, enabled = p.clips.size > 1)
                }
            }
            Button(onClick = {
                val amended = TrimMarksPolicy.applyAll(p, marks)
                if (amended == null) notifyUser("Ajuste o trecho antes de concluir.")
                else onDone(amended)
            }, enabled = removing == null, shape = ALStudioShapes.card,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)) {
                Text("Salvar", maxLines = 1)
            }
        }
        if (clip == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Adicione um vídeo no editor para começar.")
            }
            return@Column
        }
        if (clip.isImage) {
            TrimImageDuration(p, clip, update) { changed ->
                val amended = TrimMarksPolicy.applyAll(changed, marks)
                if (amended == null) notifyUser("Ajuste o trecho antes de concluir.")
                else onDone(amended)
            }
            return@Column
        }
        val screenHeight = LocalConfiguration.current.screenHeightDp
        val controlsLimit = (screenHeight * .55f).coerceIn(128f, 470f).dp
        val player = remember(clip.id) {
            diagnosticPlayer(context).apply { repeatMode = Player.REPEAT_MODE_OFF }
        }
        var cursorMs by remember(clip.id, clip.uri) { mutableLongStateOf(TrimTimelineEdit.cursorFor(p, clip)) }
        var isPlaying by remember(clip.id) { mutableStateOf(false) }
        var activeMediaWindow by remember(player) { mutableStateOf<TrimWindow?>(null) }
        var playingCut by remember(player) { mutableStateOf(false) }
        val frameFps by produceState<Float?>(null, clip.uri) {
            value = withContext(Dispatchers.IO) { VideoFrameRate.read(context, clip.uri) }
        }
        val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
        DisposableEffect(player, lifecycle) {
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) player.pause()
            }
            lifecycle.addObserver(observer)
            onDispose { lifecycle.removeObserver(observer) }
        }
        DisposableEffect(player) { onDispose { player.release() } }
        LaunchedEffect(player, loop, playingCut) {
            player.repeatMode = if (loop && playingCut) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        }
        LaunchedEffect(player, speed) { player.setPlaybackParameters(PlaybackParameters(speed)) }
        fun load(window: TrimWindow, at: Long, autoPlay: Boolean) {
            player.pause()
            activeMediaWindow = window
            cursorMs = window.clamp(at)
            // A faixa de mídia termina na marca. Não depende da frequência de atualização da UI.
            val media = ClipMediaItems.playback(clip.copy(startMs = window.startMs, endMs = window.endMs))
            player.setMediaItem(media, cursorMs - window.startMs)
            player.prepare()
            if (autoPlay) player.play()
        }
        LaunchedEffect(player, clip.uri, currentWindow, playbackRequest) {
            playingCut = false
            load(currentWindow, cursorMs, false)
        }
        LaunchedEffect(player) {
            while (true) {
                val window = activeMediaWindow
                isPlaying = player.isPlaying
                if (window != null) {
                    val localMs = player.currentPosition
                    if (TrimPreviewEndPolicy.reachedEnd(localMs, window.durationMs,
                            player.playbackState == Player.STATE_ENDED)) {
                        if (player.repeatMode == Player.REPEAT_MODE_ONE && player.playWhenReady) {
                            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
                            delay(20L)
                            continue
                        }
                        if (player.playWhenReady) player.pause()
                        cursorMs = window.endMs
                        isPlaying = false
                    } else if (player.isPlaying) {
                        cursorMs = window.clamp(window.startMs + localMs)
                    }
                }
                delay(35L)
            }
        }
        fun pauseAtCursor(): Long {
            val window = activeMediaWindow
            if (player.isPlaying && window != null)
                cursorMs = window.clamp(window.startMs + player.currentPosition)
            player.pause()
            return cursorMs
        }
        fun seek(ms: Long) {
            player.pause()
            val target = currentWindow.clamp(ms)
            if (playingCut || activeMediaWindow != currentWindow) {
                playingCut = false
                load(currentWindow, target, false)
            } else {
                cursorMs = target
                player.seekTo((target - currentWindow.startMs).coerceAtMost((currentWindow.durationMs - 1L).coerceAtLeast(0L)))
            }
        }
        LaunchedEffect(clip.id, removeRequest) {
            if (removeRequest > 0) {
                val center = pauseAtCursor()
                val width = minOf(1800L, keep.durationMs / 2)
                val raw = (center - width / 2).coerceIn(keep.startMs, keep.endMs - width)
                val begin = when {
                    raw - keep.startMs < TrimLogic.MIN_SEGMENT_MS -> keep.startMs
                    keep.endMs - raw - width < TrimLogic.MIN_SEGMENT_MS -> keep.endMs - width
                    else -> raw
                }
                removing = TrimWindow(begin, begin + width)
            }
        }
        fun mark(start: Boolean) {
            val changed = TrimMarksPolicy.mark(currentWindow, keep, pauseAtCursor(), start)
            if (changed == null) notifyUser("Deixe pelo menos 0,25 s entre início e fim.")
            else setKeep(clip.id, changed)
        }
        editStart?.let { start ->
            var text by remember(clip.id, start) {
                mutableStateOf(trimClock((if (start) shownRange.startMs else shownRange.endMs) - clip.startMs))
            }
            val candidate = parseTrimClock(text)?.takeIf { it <= clip.durationMs }?.let {
                if (start) shownRange.copy(startMs = clip.startMs + it) else shownRange.copy(endMs = clip.startMs + it)
            }
            val valid = candidate != null && TrimMarksPolicy.containsValid(if (removing == null) currentWindow else keep, candidate)
            AlertDialog(onDismissRequest = { editStart = null },
                title = { Text(if (start) "Ajustar início" else "Ajustar fim") },
                text = {
                    OutlinedTextField(value = text, onValueChange = { text = it.take(16) },
                        label = { Text("Tempo no clipe") }, singleLine = true, isError = !valid,
                        supportingText = { Text(if (valid) "Exemplo: 00:05.125 ou 5,125" else "Confira os limites. Mínimo de 0,25 s.") })
                },
                confirmButton = { TextButton(enabled = valid, onClick = {
                    candidate?.let {
                        if (removing == null) setKeep(clip.id, it) else removing = it
                        seek(if (start) it.startMs else it.endMs)
                    }
                    editStart = null
                }) { Text("Aplicar") } },
                dismissButton = { TextButton(onClick = { editStart = null }) { Text("Cancelar") } })
        }
        LaunchedEffect(removing != null, showPrecise, askRemove) {
            if (showPrecise || askRemove || playingCut) pauseAtCursor()
        }
        fun previewCut() {
            if (playingCut && player.playWhenReady) {
                pauseAtCursor()
                return
            }
            playingCut = true
            if (removing == null) load(keep, keep.startMs, true)
            else load(shownRange, shownRange.startMs, true)
        }
        // A prévia ocupa a área livre e mantém a proporção original no Media3 PlayerView.
        Box(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF111115))
            .padding(vertical = 2.dp), contentAlignment = Alignment.Center) {
            AndroidView(factory = { ctx -> previewPlayer(ctx).apply {
                this.player = player
                useController = false
                setBackgroundColor(android.graphics.Color.BLACK)
            } }, modifier = Modifier.fillMaxSize(), update = { it.player = player })
        }
        Surface(tonalElevation = 2.dp,
            shape = ALStudioShapes.sheet,
            color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().heightIn(max = controlsLimit)
                .verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(if (removing != null) "Escolha o que sai"
                        else if (p.clips.size > 1) "Trecho ${p.clips.indexOfFirst { it.id == clip.id } + 1}/${p.clips.size}"
                        else "Arraste as bordas amarelas",
                        fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.weight(1f))
                    Text("${trimSeconds(cursorMs - clip.startMs)} / ${trimSeconds(clip.durationMs)}",
                        fontWeight = FontWeight.Medium, style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
                TrimVisualTimeline(uri = clip.uri, clipStartMs = clip.startMs, clipEndMs = clip.endMs,
                    cursorMs = cursorMs, rangeStartMs = shownRange.startMs, rangeEndMs = shownRange.endMs,
                    handleStartMs = if (removing != null) keep.startMs else clip.startMs,
                    handleEndMs = if (removing != null) keep.endMs else clip.endMs,
                    removing = removing != null,
                    onSeek = { seek(it) },
                    onDragBegin = { if (removing == null) checkpoint() },
                    onRangeChange = { newStart, newEnd, point ->
                        val changed = TrimWindow(newStart, newEnd)
                        if (removing != null) removing = changed else setKeep(clip.id, changed, saveHistory = false)
                        seek(point)
                    })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TrimTimeCell("Início", shownRange.startMs - clip.startMs, Modifier.weight(1f)) {
                        pauseAtCursor(); editStart = true
                    }
                    TrimTimeCell("Fim", shownRange.endMs - clip.startMs, Modifier.weight(1f)) {
                        pauseAtCursor(); editStart = false
                    }
                    TrimTimeCell("Vai ficar com", if (removing == null) keep.durationMs else keep.durationMs - shownRange.durationMs,
                        Modifier.weight(1f), null)
                }
                // Trechos: botões pequenos e tocáveis, sem os cartões antigos ocupando a tela.
                if (p.clips.size > 1 && removing == null) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    p.clips.forEachIndexed { index, item ->
                        val active = item.id == clip.id
                        Surface(onClick = { player.pause(); selected(item.id) },
                            shape = ALStudioShapes.item,
                            color = if (active) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.height(35.dp)) {
                            Row(Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text("${index + 1}", fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp)
                                Spacer(Modifier.width(6.dp))
                                Text(formatPipMs(item.durationMs), fontSize = 11.sp,
                                    maxLines = 1)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val canBack = cursorMs > currentWindow.startMs
                    val canForward = cursorMs < currentWindow.endMs
                    RepeatStepButton("−0,1 s", "Voltar um décimo de segundo", canBack,
                        Modifier.weight(1f)) { seek(cursorMs - 100L) }
                    RepeatStepButton("Voltar\num tiquinho", "Voltar aproximadamente um quadro", canBack,
                        Modifier.weight(1f)) { seek(TrimMarksPolicy.step(currentWindow, cursorMs, -1, frameFps)) }
                    FilledIconButton(onClick = {
                        if (player.playWhenReady) pauseAtCursor() else {
                            val at = cursorMs.takeIf { it >= shownRange.startMs && it < shownRange.endMs } ?: shownRange.startMs
                            playingCut = true
                            load(shownRange, at, true)
                        }
                    }, modifier = Modifier.size(56.dp)) {
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            if (isPlaying) "Pausar" else "Reproduzir seleção")
                    }
                    RepeatStepButton("Avançar\num tiquinho", "Avançar aproximadamente um quadro", canForward,
                        Modifier.weight(1f)) { seek(TrimMarksPolicy.step(currentWindow, cursorMs, 1, frameFps)) }
                    RepeatStepButton("+0,1 s", "Avançar um décimo de segundo", canForward,
                        Modifier.weight(1f)) { seek(cursorMs + 100L) }
                }
                OutlinedButton(onClick = ::previewCut, shape = ALStudioShapes.card,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Default.Visibility, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (playingCut && isPlaying) "Pausar" else if (removing != null) "Ver trecho" else "Ver resultado")
                }
                if (removing != null) {
                    Text("A faixa laranja marca o intervalo que vai sair.", style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { removing = null; pauseAtCursor() }, modifier = Modifier.weight(1f)) {
                            Text("Cancelar")
                        }
                        Button(onClick = { askRemove = true }, enabled = canRemove, modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                            Text("Apagar trecho")
                        }
                    }
                } else {
                    if (!TrimLogic.canSplit(keep.startMs, keep.endMs, cursorMs)) Text(
                        "Para cortar, arraste a linha branca para o meio do vídeo.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TrimMainAction(Icons.Default.FirstPage, "Começar aqui",
                            cursorMs > keep.startMs && cursorMs <= keep.endMs - TrimLogic.MIN_SEGMENT_MS,
                            Modifier.weight(1f)) { mark(true) }
                        TrimMainAction(Icons.Default.LastPage, "Terminar aqui",
                            cursorMs < keep.endMs && cursorMs >= keep.startMs + TrimLogic.MIN_SEGMENT_MS,
                            Modifier.weight(1f)) { mark(false) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TrimMainAction(Icons.Default.ContentCut, "Separar em 2",
                            TrimLogic.canSplit(keep.startMs, keep.endMs, cursorMs), Modifier.weight(1f)) {
                            val point = pauseAtCursor()
                            val base = if (hasMarks) TrimSaveLogic.applyPending(p, clip.id, keep.startMs, keep.endMs) else p
                            val next = base?.let { TrimTimelineEdit.split(it, clip.id, point) }
                            if (next == null) notifyUser("Escolha um ponto dentro da parte mantida.")
                            else if (commit(next.project, next.selectedClipId)) marks.remove(clip.id)
                        }
                        TrimMainAction(Icons.Default.DeleteOutline, "Apagar um pedaço",
                            keep.durationMs >= 2 * TrimLogic.MIN_SEGMENT_MS, Modifier.weight(1f)) { removeRequest++ }
                    }
                }
            }
        }
    }
    val removal = removing
    if (clip != null && askRemove && removal != null) {
        AlertDialog(onDismissRequest = { askRemove = false },
            title = { Text("Remover esse pedaço?") },
            text = { Text("De ${formatPipMs(removal.startMs - clip.startMs)} até " +
                "${formatPipMs(removal.endMs - clip.startMs)}. O restante será unido. O original não muda.") },
            confirmButton = {
                Button(onClick = {
                    askRemove = false
                    val base = if (hasMarks) TrimSaveLogic.applyPending(p, clip.id, keep.startMs, keep.endMs) else p
                    val next = base?.let { TrimRemoveRange.apply(it, clip.id, removal.startMs, removal.endMs) }
                    if (next == null) notifyUser("Arraste as bordas para preservar os trechos restantes.")
                    else if (commit(next.project, next.selectedClipId)) {
                        marks.remove(clip.id)
                        removing = null
                    }
                }, enabled = canRemove, shape = ALStudioShapes.button) { Text("Remover") }
            }, dismissButton = { TextButton(onClick = { askRemove = false }) { Text("Cancelar") } })
    }
    if (clip != null && askDeleteClip) {
        AlertDialog(onDismissRequest = { askDeleteClip = false },
            title = { Text("Excluir o clipe ${p.clips.indexOfFirst { it.id == clip.id } + 1}?") },
            text = { Text("Somente este trecho será removido do projeto. O arquivo original permanece salvo.") },
            confirmButton = {
                TextButton(onClick = {
                    askDeleteClip = false
                    TrimTimelineEdit.remove(p, clip.id)?.let {
                        if (commit(it.project, it.selectedClipId)) marks.remove(clip.id)
                    }
                }) { Text("Excluir") }
            }, dismissButton = { TextButton(onClick = { askDeleteClip = false }) { Text("Cancelar") } })
    }
    if (clip != null && showPrecise && !clip.isImage) {
        var preciseStart by remember(clip.id, showPrecise) { mutableLongStateOf(keep.startMs) }
        var preciseEnd by remember(clip.id, showPrecise) { mutableLongStateOf(keep.endMs) }
        AlertDialog(onDismissRequest = { showPrecise = false },
            title = { Text("Ajuste preciso") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Opcional: escolha os horários exatos do trecho que deseja manter.",
                        style = MaterialTheme.typography.bodySmall)
                    TimeDigitsField("Início na origem", preciseStart, clip.sourceDurationMs,
                        valid = { TrimLogic.valid(it, preciseEnd, clip.sourceDurationMs) },
                        autoApply = true, onCommit = { preciseStart = it })
                    TimeDigitsField("Fim na origem", preciseEnd, clip.sourceDurationMs,
                        valid = { TrimLogic.valid(preciseStart, it, clip.sourceDurationMs) },
                        autoApply = true, onCommit = { preciseEnd = it })
                }
            }, confirmButton = {
                TextButton(onClick = {
                    val changed = TrimWindow(preciseStart, preciseEnd)
                    if (TrimMarksPolicy.containsValid(currentWindow, changed)) {
                        setKeep(clip.id, changed)
                        showPrecise = false
                        removing = null
                    } else {
                        // O ajuste avançado ainda pode trazer de volta bordas da mídia original.
                        val next = TrimSaveLogic.applyPending(p, clip.id, preciseStart, preciseEnd)
                        if (next == null) notifyUser("Início e fim inválidos.")
                        else if (commit(next, clip.id)) { marks.remove(clip.id); showPrecise = false }
                    }
                }) { Text("Aplicar") }
            }, dismissButton = { TextButton(onClick = { showPrecise = false }) { Text("Cancelar") } })
    }
}

@Composable
private fun TrimTimeCell(label: String, ms: Long, modifier: Modifier, edit: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val body: @Composable () -> Unit = {
        Column(Modifier.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(trimSeconds(ms), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
    if (edit != null) Surface(onClick = edit, modifier = modifier.heightIn(min = 48.dp),
        shape = ALStudioShapes.item, color = colors.primaryContainer, content = body)
    else Surface(modifier = modifier.heightIn(min = 48.dp), shape = ALStudioShapes.item,
        color = colors.surfaceVariant, content = body)
}

@Composable
private fun TrimMainAction(icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String, enabled: Boolean, modifier: Modifier = Modifier, active: Boolean = false,
    onClick: () -> Unit) {
    val container = if (active) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant
    Surface(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 50.dp),
        shape = ALStudioShapes.card, color = container, contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else .38f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Icon(icon, null, modifier = Modifier.size(19.dp))
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ColumnScope.TrimImageDuration(p: VideoProject, clip: Clip,
    update: (VideoProject) -> Boolean, onDone: (VideoProject) -> Unit) {
    val context = LocalContext.current
    var seconds by remember(clip.id) { mutableIntStateOf((clip.durationMs / 1000L).toInt().coerceIn(1, 30)) }
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, clip.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(Uri.parse(clip.uri))?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1000) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(Uri.parse(clip.uri))?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }?.asImageBitmap()
            }.getOrNull()
        }
    }
    Box(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF111115)),
        contentAlignment = Alignment.Center) {
        if (bitmap != null) Image(bitmap!!, "Foto selecionada",
            Modifier.fillMaxSize().padding(12.dp), contentScale = ContentScale.Fit)
        else Icon(Icons.Default.Image, "Foto", tint = Color.White)
    }
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Quanto tempo a foto fica na tela?", style = MaterialTheme.typography.titleMedium)
        Text("$seconds segundos", style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary)
        Slider(value = seconds.toFloat(), valueRange = 1f..30f,
            steps = 28, onValueChange = { seconds = it.toInt().coerceIn(1,30) })
        Button(onClick = {
            val changed = ImageClipPolicy.resizeInProject(p, clip.id, seconds)
            if (update(changed)) onDone(changed)
            else Toast.makeText(context, "Não foi possível salvar a foto.", Toast.LENGTH_SHORT).show()
        }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = ALStudioShapes.button) { Text("Guardar duração") }
    }
}
