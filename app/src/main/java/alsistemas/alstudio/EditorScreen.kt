package alsistemas.alstudio

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import android.graphics.Rect
import kotlin.math.roundToInt
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast
import java.util.UUID

// Extraído da MainActivity na v0.1.53 para reutilização de componentes.

private data class FrameRecoveryCandidate(val source: FrameCaptureTarget, val pngName: String,
    val treatment: FrameTreatment, val renderJob: FrameSnapshotJob? = null)

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditorScreen(p:VideoProject, selectedId:String, currentMs:Long,
    onSelected:(String)->Unit,onPosition:(Long)->Unit,onBack:()->Unit,onEdit:(String)->Unit,
    onUpdate:(VideoProject)->Boolean,onAddVideo:()->Unit,onAddImage:()->Unit,
    onPiP:()->Unit,
    onSelectOverlay:(String)->Unit,onTransition:(Int)->Unit,onSaveHome:()->Unit,
    onSelectAudio:(String)->Unit,onSelectSubtitle:(String)->Unit,
    onClipAudio:(String)->Unit, onRepairMedia:()->Unit,
    autoPlayOnReturn: Boolean = false,
    onReturnPlaybackConsumed: () -> Unit = {},
    suspendPreviewForPanel: Boolean = false,
    narrationPreview: Boolean = false) {
    val context=LocalContext.current
    val captureScope = rememberCoroutineScope()
    var savingFrame by remember { mutableStateOf(false) }
    var captureAtMs by remember { mutableLongStateOf(0L) }
    var savedFrameUri by remember(p.id) { mutableStateOf<android.net.Uri?>(null) }
    var frameFilterOpen by remember(p.id) { mutableStateOf(false) }
    var framePreviewSession by remember(p.id) { mutableStateOf<FramePreviewSession?>(null) }
    var frameCaptureProject by remember(p.id) { mutableStateOf<VideoProject?>(null) }
    DisposableEffect(p.id) { onDispose { framePreviewSession?.close() } }
    // Só oferecer o original explicitamente quando a composição PiP/legendas falhar.
    var frameOriginalFallback by remember(p.id) {
        mutableStateOf<Pair<FrameCaptureTarget, String>?>(null)
    }
    var frameKeyframeFallback by remember(p.id) {
        mutableStateOf<FrameRecoveryCandidate?>(null)
    }
    var blurClipId by remember(p.id) { mutableStateOf<String?>(null) }
    var blurSourceMs by remember(p.id) { mutableLongStateOf(0L) }
    val captureOwnsDecoder = blurClipId != null || frameFilterOpen || savingFrame || frameKeyframeFallback != null || frameOriginalFallback != null
    val previewSuspended = suspendPreviewForPanel || captureOwnsDecoder
    val playbackVm: EditorPlaybackViewModel = viewModel()
    LaunchedEffect(p.id) { playbackVm.selectProject(p.id) }
    val playbackSpeed = if (narrationPreview) 1f else playbackVm.speed
    // Estado exclusivamente da prévia; não é salvo no projeto nem enviado ao exportador.
    var previewVolume by remember(p.id) { mutableFloatStateOf(1f) }
    var previewVolumeMenu by remember { mutableStateOf(false) }
    var editingModelsOpen by remember(p.id) { mutableStateOf(false) }
    if (editingModelsOpen) EditingModelsDialog(p, onUpdate) { editingModelsOpen = false }
    var editorMoreMenu by remember(p.id) { mutableStateOf(false) }
    var outputMenu by remember(p.id) { mutableStateOf(false) }
    val watermarkCue = remember(p.clips, p.textWatermark) { p.textWatermark?.toSubtitle(p.clips) }
    val playbackDurations = remember(p.clips) { p.clips.map { it.durationMs } }
    val positionIndex = remember(playbackDurations) { TimelinePositionIndex(playbackDurations) }
    val activeFrameIndex = AdaptiveVideoLayout.activeClipIndex(playbackDurations, currentMs)
    val activeFrame = p.clips.getOrNull(activeFrameIndex)
    val activeFrameUri = activeFrame?.takeUnless { narrationPreview || it.isImage }?.uri
    // Um clipe novo pode ter FPS diferente. A leitura não bloqueia a interface.
    val frameFps by produceState<Float?>(initialValue = null, activeFrameUri) {
        value = activeFrameUri?.let { uri ->
            withContext(Dispatchers.IO) { VideoFrameRate.read(context, uri) }
        }
    }
    // Prévia do editor não é reprodutor contínuo: termina ao concluir o último clipe.
    val player=remember(p.id) { diagnosticPlayer(context).apply { repeatMode = Player.REPEAT_MODE_OFF } }
    val lifecycleOwner = LocalLifecycleOwner.current
    var isPlaying by remember(player) { mutableStateOf(player.isPlaying) }
    var playRequested by remember(player) { mutableStateOf(player.playWhenReady) }
    var playbackState by remember(player) { mutableIntStateOf(player.playbackState) }
    var attemptedRecovery by remember(player) { mutableStateOf(false) }
    var seekRevision by remember(player) { mutableIntStateOf(0) }
    var restoringMedia by remember(player) { mutableStateOf(true) }
    var scrubbing by remember(player) { mutableStateOf(false) }
    val latestPosition by rememberUpdatedState(currentMs)
    var clipMenuId by remember(p.id) { mutableStateOf<String?>(null) }
    var renameClipId by remember(p.id) { mutableStateOf<String?>(null) }
    var clipNavigationRequest by remember(p.id) { mutableStateOf<Pair<Long, Long>?>(null) }
    // Rascunho local: nenhum gesto modifica o projeto antes de Salvar enquadramento.
    var imageFrameDraft by remember(p.id) { mutableStateOf<Clip?>(null) }
    var deletionRequested by remember(p.id) { mutableStateOf<String?>(null) }
    var feedback by remember(p.id) { mutableStateOf("") }
    // Histórico de gestos de timeline, sem gravações intermediárias no disco.
    val timelineUndo = remember(p.id) { mutableStateListOf<VideoProject>() }
    val timelineRedo = remember(p.id) { mutableStateListOf<VideoProject>() }
    val timelineSources = remember(p.overlays,p.audioTracks) {
        (p.overlays.filterNot { it.isImage }.map { it.uri } +
            p.audioTracks.map { it.uri }).distinct()
    }
    val sourceDurations by produceState<Map<String,Long>>(emptyMap(),p.id,timelineSources) {
        value=if (narrationPreview) emptyMap() else withContext(Dispatchers.IO) {
            timelineSources.associateWith { source ->
                runCatching { verifiedMediaDuration(context,android.net.Uri.parse(source)) }.getOrDefault(0L)
            }
        }
    }
    fun commitWithUndo(changed: VideoProject): Boolean {
        if (changed == p) return true
        if (!onUpdate(changed)) return false
        timelineUndo.add(p)
        if (timelineUndo.size > 15) timelineUndo.removeAt(0)
        timelineRedo.clear()
        return true
    }
    fun openBlur(clip: Clip) {
        player.pause()
        val index=p.clips.indexOfFirst { it.id==clip.id }
        val local=if (index==activeFrameIndex) currentMs-p.clips.take(index).sumOf { it.durationMs }
            else clip.durationMs/2
        blurSourceMs=clip.startMs+local.coerceIn(0L,(clip.durationMs-1L).coerceAtLeast(0L))
        blurClipId=clip.id
    }
    if (!narrationPreview) p.clips.firstOrNull { it.id==blurClipId && !it.isImage }?.let { clip ->
        LocalizedBlurDialog(clip,blurSourceMs,p.clips.count { !it.isImage }>1,
            onDismiss={ blurClipId=null }, onApply={ region, all ->
                commitWithUndo(p.copy(clips=p.clips.map {
                    if(!it.isImage && (all || it.id==clip.id)) it.copy(localizedBlur=region) else it
                }))
            })
    }
    fun timelineCommit(result: TimelineEditResult) {
        if (result.changed && !commitWithUndo(result.project)) {
            Toast.makeText(context, "Não foi possível aplicar a edição.", Toast.LENGTH_SHORT).show()
            return
        }
        if (result.explanation.isNotBlank()) {
            feedback=result.explanation
            if (!result.changed) Toast.makeText(context,result.explanation,Toast.LENGTH_SHORT).show()
        }
    }
    var quickAudioId by rememberSaveable(p.id) { mutableStateOf<String?>(null) }
    var quickAudioAtMs by rememberSaveable(p.id) { mutableLongStateOf(0L) }
    fun openQuickAudio(id: String) {
        player.pause()
        quickAudioAtMs = currentMs
        quickAudioId = id
    }
    if (!narrationPreview) quickAudioId?.let { id ->
        val dismiss = { quickAudioId = null }
        when (id) {
            "" -> QuickAudioDialog(p, quickAudioAtMs, null, dismiss, ::commitWithUndo)
            "music" -> QuickAudioDialog(p, quickAudioAtMs, null, dismiss, ::commitWithUndo, musicMode = true)
            else -> {
                val existing = p.audioTracks.firstOrNull { it.id == id }
                if (existing != null) QuickAudioDialog(p, quickAudioAtMs, existing, dismiss, ::commitWithUndo)
                else LaunchedEffect(id) { dismiss() }
            }
        }
    }
    val narrationMix = remember(p.clips, p.audioTracks, p.narrationDuckingPercent) { ProjectNarrationMix(p) }
    LaunchedEffect(player, p.clips, narrationMix, previewVolume) {
        while (true) {
            val clip = p.clips.getOrNull(player.currentMediaItemIndex)
            val current = positionIndex.projectPosition(player.currentMediaItemIndex, player.currentPosition)
            val base = clip?.let(GeneratedVoiceMix::baseVolume) ?: 1f
            val clipGain = narrationMix.gain(base, clip?.preDubVolume != null, current)
            player.volume = EditorPreviewVolume.output(clipGain, previewVolume)
            delay(if (player.isPlaying) 40L else 120L)
        }
    }
    LaunchedEffect(player, playbackSpeed) { player.setPlaybackParameters(PlaybackParameters(playbackSpeed)) }
    DisposableEffect(player, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                playRequested = playWhenReady
            }
            override fun onPlaybackStateChanged(state: Int) { playbackState = state }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                player.pause()
                feedback = "A prévia parou. Toque em reproduzir para tentar deste ponto."
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) attemptedRecovery = false
            }
        }
        // Minimizar, abrir outro aplicativo ou bloquear a tela não deve manter áudio/vídeo tocando.
        // ON_PAUSE chega antes do ON_STOP; não retomar automaticamente em ON_RESUME.
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                player.pause()
            }
        }
        player.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.pause()
            player.release()
        }
    }
    LaunchedEffect(player, p.clips.map { Triple(it.uri, it.startMs, it.endMs) },
        p.clips.map { Triple(it.id, it.isImage, it.durationMs) }, previewSuspended) {
        restoringMedia = true
        if (previewSuspended) {
            player.pause()
            player.stop()
            player.clearMediaItems()
            return@LaunchedEffect
        }
        player.setMediaItems(p.clips.map(ClipMediaItems::playback))
        player.prepare()
        // Restaura o playhead após reconfiguração/retorno à tela; não sobrescrever
        // o tempo salvo com o zero inicial do player durante o prepare().
        seekProjectPosition(player, p.clips, latestPosition)
        restoringMedia = false
        if (autoPlayOnReturn) {
            // Só retoma após navegação interna quando a Activity estiver em primeiro plano.
            // Nunca inicia reprodução enquanto o aparelho estiver em outro aplicativo.
            if (p.clips.isNotEmpty() &&
                lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) player.play()
            onReturnPlaybackConsumed()
        }
    }
    LaunchedEffect(player, p.clips.map { it.id to it.durationMs }) {
        while (true) {
            if (!restoringMedia && !scrubbing && p.clips.isNotEmpty() &&
                (player.playbackState == Player.STATE_READY || player.playbackState == Player.STATE_ENDED)) {
                val next = positionIndex.projectPosition(player.currentMediaItemIndex, player.currentPosition)
                    .coerceIn(0L, p.durationMs.coerceAtLeast(0L))
                if (next != latestPosition) onPosition(next)
            }
            delay(200)
        }
    }
    // Uma preparação nova libera o carregamento preso sem reabrir o projeto.
    LaunchedEffect(player, playbackState, playRequested, seekRevision, previewSuspended, p.clips) {
        if (!playRequested || playbackState != Player.STATE_BUFFERING || previewSuspended) return@LaunchedEffect
        fun stillWaiting() = player.playWhenReady && player.playbackState == Player.STATE_BUFFERING &&
            !scrubbing && !restoringMedia && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        delay(6_000L)
        if (!stillWaiting() || p.clips.isEmpty()) return@LaunchedEffect
        if (attemptedRecovery) {
            player.pause()
            player.stop()
            feedback = "A prévia demorou para carregar. Toque em reproduzir para tentar deste ponto."
            return@LaunchedEffect
        }
        attemptedRecovery = true
        val target = TimelinePlaybackCoordinator.target(p.clips.map { it.durationMs }, latestPosition)
            ?: return@LaunchedEffect
        player.stop()
        player.setMediaItems(p.clips.map(ClipMediaItems::playback), target.clipIndex, target.localMs)
        player.prepare()
        delay(6_000L)
        if (stillWaiting()) {
            player.pause()
            player.stop()
            feedback = "A prévia demorou para carregar. Toque em reproduzir para tentar deste ponto."
        }
    }
    val captionPlaying = isPlaying && !scrubbing && !restoringMedia && p.subtitles.isNotEmpty()
    val subtitleClock = rememberSubtitleLiveClock(player, p.clips, p.durationMs,
        currentMs, captionPlaying, "editor")
    fun seekGlobal(ms: Long) {
        val target = ms.coerceIn(0L, p.durationMs.coerceAtLeast(0L))
        attemptedRecovery = false
        seekRevision++
        seekProjectPosition(player, p.clips, target)
        onPosition(target)
    }
    fun navigateClip(target: Long) {
        player.pause(); seekGlobal(target)
        clipNavigationRequest = target to ((clipNavigationRequest?.second ?: 0L) + 1L)
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().then(
        if (narrationPreview) Modifier.navigationBarsPadding() else Modifier)) {
        Row(Modifier.fillMaxWidth().height(66.dp).padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick={ if(imageFrameDraft != null) imageFrameDraft=null else onBack() }){
                Icon(Icons.Default.ArrowBack,"Voltar")}
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
                Text(p.title,fontWeight=FontWeight.Medium,maxLines=1,overflow=TextOverflow.Ellipsis)
                Text(if (narrationPreview) "Prévia da narração" else if(imageFrameDraft != null) "Enquadrar imagem" else "Projeto em edição",
                    style=MaterialTheme.typography.bodySmall,
                    color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!narrationPreview && imageFrameDraft == null) {
                IconButton(onClick = onSaveHome) {
                    Icon(Icons.Default.Save, "Salvar projeto e sair")
                }
                Box {
                    IconButton(onClick = { editorMoreMenu = true }) {
                        Icon(Icons.Default.MoreVert, "Mais ações do editor")
                    }
                    DropdownMenu(expanded = editorMoreMenu, onDismissRequest = { editorMoreMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Modelos de edição") },
                            onClick = { editorMoreMenu = false; editingModelsOpen = true })
                        DropdownMenuItem(
                            text = { Text("Desfoque localizado") },
                            enabled = activeFrame != null && !activeFrame.isImage,
                            onClick = { editorMoreMenu = false; activeFrame?.let(::openBlur) })
                        DropdownMenuItem(
                            text = { Text("Reparar arquivos de mídia") },
                            leadingIcon = { Icon(Icons.Default.FolderOpen, null) },
                            onClick = { editorMoreMenu = false; onRepairMedia() })
                    }
                }
            }
            if (!narrationPreview && imageFrameDraft == null) BlueButton("Exportar",{ onEdit("export") },
                Modifier.width(102.dp),enabled=p.clips.isNotEmpty())
        }
        if (!narrationPreview && activeFrame?.localizedBlur!=null) {
            TextButton(onClick={ activeFrame?.let(::openBlur) },modifier=Modifier.fillMaxWidth()) {
                Text("Desfoque ativo · conferir prévia")
            }
        }
        if (!narrationPreview && imageFrameDraft == null) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                TextButton(onClick = { outputMenu = true }) {
                    Text(p.outputDestination.label + if (p.outputDestination.hasFixedFrame) " · ${p.outputFrameMode.label}" else "")
                    Icon(Icons.Default.ArrowDropDown, "Formato do projeto")
                }
                DropdownMenu(expanded = outputMenu, onDismissRequest = { outputMenu = false }) {
                    ExportDestination.entries.forEach { destination ->
                        DropdownMenuItem(text = { Text(destination.label) }, onClick = {
                            outputMenu = false
                            onUpdate(p.copy(outputDestinationId = destination.name))
                        })
                    }
                    if (p.outputDestination.hasFixedFrame) VerticalFrameMode.entries.forEach { mode ->
                        DropdownMenuItem(text = { Text(mode.label) }, onClick = {
                            outputMenu = false
                            onUpdate(p.copy(outputFrameModeId = mode.name))
                        })
                    }
                }
            }
            if (p.outputDestination.hasFixedFrame && p.outputFrameMode.backgroundStyle != 0)
                Text("Cor das laterais disponível no trecho renderizado.",
                    modifier = Modifier.padding(horizontal = 12.dp), style = MaterialTheme.typography.labelSmall)
            if (p.outputDestination.hasFixedFrame && p.outputFrameMode == VerticalFrameMode.BLUR)
                Text("Prévia rápida sem desfoque; confira no trecho renderizado.",
                    modifier = Modifier.padding(horizontal = 12.dp), style = MaterialTheme.typography.labelSmall)
        }
        // Separate audio players track the editor playhead without modifying source media.
        p.music?.let { music ->
            MusicAudioPreview(music, p.durationMs, EditorPreviewVolume.output(music.volume, previewVolume),
                currentMs, isPlaying, playbackSpeed)
        }
        val resolvedTracks = remember(p.clips, p.audioTracks) { ClipAudioBindings.resolved(p) }
        resolvedTracks.filter { audio -> !narrationPreview ||
            (audio.volume > 0f && NarrationPreviewPolicy.near(currentMs, audio.startMs, audio.durationMs)) }.forEach { audio ->
            key(audio.id) {
                TrackAudioPreview(audio.uri, audio.startMs, audio.durationMs,
                    EditorPreviewVolume.output(audio.volume, previewVolume),
                    currentMs, isPlaying, playbackSpeed, false, audio.sourceStartMs)
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)
            .background(Color(0xFF101014)).padding(10.dp), contentAlignment = Alignment.Center) {
            val activeIndex=AdaptiveVideoLayout.activeClipIndex(playbackDurations,currentMs)
            val previewClip = p.clips.getOrNull(activeIndex)
            val actualAspect=remember(previewClip?.uri, previewClip?.isImage) {
                previewClip?.let { mediaAspect(context,it.uri,it.isImage) } ?: 16f/9f
            }
            val imageCanvasAspect=remember(p.clips.map { it.uri to it.isImage }) {
                p.clips.firstOrNull { !it.isImage }?.let { mediaAspect(context,it.uri,false) }
                    ?: 9f / 16f
            }
            val displayedAspect = p.outputDestination.aspectRatio
                ?: if(previewClip?.isImage==true) imageCanvasAspect else actualAspect
            val cropPreview = previewClip?.isImage != true && p.outputDestination.hasFixedFrame &&
                p.outputFrameMode == VerticalFrameMode.CENTER_CROP
            val fit=AdaptiveVideoLayout.fit(maxWidth.value,maxHeight.value,displayedAspect)
            val videoW=fit.width.dp
            val videoH=fit.height.dp
            Box(Modifier.width(videoW).height(videoH).clipToBounds()) {
                val index = activeIndex
                val clip = p.clips.getOrNull(index)
                val before = p.clips.take(index.coerceAtLeast(0)).sumOf { it.durationMs }
                val incoming = if (clip != null) EditFeatures.boundary(p, index - 1) else null
                val outgoing = if (clip != null) EditFeatures.boundary(p, index) else null
                val inMs = if (clip != null) EditFeatures.transitionMs(incoming,
                    p.clips.getOrElse(index - 1) { clip }.durationMs, clip.durationMs) else 0L
                val outMs = if (clip != null) EditFeatures.transitionMs(outgoing,
                    clip.durationMs, p.clips.getOrElse(index + 1) { clip }.durationMs) else 0L
                val local = (currentMs - before).coerceIn(0L, clip?.durationMs ?: 0L)
                // Apenas o vídeo principal sofre o movimento: PiP e textos são
                // camadas independentes, como no Transformer.
                val motion = if (clip != null) TransitionEffects.motionAt(local, clip.durationMs,
                    incoming?.kind ?: TransitionEffects.CUT, inMs,
                    outgoing?.kind ?: TransitionEffects.CUT, outMs)
                    else TransitionEffects.Motion(1f, 0f)
                val frameClip = imageFrameDraft?.takeIf { it.id == clip?.id } ?: clip
                val imageTransform = frameClip?.takeIf { it.isImage }?.let {
                    ImageFraming.resolve(it.imageFrameMode,it.imageZoom,it.imagePanX,it.imagePanY,
                        actualAspect,displayedAspect)
                }
                AndroidView(factory = { ctx -> previewPlayer(ctx).apply {
                    this.player = player
                    useController = false
                    configureExportPreviewFrame(this, cropPreview)
                } }, update = { it.player = player; configureExportPreviewFrame(it, cropPreview) }, modifier = Modifier.fillMaxSize()
                    .graphicsLayer {
                        scaleX = imageTransform?.scale ?: motion.scale
                        scaleY = imageTransform?.scale ?: motion.scale
                        translationX = (imageTransform?.offsetX ?: motion.panX) * size.width / 2f
                        translationY = (imageTransform?.offsetY ?: 0f) * size.height / 2f
                    })
                if (frameClip?.isImage == true && imageFrameDraft?.id == frameClip.id) {
                    // Camada de gestos intercepta a imagem, sem arrastar o PlayerView.
                    Box(Modifier.matchParentSize().pointerInput(frameClip.id, actualAspect,displayedAspect) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val draft=imageFrameDraft ?: return@detectTransformGestures
                            val updatedZoom=ImageFraming.zoom(draft.imageZoom * zoom)
                            val t=ImageFraming.resolve(draft.imageFrameMode,updatedZoom,
                                draft.imagePanX,draft.imagePanY,actualAspect,displayedAspect)
                            imageFrameDraft=draft.copy(imageZoom=updatedZoom,
                                imagePanX=ImageFraming.dragPan(draft.imagePanX,pan.x,size.width,t.availableX),
                                imagePanY=ImageFraming.dragPan(draft.imagePanY,pan.y,size.height,t.availableY))
                        }
                    }.border(1.dp,MaterialTheme.colorScheme.primary))
                }
                // Prévia de tintura ainda aproximada em efeitos monocromáticos/sépia.
                if (clip != null) TransitionPreviewTint(incoming, inMs, outgoing, outMs,
                    local, clip.durationMs)
                p.overlays.forEach { pip ->
                    if (currentMs >= pip.startAtMs && currentMs < pip.startAtMs + pip.durationMs) {
                        key(pip.id) {
                            PipLayer(pip, currentMs - pip.startAtMs, isPlaying,
                                speed = playbackSpeed, editable = false,
                                previewGain = previewVolume) { }
                        }
                    }
                }
                LiveSubtitleLayers(p.subtitles, subtitleClock, currentMs, captionPlaying)
                watermarkCue
                    ?.takeIf { currentMs >= it.startMs && currentMs < it.endMs }?.let { watermark ->
                    TextWatermarkOverlayOnFrame(watermark, editable = false, playbackMs=currentMs)
                }
            }
        }
        if (narrationPreview) {
            NarrationPreviewControls(currentMs, p.durationMs, playRequested && playbackState != Player.STATE_ENDED,
                playbackState == Player.STATE_BUFFERING, previewVolume,
                resolvedTracks.any { it.narration && it.volume > 0f && NarrationPreviewPolicy.active(currentMs, it.startMs, it.durationMs) },
                onPause = { player.pause() }, onSeek = ::seekGlobal,
                onToggle = {
                    if (player.playWhenReady && player.playbackState != Player.STATE_ENDED) player.pause()
                    else if (p.durationMs > 0L) {
                        attemptedRecovery = false
                        if (player.playbackState == Player.STATE_IDLE) { seekGlobal(currentMs); player.prepare() }
                        if (player.playbackState == Player.STATE_ENDED) seekGlobal(0L)
                        player.play()
                    }
                }, onVolume = { previewVolume = it.coerceIn(0f, 1f) })
        } else if (imageFrameDraft != null) {
            val draft=imageFrameDraft!!
            Column(Modifier.fillMaxWidth().padding(horizontal=16.dp, vertical=12.dp),
                verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("Arraste a foto para reposicionar. Use dois dedos para ampliar.",
                    style=MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    if (draft.imageFrameMode==ImageFraming.FIT)
                        Button(onClick={imageFrameDraft=draft.copy(imageFrameMode=ImageFraming.FIT,
                            imagePanX=0f,imagePanY=0f)}, modifier=Modifier.weight(1f)) {Text("Ajustar")}
                    else OutlinedButton(onClick={imageFrameDraft=draft.copy(imageFrameMode=ImageFraming.FIT,
                        imagePanX=0f,imagePanY=0f)}, modifier=Modifier.weight(1f)) {Text("Ajustar")}
                    if (draft.imageFrameMode==ImageFraming.FILL)
                        Button(onClick={imageFrameDraft=draft.copy(imageFrameMode=ImageFraming.FILL,
                            imagePanX=0f,imagePanY=0f)}, modifier=Modifier.weight(1f)) {Text("Preencher")}
                    else OutlinedButton(onClick={imageFrameDraft=draft.copy(imageFrameMode=ImageFraming.FILL,
                        imagePanX=0f,imagePanY=0f)}, modifier=Modifier.weight(1f)) {Text("Preencher")}
                }
                Text("Zoom: ${(draft.imageZoom*100).toInt()}%",style=MaterialTheme.typography.labelMedium)
                Slider(value=draft.imageZoom.coerceIn(1f,ImageFraming.MAX_ZOOM),
                    onValueChange={imageFrameDraft=draft.copy(imageZoom=ImageFraming.zoom(it))},
                    valueRange=1f..ImageFraming.MAX_ZOOM)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={imageFrameDraft=draft.copy(imageZoom=1f,imagePanX=0f,imagePanY=0f)},
                        modifier=Modifier.weight(1f)) {Text("Centralizar")}
                    OutlinedButton(onClick={imageFrameDraft=null},modifier=Modifier.weight(1f)) {
                        Text("Cancelar")
                    }
                    Button(onClick={
                        timelineUndo.add(p)
                        if (timelineUndo.size>15) timelineUndo.removeAt(0)
                        timelineRedo.clear()
                        onUpdate(p.copy(clips=p.clips.map { if(it.id==draft.id) draft else it }))
                        imageFrameDraft=null
                        feedback="Enquadramento salvo na imagem"
                    },modifier=Modifier.weight(1f)) {Text("Salvar")}
                }
            }
        } else {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=4.dp,vertical=1.dp),horizontalArrangement=Arrangement.Center,
            verticalAlignment=Alignment.CenterVertically) {
            if (p.clips.size > 1) IconButton(onClick = { navigateClip(LongTimelineNavigation.previous(playbackDurations, currentMs)) }, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.ChevronLeft, "Clipe anterior")
            }
            IconButton(onClick = {
                player.pause()
                seekGlobal(FrameStepPolicy.target(currentMs, p.durationMs, -1, frameFps))
            }, enabled = p.durationMs > 0, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.SkipPrevious, "Voltar aproximadamente um quadro")
            }
            IconButton(onClick={
                if (player.playWhenReady && player.playbackState != Player.STATE_ENDED) player.pause() else {
                    attemptedRecovery = false
                    if (player.playbackState == Player.STATE_IDLE) {
                        seekGlobal(currentMs)
                        player.prepare()
                    }
                    if (player.playbackState == Player.STATE_ENDED) seekGlobal(0L)
                    player.play()
                }
            },
                modifier = Modifier.size(40.dp)) {
                Icon(if(playRequested && playbackState != Player.STATE_ENDED) Icons.Default.PauseCircle else Icons.Default.PlayCircle, "Reproduzir / pausar",
                    modifier=Modifier.size(35.dp))
            }
            IconButton(onClick = {
                player.pause()
                seekGlobal(FrameStepPolicy.target(currentMs, p.durationMs, 1, frameFps))
            }, enabled = p.durationMs > 0, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.SkipNext, "Avançar aproximadamente um quadro")
            }
            Box {
                IconButton(onClick = { previewVolumeMenu = true },
                    modifier = Modifier.size(40.dp)) {
                    Icon(if (previewVolume <= 0f) Icons.Default.VolumeOff
                         else if (previewVolume < 0.6f) Icons.Default.VolumeDown
                         else Icons.Default.VolumeUp,
                        "Volume apenas da prévia: ${EditorPreviewVolume.percent(previewVolume)}%")
                }
                DropdownMenu(expanded = previewVolumeMenu,
                    onDismissRequest = { previewVolumeMenu = false },
                    modifier = Modifier.width(246.dp)) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text("Volume da prévia · ${EditorPreviewVolume.percent(previewVolume)}%",
                            style = MaterialTheme.typography.titleSmall)
                        Slider(value = previewVolume,
                            onValueChange = { previewVolume = it.coerceIn(0f, 1f) },
                            valueRange = 0f..1f)
                        Text("Não modifica a mixagem ou o MP4 exportado.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            PlaybackSpeedButton(playbackSpeed, onSelect = playbackVm::updateSpeed)
            if (p.clips.size > 1) IconButton(onClick = { navigateClip(LongTimelineNavigation.next(playbackDurations, currentMs)) }, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.ChevronRight, "Próximo clipe")
            }
            // Renderização do quadro no mesmo compositor do MP4, sem PixelCopy da tela.
            IconButton(onClick = {
                if (savingFrame) return@IconButton
                val frozenMs = projectPosition(player, p.clips, p.durationMs)
                    .coerceIn(0L, p.durationMs.coerceAtLeast(0L))
                player.pause()
                onPosition(frozenMs)
                restoringMedia = true
                player.stop()
                player.clearMediaItems()
                captureAtMs = frozenMs
                framePreviewSession?.close()
                framePreviewSession = FramePreviewSession(context)
                frameCaptureProject = p
                frameFilterOpen = true
            }, enabled = p.clips.getOrNull(activeFrameIndex)?.isImage == false && !savingFrame && !frameFilterOpen,
                modifier = Modifier.size(42.dp)) {
                if (savingFrame) CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.PhotoCamera, "Renderizar quadro e salvar PNG na galeria")
            }
            if (frameFilterOpen) framePreviewSession?.let { session ->
                val frozenProject = frameCaptureProject ?: p
                val frozenMs = captureAtMs
                FrameTreatmentDialog(captureMs = frozenMs, session = session,
                    loadPreview = { captureMode ->
                        val target = FrameCapturePlan.locate(frozenProject.clips.map {
                            FrameCaptureClip(it.uri, it.startMs, it.endMs)
                        }, frozenMs) ?: error("Quadro indisponível neste instante.")
                        val shortSide = withContext(Dispatchers.IO) {
                            VideoFrameSaver.sourceShortSide(context, target.uri)
                        }
                        val job = FrameSnapshotProject.prepare(frozenProject, frozenMs, shortSide, captureMode)
                            ?: error("Quadro indisponível durante uma transição. Avance alguns quadros.")
                        FrameSnapshotRenderer.preview(context.applicationContext, job, session)
                    },
                    onDismiss = {
                        frameFilterOpen = false
                        session.close()
                        framePreviewSession = null
                        frameCaptureProject = null
                    }, onSave = { treatment, preview, captureMode ->
                        frameFilterOpen = false
                        val title = frozenProject.title
                        savingFrame = true
                        captureScope.launch {
                            var sourceOnFailure: FrameCaptureTarget? = null
                            var nameOnFailure = ""
                            var isComposedFrame = false
                            var jobOnFailure: FrameSnapshotJob? = null
                            try {
                                val job = preview?.job ?: run {
                                    val target = FrameCapturePlan.locate(frozenProject.clips.map {
                                        FrameCaptureClip(it.uri, it.startMs, it.endMs)
                                    }, frozenMs) ?: error("Quadro indisponível neste instante.")
                                    val shortSide = withContext(Dispatchers.IO) {
                                        VideoFrameSaver.sourceShortSide(context, target.uri)
                                    }
                                    FrameSnapshotProject.prepare(frozenProject, frozenMs, shortSide, captureMode)
                                        ?: error("Quadro indisponível durante uma transição. Avance alguns quadros.")
                                }
                                val name = FrameCapturePlan.filename(title,
                                    System.currentTimeMillis(), job.sourceFrame.sourceTimeMs)
                                sourceOnFailure = job.sourceFrame
                                jobOnFailure = job
                                nameOnFailure = name
                                isComposedFrame = !job.directSourceFrame
                                savedFrameUri = if (preview != null) withContext(Dispatchers.IO) {
                                    val task = currentCoroutineContext()
                                    session.save(name, treatment) { task.ensureActive() }
                                } else FrameSnapshotRenderer.save(context.applicationContext, job, name, treatment)
                                DiagnosticRecorder.action("editor", "rendered_frame_saved")
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                DiagnosticRecorder.exception("rendered_frame_capture", e)
                                val kind = (e as? FrameCaptureFailure)?.kind
                                Toast.makeText(context,
                                    kind?.detail ?: "Falha ao salvar quadro. Confira o diagnóstico e tente outro instante.",
                                    Toast.LENGTH_LONG).show()
                                val source = sourceOnFailure
                                if (source != null && nameOnFailure.isNotBlank()) {
                                    if (!isComposedFrame && kind == FrameFailureKind.DECODE) {
                                        frameKeyframeFallback = FrameRecoveryCandidate(source, nameOnFailure, treatment, jobOnFailure)
                                    } else if (isComposedFrame && (kind == null || kind == FrameFailureKind.DECODE ||
                                            kind == FrameFailureKind.SOURCE)) {
                                        frameOriginalFallback = source to nameOnFailure
                                    }
                                }
                            } finally {
                                session.close()
                                if (framePreviewSession === session) {
                                    framePreviewSession = null
                                    frameCaptureProject = null
                                }
                                savingFrame = false
                            }
                        }
                    })
            }
        }
        if (savingFrame) Text("Salvando quadro em ${formatPipMs(captureAtMs)}… Aguarde; o vídeo está pausado.",
            modifier=Modifier.fillMaxWidth().padding(horizontal=20.dp),
            style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
        // Um toque seleciona; arrastar o centro move, puxar uma borda apara.
        // Todos os commits são únicos e só ocorrem quando o dedo é solto.
        UnifiedEditorTimeline(p,currentMs,selectedClipId=selectedId,onSeek=::seekGlobal,
            onSeekOpened={player.pause()},
            onClip={id->onSelected(id);clipMenuId=id},onSelectClip=onSelected,
            onTransition=onTransition,
            onOverlay={id->onSelectOverlay(id);onEdit("pip")},onSelectOverlay=onSelectOverlay,
            onAudio={ id ->
                val track = p.audioTracks.firstOrNull { it.id == id }
                if (track?.clipId != null || track?.kind == VoiceIaPolicy.KIND) onSelectAudio(id)
                else openQuickAudio(id)
            },onAddVideo=onAddVideo,onAddImage=onAddImage,
            onOpenPiP=onPiP,onOpenAudio={openQuickAudio("")},onOpenMusic={openQuickAudio("music")},
            onOpenVoice={onEdit("voices")},onSubtitle=onSelectSubtitle,
            onOpenSubtitle={onEdit("subtitles")},
            onGestureStart={scrubbing=true;player.pause()},
            onGestureEnd={scrubbing=false},
            onTimelineEdit={kind,id,handle,delta,target->
                val changed=when(kind) {
                    TimelineKind.MAIN_VIDEO,TimelineKind.MAIN_IMAGE ->
                        TimelineDirectEdit.main(p,id,handle,delta,target)
                    TimelineKind.PIP -> TimelineDirectEdit.overlay(p,id,handle,delta,
                        p.overlays.firstOrNull {it.id==id}?.uri?.let(sourceDurations::get),
                        aspectRatio={layer->mediaAspect(context,layer.uri,layer.isImage)},
                        canvasAspect=p.outputDestination.aspectRatio ?: activeFrame?.let {mediaAspect(context,it.uri,it.isImage)}?:9f/16f)
                    TimelineKind.AUDIO,TimelineKind.VOICE -> TimelineDirectEdit.audio(p,id,handle,delta,
                        p.audioTracks.firstOrNull {it.id==id}?.uri?.let(sourceDurations::get))
                    TimelineKind.MUSIC -> TimelineEditResult(p)
                    TimelineKind.SUBTITLE -> TimelineDirectEdit.subtitle(p,id,handle,delta)
                }
                timelineCommit(changed)
            },
            onUndo={
                if(timelineUndo.isNotEmpty()) {
                    val before=timelineUndo.removeAt(timelineUndo.lastIndex)
                    timelineRedo.add(p);onUpdate(before);feedback="Edição desfeita"
                }
            },onRedo={
                if(timelineRedo.isNotEmpty()) {
                    val after=timelineRedo.removeAt(timelineRedo.lastIndex)
                    timelineUndo.add(p);onUpdate(after);feedback="Edição refeita"
                }
            },canUndo=timelineUndo.isNotEmpty(),canRedo=timelineRedo.isNotEmpty(),
            onMoveClip={id,destination -> player.pause(); timelineCommit(TimelineDirectEdit.reorderToIndex(p,id,destination)) },
            onRenameClip={id,title -> ClipTitlePolicy.rename(p,id,title)?.let(::commitWithUndo) ?: false },
            clipNavigationRequest=clipNavigationRequest,
            isEditable={kind,id ->
                when (kind) {
                    TimelineKind.MUSIC -> false // início e volume são ajustados pelo pop-up.
                    TimelineKind.AUDIO, TimelineKind.VOICE -> p.audioTracks.firstOrNull { it.id == id }?.clipId == null
                    else -> true
                }
            })
        Spacer(Modifier.height(2.dp));HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
        // Vídeo e Foto abrem a galeria; PiP é inserido nas abas de Camadas.
        // Ferramentas independentes ficam na Home,
        // não operações da linha do tempo do projeto em edição.
        // Salvar permanece no cabeçalho; aqui ficam apenas ações relacionadas ao editor.
        val actions = remember { listOf(
            Triple("Vídeo", Icons.Default.Movie, "insert_video"),
            Triple("Foto", Icons.Default.AddPhotoAlternate, "insert_photo"),
            Triple("Cortar", Icons.Default.ContentCut, "trim"),
            Triple("Transição", Icons.Default.Transform, "transition"),
            Triple("Legendas", Icons.Default.ClosedCaption, "subtitles"),
            Triple("Áudio", Icons.Default.GraphicEq, "audio"),
            Triple("Música", Icons.Default.MusicNote, "music"),
            Triple("Vozes IA", Icons.Default.RecordVoiceOver, "voices"),
            Triple("Camadas", Icons.Default.Layers, "pip")
        ) }
        val toolsScroll = rememberLazyListState()
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val toolWidth = EditorTimelineHeaderPolicy.toolbarItemWidthDp(maxWidth.value, actions.size).dp
            LazyRow(state = toolsScroll, modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(vertical = 4.dp), contentPadding = PaddingValues(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                items(count = actions.size) { index ->
                    val (name, icon, key) = actions[index]
                    Column(Modifier.width(toolWidth).clip(RoundedCornerShape(12.dp)).clickable {
                        when (key) {
                            "insert_video" -> onAddVideo()
                            "insert_photo" -> onAddImage()
                            "audio" -> openQuickAudio("")
                            "music" -> openQuickAudio("music")
                            else -> onEdit(key)
                        }
                    }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            Icon(icon, when (key) {
                                "insert_video" -> "Adicionar vídeo"
                                "insert_photo" -> "Adicionar foto"
                                else -> name
                            }, modifier = Modifier.size(21.dp))
                            if (key == "insert_video") Icon(Icons.Default.Add, null,
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(12.dp),
                                tint = MaterialTheme.colorScheme.primary)
                        }
                        Text(name, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        } // Fim dos controles normais enquanto se enquadra uma imagem.
        if (feedback.isNotBlank()) Text(feedback, modifier=Modifier.padding(horizontal=12.dp,vertical=3.dp),
            color=MaterialTheme.colorScheme.primary, style=MaterialTheme.typography.bodySmall)
    }
    if (narrationPreview) return
    savedFrameUri?.let { uri -> SavedFrameDialog(uri) { savedFrameUri = null } }
    frameKeyframeFallback?.let { candidate ->
        val (source, pngName, treatment, renderJob) = candidate
        AlertDialog(
            onDismissRequest = { frameKeyframeFallback = null },
            shape = ALStudioShapes.dialog,
            title = { Text("Alternativas de captura") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("O aparelho não conseguiu ler o instante pedido. O filtro escolhido será preservado.")
                    if (renderJob != null) {
                        Text("Renderização compatível: tenta o mesmo instante usando o compositor de vídeo. " +
                            "A recodificação pode mudar a qualidade e a resolução (até 1080p no lado menor).")
                        OutlinedButton(onClick = {
                            frameKeyframeFallback = null
                            savingFrame = true
                            captureScope.launch {
                                try {
                                    savedFrameUri = FrameSnapshotRenderer.save(context.applicationContext,
                                        renderJob.copy(directSourceFrame = false),
                                        pngName.substringBeforeLast(".") + "_render_compat.png", treatment)
                                    Toast.makeText(context, "Quadro renderizado salvo.", Toast.LENGTH_LONG).show()
                                    DiagnosticRecorder.action("editor", "compatible_frame_saved")
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    val kind = (e as? FrameCaptureFailure)?.kind
                                    DiagnosticRecorder.exception("compatible_frame_fallback", e)
                                    Toast.makeText(context, kind?.detail ?: "Falha na renderização compatível.",
                                        Toast.LENGTH_LONG).show()
                                    if (kind == null || kind == FrameFailureKind.DECODE || kind == FrameFailureKind.SOURCE)
                                        frameKeyframeFallback = candidate.copy(renderJob = null)
                                } finally { savingFrame = false }
                            }
                        }, modifier = Modifier.fillMaxWidth(), enabled = !savingFrame) {
                            Text("Tentar renderização compatível")
                        }
                    }
                    Text("Quadro-chave: mantém as dimensões da fonte, mas pode mostrar outro instante, " +
                        "inclusive fora do trecho cortado.")
                }
            },
            confirmButton = { Button(onClick = {
                frameKeyframeFallback = null
                savingFrame = true
                captureScope.launch {
                    try {
                        savedFrameUri = withContext(Dispatchers.IO) {
                            val task = currentCoroutineContext()
                            VideoFrameSaver.saveNearestKeyframe(context.applicationContext, source, pngName, treatment) { task.ensureActive() }
                        }
                        Toast.makeText(context, "Quadro-chave aproximado salvo.", Toast.LENGTH_LONG).show()
                        DiagnosticRecorder.action("editor", "keyframe_fallback_saved")
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        DiagnosticRecorder.exception("keyframe_fallback", e)
                        Toast.makeText(context, (e as? FrameCaptureFailure)?.kind?.detail
                            ?: "Não foi possível salvar o quadro-chave.", Toast.LENGTH_LONG).show()
                    } finally { savingFrame = false }
                }
            }, enabled = !savingFrame, shape = ALStudioShapes.button) { Text("Tentar quadro-chave") } },
            dismissButton = { TextButton(onClick = { frameKeyframeFallback = null }) { Text("Cancelar") } }
        )
    }
    frameOriginalFallback?.let { (source, pngName) ->
        AlertDialog(
            onDismissRequest = { frameOriginalFallback = null }, shape = ALStudioShapes.dialog,
            icon = { Icon(Icons.Default.WarningAmber, contentDescription = null) },
            title = { Text("Não foi possível compor o quadro") },
            text = { Text("A renderização de legendas ou PiP falhou. Você pode salvar " +
                "somente o quadro original, sem essas camadas. O vídeo e o projeto permanecem intactos.") },
            confirmButton = { Button(onClick = {
                frameOriginalFallback = null
                savingFrame = true
                captureScope.launch {
                    try {
                        savedFrameUri = withContext(Dispatchers.IO) {
                            val task = currentCoroutineContext()
                            VideoFrameSaver.save(context.applicationContext, source, pngName) { task.ensureActive() }
                        }
                        Toast.makeText(context,
                            "Quadro original salvo sem legendas ou PiP.", Toast.LENGTH_LONG).show()
                        DiagnosticRecorder.action("editor", "source_frame_fallback_saved")
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        DiagnosticRecorder.exception("source_frame_fallback", e)
                        val kind = (e as? FrameCaptureFailure)?.kind
                        Toast.makeText(context, kind?.detail ?: "Falha ao salvar o quadro original.",
                            Toast.LENGTH_LONG).show()
                        if (kind == FrameFailureKind.DECODE)
                            frameKeyframeFallback = FrameRecoveryCandidate(source, pngName, FrameTreatment())
                    } finally { savingFrame = false }
                }
            }, enabled = !savingFrame, shape = ALStudioShapes.button) {
                Text("Salvar original")
            } },
            dismissButton = { TextButton(onClick = { frameOriginalFallback = null }) {
                Text("Cancelar")
            } }
        )
    }
    p.clips.firstOrNull { it.id == renameClipId }?.let { clip ->
        ClipTitleDialog(clip, { renameClipId = null }, { title ->
            ClipTitlePolicy.rename(p, clip.id, title)?.let(::commitWithUndo) ?: false
        })
    }
    val active = p.clips.firstOrNull { it.id == clipMenuId }
    if (active != null) {
        ModalBottomSheet(onDismissRequest={clipMenuId=null}, dragHandle=null,
            sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true), shape=ALStudioShapes.sheet) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (active.isImage) "Editar imagem" else "Editar clipe",
                            fontWeight=FontWeight.Bold,fontSize=19.sp)
                        Text(active.title, maxLines=1,overflow=TextOverflow.Ellipsis,
                            style=MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick={ renameClipId = active.id; clipMenuId = null }) { Icon(Icons.Default.Edit, "Renomear clipe") }
                    IconButton(onClick={clipMenuId=null}) {Icon(Icons.Default.Close,"Fechar")}
                }
                val idx=p.clips.indexOfFirst { it.id == active.id }
                fun commit(clips: List<Clip>, note: String) {
                    onUpdate(EditFeatures.repositionAfterDelete(p,clips))
                    feedback=note
                    clipMenuId=null
                }
                // Toque curto no clipe abre ações principais; segurar e arrastar
                // não dispara o menu (o gesto é consumido pela TimelineSegment).
                var showClipDetails by remember(active.id) { mutableStateOf(false) }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    ClipSheetAction(if (active.isImage) "Duração" else "Cortar",
                        if (active.isImage) Icons.Default.Timer else Icons.Default.ContentCut) {
                        clipMenuId=null;onEdit("trim")
                    }
                    ClipSheetAction("Editar",Icons.Default.Edit) {
                        if (active.isImage) {
                            player.pause()
                            seekGlobal(p.clips.take(idx).sumOf { it.durationMs })
                            imageFrameDraft=active
                            clipMenuId=null
                        } else showClipDetails = !showClipDetails
                    }
                    ClipSheetAction("Excluir",Icons.Default.Delete) {
                        deletionRequested = active.id
                    }
                }
                if (!active.isImage) OutlinedButton(onClick = {
                    clipMenuId=null; openBlur(active)
                }, modifier=Modifier.fillMaxWidth()) {
                    Text(if(active.localizedBlur!=null) "Editar desfoque localizado" else "Desfoque localizado")
                }
                // A narração vinculada ao clipe era acessível diretamente antes da
                // simplificação do menu. Não a esconder dentro do submenu "Editar".
                OutlinedButton(onClick = { clipMenuId = null; onClipAudio(active.id) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = ALStudioShapes.button) {
                    Icon(Icons.Default.Mic, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (p.audioTracks.any { it.clipId == active.id })
                        "Editar áudio somente deste clipe"
                        else "Adicionar áudio somente a este clipe")
                }
                if (showClipDetails && !active.isImage) {
                    HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                    Text("Opções do clipe",fontWeight=FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        ClipSheetAction("Duplicar",Icons.Default.ContentCopy) {
                            val newId = UUID.randomUUID().toString()
                            val list=p.clips.toMutableList();list.add(idx+1,active.copy(id=newId))
                            onUpdate(ClipAudioBindings.cloneAttached(
                                EditFeatures.repositionAfterDelete(p,list), active.id,newId))
                            feedback="Clipe e áudio vinculados duplicados"
                            clipMenuId=null
                        }
                        ClipSheetAction("Antes",Icons.Default.ArrowBack,idx>0) {
                            val list=p.clips.toMutableList(); java.util.Collections.swap(list,idx,idx-1)
                            commit(list,"Clipe movido")
                        }
                        ClipSheetAction("Depois",Icons.Default.ArrowForward,idx<p.clips.lastIndex) {
                            val list=p.clips.toMutableList();java.util.Collections.swap(list,idx,idx+1)
                            commit(list,"Clipe movido")
                        }
                    }
                    Text("Volume apenas deste clipe: ${(active.volume*100).toInt()}%")
                    Slider(value=active.volume.coerceIn(0f,1f), onValueChange={ v ->
                        onUpdate(p.copy(clips=p.clips.map { if(it.id==active.id) it.copy(volume=v) else it }))
                    })
                    Text("Ajustes não alteram o arquivo original. Segure e arraste o clipe na linha do tempo para reposicioná-lo.",
                        style=MaterialTheme.typography.bodySmall,
                        color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (active.isImage) {
                    Text("Imagem estática · ${active.durationMs/1000L}s. " +
                        "Use Editar para enquadrar, ou Duração para ajustar o tempo.",
                        style=MaterialTheme.typography.bodySmall)
                }

            }
        }
    }
    deletionRequested?.let { id ->
        AlertDialog(onDismissRequest={deletionRequested=null},
            title={Text("Remover este clipe?")},
            text={Text("O trecho sairá da linha do tempo, sem apagar o arquivo original do aparelho.")},
            confirmButton={TextButton(onClick={
                onUpdate(EditFeatures.repositionAfterDelete(p,p.clips.filterNot{it.id==id}))
                clipMenuId=null;deletionRequested=null;feedback="Clipe excluído do projeto"
            }) { Text("Excluir") }},
            dismissButton={TextButton(onClick={deletionRequested=null}) {Text("Cancelar")}})
    }
}

