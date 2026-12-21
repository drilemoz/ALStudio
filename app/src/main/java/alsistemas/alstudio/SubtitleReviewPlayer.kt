package alsistemas.alstudio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private enum class ReviewCaptionMode(val label: String) {
    BOTH("Ambas"), ORIGINAL("Original"), TRANSLATED("Tradução"), HIDDEN("Ocultas")
}

/** A single engine survives cue navigation and expanded view. Playback is local and uses the
 * same bounded clip slices as speech recognition; the chosen narration can be heard separately. */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun SubtitleReviewPlayer(project: VideoProject, cue: SubtitleCue, index: Int, count: Int,
    original: String?, translated: Boolean, language: String?, narration: AudioTrack?,
    maxHeightDp: Float, videoHeightDp: Float, replayRequest: Int,
    onPrevious: (() -> Unit)?, onNext: (() -> Unit)?, onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val engine = remember(project.id) { diagnosticPlayer(context) }
    var expanded by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var includeContext by remember { mutableStateOf(false) }
    var useNarration by remember { mutableStateOf(false) }
    var mode by remember(translated) { mutableStateOf(if (translated) ReviewCaptionMode.BOTH else ReviewCaptionMode.ORIGINAL) }
    var position by remember { mutableLongStateOf(0L) }
    var loading by remember { mutableStateOf(true) }
    var playing by remember { mutableStateOf(false) }
    var ended by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }
    var aspect by remember { mutableFloatStateOf(16f / 9f) }
    var retry by remember { mutableIntStateOf(0) }
    var scrub by remember(cue.id, cue.startMs, cue.endMs, includeContext, useNarration) { mutableStateOf<Float?>(null) }
    val range = SubtitleReviewPlaybackPolicy.window(cue, project.durationMs, includeContext)
    val track = narration.takeIf { useNarration }
    val video = track == null
    var source by remember(range, track, project.clips, retry) { mutableStateOf<SubtitleSpeechSource?>(null) }

    DisposableEffect(engine) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                ended = player.playbackState == Player.STATE_ENDED
                playing = player.playWhenReady && !ended && player.playbackState != Player.STATE_IDLE
                loading = player.playbackState == Player.STATE_BUFFERING
            }
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    aspect = (videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio / videoSize.height)
                        .coerceIn(.1f, 10f)
                }
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                problem = "Não foi possível reproduzir este trecho."
                loading = false
                playing = false
            }
        }
        engine.addListener(listener)
        onDispose {
            engine.removeListener(listener)
            engine.release()
        }
    }
    DisposableEffect(engine, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) engine.pause()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(engine, repeat, speed) {
        engine.repeatMode = if (repeat) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
        engine.setPlaybackParameters(PlaybackParameters(speed, 1f))
    }
    LaunchedEffect(engine, project.clips, range, track, retry) {
        engine.stop()
        engine.clearMediaItems()
        source = null; problem = null; position = 0L; ended = false; playing = false; loading = true
        if (range == null) {
            problem = "Trecho fora da duração do projeto."
            loading = false
            return@LaunchedEffect
        }
        try {
            val prepared = prepareSubtitleSpeechSource(context, project, track, range)
            require(prepared.project.clips.isNotEmpty())
            engine.setMediaItems(prepared.project.clips.map(ClipMediaItems::playback))
            source = prepared
            engine.prepare()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) engine.play()
        } catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) {
            problem = if (track != null) "Não foi possível ouvir a narração neste trecho."
                else "Não foi possível reproduzir este trecho."
            loading = false
        }
    }
    LaunchedEffect(engine, source) {
        val media = source ?: return@LaunchedEffect
        while (true) {
            position = projectPosition(engine, media.project.clips, media.project.durationMs)
            delay(if (engine.isPlaying) 80L else 250L)
        }
    }

    val ready = source != null && !loading && problem == null
    fun replay() {
        if (!ready) return
        val media = source ?: return
        if (media.project.clips.isEmpty()) return
        engine.seekTo(0, 0L)
        position = 0L
        engine.play()
    }
    LaunchedEffect(replayRequest) {
        // Initial opening and changed selections are handled by the bounded prepare above.
        // Tapping the same row again restarts only a prepared matching slice.
        replay()
    }

    val modes = if (!translated) listOf(ReviewCaptionMode.ORIGINAL, ReviewCaptionMode.HIDDEN)
        else if (original == null) listOf(ReviewCaptionMode.TRANSLATED, ReviewCaptionMode.HIDDEN)
        else ReviewCaptionMode.entries.toList()
    val displayMode = mode.takeIf { it in modes } ?: modes.first()
    val captions = when (displayMode) {
        ReviewCaptionMode.BOTH -> listOfNotNull(original, cue.text).distinct()
        ReviewCaptionMode.ORIGINAL -> listOf(original ?: cue.text)
        ReviewCaptionMode.TRANSLATED -> listOf(cue.text)
        ReviewCaptionMode.HIDDEN -> emptyList()
    }
    val duration = source?.project?.durationMs ?: range?.durationMs ?: 0L
    val start = source?.offsetMs ?: range?.startMs ?: cue.startMs
    val fraction = scrub ?: if (duration > 0L) (position.toDouble() / duration).toFloat().coerceIn(0f, 1f) else 0f
    val playAt = start + (duration * fraction).toLong()
    val captionVisible = playAt in cue.startMs until cue.endMs || (!includeContext && ended)

    // Header and transport stay visible while video and transcript text can scroll.
    val header: @Composable (Boolean) -> Unit = { full ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Trecho ${index + 1} de $count", style = MaterialTheme.typography.titleSmall)
                Text("${language ?: "Idioma não identificado"} · ${if (video) "Som dos clipes" else "Narração"}",
                    style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = { if (full) expanded = false else onClose() }) {
                Icon(if (full) Icons.Default.FullscreenExit else Icons.Default.Close,
                    if (full) "Reduzir prévia" else "Fechar prévia")
            }
        }
    }
    val body: @Composable (Boolean, Float) -> Unit = { full, maxVideoHeight ->
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            if (video) InlineVideoPreview(aspect, maxHeightDp = maxVideoHeight) {
                AndroidView(factory = { host -> previewPlayer(host).apply { useController = false; player = engine } },
                    modifier = Modifier.fillMaxSize(), update = { it.player = engine },
                    onRelease = { it.player = null })
                if (captionVisible && captions.isNotEmpty()) Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = .72f))
                        .padding(horizontal = 5.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    captions.forEachIndexed { idx, line ->
                        Text(line, color = if (idx == 0) Color.White else Color(0xFFFFE082),
                            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
                            maxLines = if (full) 6 else 3, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (loading) CircularProgressIndicator(Modifier.align(Alignment.Center).size(28.dp))
            } else if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (problem != null) {
                Text(problem.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { retry++ }) { Text("Tentar novamente") }
            }
            if (translated && original == null)
                Text("Original indisponível para este intervalo alterado.", style = MaterialTheme.typography.labelSmall)
            if (captions.isNotEmpty()) {
                // Also visible after playback finishes; the chosen display mode never changes the draft.
                captions.forEachIndexed { index, line ->
                    val label = if (displayMode == ReviewCaptionMode.TRANSLATED ||
                        (displayMode == ReviewCaptionMode.BOTH && index > 0)) "Tradução" else "Original"
                    if (translated) Text(label, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                    Text(line, style = MaterialTheme.typography.bodyMedium,
                        maxLines = if (full || !video) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    val controls: @Composable (Boolean) -> Unit = { full ->
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(formatPipMs(playAt), style = MaterialTheme.typography.labelSmall)
                Slider(value = fraction, onValueChange = { scrub = it },
                    onValueChangeFinished = {
                        val target = scrub
                        val media = source
                        scrub = null
                        if (target != null && media != null && ready) {
                            val ms = (media.project.durationMs * target).toLong()
                            seekProjectPosition(engine, media.project.clips, ms)
                            position = ms
                        }
                    }, enabled = ready && duration > 0, modifier = Modifier.weight(1f))
                Text(formatPipMs(start + duration), style = MaterialTheme.typography.labelSmall)
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                ReviewPlayerAction("Anterior", Icons.Default.SkipPrevious, Modifier.weight(1f).fillMaxHeight(),
                    enabled = onPrevious != null) { onPrevious?.invoke() }
                ReviewPlayerAction("Reouvir", Icons.Default.Replay, Modifier.weight(1f).fillMaxHeight(),
                    enabled = ready, onClick = ::replay)
                ReviewPlayerAction(if (playing) "Pausar" else "Reproduzir",
                    if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, Modifier.weight(1f).fillMaxHeight(),
                    enabled = ready || playing, prominent = true) {
                    if (playing) engine.pause() else if (ended) replay() else engine.play()
                }
                ReviewPlayerAction("Próxima", Icons.Default.SkipNext, Modifier.weight(1f).fillMaxHeight(),
                    enabled = onNext != null) { onNext?.invoke() }
                ReviewPlayerAction(if (full) "Reduzir" else "Ampliar",
                    if (full) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    Modifier.weight(1f).fillMaxHeight()) { expanded = !full }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = repeat, onClick = { repeat = !repeat }, label = { Text("Repetir") },
                    leadingIcon = { Icon(Icons.Default.Repeat, null, Modifier.size(16.dp)) })
                AssistChip(onClick = { speed = SubtitleReviewPlaybackPolicy.nextSpeed(speed) },
                    label = { Text(if (speed == 1f) "1×" else if (speed == .75f) "0,75×" else "0,5×") },
                    leadingIcon = { Icon(Icons.Default.Speed, "Velocidade", Modifier.size(16.dp)) })
                FilterChip(selected = includeContext, onClick = { includeContext = !includeContext },
                    label = { Text("±1 s") })
                AssistChip(onClick = { mode = modes[(modes.indexOf(displayMode) + 1) % modes.size] },
                    label = { Text(displayMode.label) },
                    leadingIcon = { Icon(Icons.Default.ClosedCaption, "Legendas da prévia", Modifier.size(16.dp)) })
                if (narration != null) FilterChip(selected = useNarration,
                    onClick = { useNarration = !useNarration }, label = { Text("Narração") })
            }
        }
    }
    val layout: @Composable (Boolean, Float) -> Unit = { full, height ->
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            header(full)
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                body(full, height)
            }
            controls(full)
        }
    }

    if (expanded) {
        Dialog(onDismissRequest = { expanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxSize()) {
                BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
                    val maxVideoHeight = (maxHeight.value * .65f).coerceAtLeast(100f)
                    layout(true, maxVideoHeight)
                }
            }
        }
    } else {
        Surface(Modifier.fillMaxWidth().heightIn(max = maxHeightDp.dp), shape = ALStudioShapes.card,
            color = MaterialTheme.colorScheme.surfaceVariant) {
            layout(false, videoHeightDp)
        }
    }
}

@Composable
internal fun ReviewPlayerAction(label: String, icon: ImageVector, modifier: Modifier = Modifier,
    enabled: Boolean = true, prominent: Boolean = false, onClick: () -> Unit) {
    val color = if (enabled) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface.copy(alpha = .38f)
    Column(modifier.heightIn(min = 48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        if (prominent && enabled) {
            Box(Modifier.size(30.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
            }
        } else Icon(icon, null, tint = color, modifier = Modifier.size(23.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
            color = color, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
