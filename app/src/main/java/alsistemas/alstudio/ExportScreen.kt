package alsistemas.alstudio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.lifecycle.viewmodel.compose.viewModel

// Extraído da MainActivity na v0.1.53 para reutilização de componentes.

@Composable
private fun CompactExportLabel(label: String, icon: ImageVector) {
    Row(verticalAlignment=Alignment.CenterVertically) {
        Icon(icon,contentDescription=null,modifier=Modifier.size(17.dp),tint=Blue)
        Spacer(Modifier.width(6.dp))
        Text(label,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
    }
}

/** Componentes pequenos, mantendo área tocável de pelo menos 42 dp. */
@Composable
private fun CompactExportOption(label: String,icon: ImageVector?,selected: Boolean,
    enabled: Boolean,modifier: Modifier=Modifier,horizontal: Boolean=false,onSelect:()->Unit) {
    Surface(onClick=onSelect,enabled=enabled,modifier=modifier,
        color=if(selected) Blue.copy(alpha=.08f) else MaterialTheme.colorScheme.surface,
        shape=ALStudioShapes.card,border=BorderStroke(if(selected)2.dp else 1.dp,
            if(selected)Blue else MaterialTheme.colorScheme.outlineVariant)) {
        if(horizontal) {
            Row(Modifier.fillMaxSize().padding(horizontal=3.dp),
                verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.Center) {
                if(icon!=null) {
                    Icon(icon,contentDescription=null,modifier=Modifier.size(20.dp),
                        tint=if(selected)Blue else MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.width(4.dp))
                }
                Text(label,fontSize=13.sp,maxLines=1,overflow=TextOverflow.Ellipsis,
                    fontWeight=if(selected)FontWeight.SemiBold else FontWeight.Normal)
            }
        } else {
            Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.Center) {
                if(icon!=null) Icon(icon,contentDescription=null,modifier=Modifier.size(40.dp),
                    tint=if(selected)Blue else MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(label,fontSize=14.sp,maxLines=1,overflow=TextOverflow.Ellipsis,
                    fontWeight=if(selected)FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

/** Diagrama ilustrativo, sem capturas de redes sociais ou falsas margens exatas. */
@Composable
private fun ExportFrameIllustration(crop: Boolean) {
    Column(horizontalAlignment=Alignment.CenterHorizontally) {
        Box(Modifier.width(77.dp).height(132.dp).clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF192332)),contentAlignment=Alignment.Center) {
            Box(Modifier.fillMaxWidth(if(crop)1f else .96f)
                .fillMaxHeight(if(crop)1f else .37f)
                .background(Color(0xFF607F9C)),contentAlignment=Alignment.Center) {
                Icon(Icons.Default.Person,contentDescription=null,tint=Color.White,
                    modifier=Modifier.size(if(crop)58.dp else 29.dp))
            }
        }
        Text(if(crop)"Preencher" else "Mostrar tudo",fontSize=12.sp)
    }
}

@Composable
internal fun ExportScreen(p:VideoProject, defaultQuality:Int, back:()->Unit,
    onPublicationDraftSave: (VideoPublicationDraft) -> Boolean,
    onComplete: () -> Boolean, initialPositionMs: Long = 0L,
    onOutputChange: (String, String) -> Boolean) {
    val context=LocalContext.current
    val exportVm: ExportTaskViewModel = viewModel()
    val exportState = exportVm.task
    val working = exportState.working
    val progress = exportState.progress
    val exportPhase = exportState.phase
    val elapsedSeconds = exportState.elapsedSeconds
    val exportingName = exportState.fileName
    val result = exportState.message
    val savedVideo = exportVm.savedVideo
    val savedName = exportVm.savedName
    val qualityReport = exportVm.qualityReport
    LaunchedEffect(p.id) { exportVm.setProject(p.id) }
    val previewPlayer=remember { diagnosticPlayer(context) }
    var previewPlaying by remember { mutableStateOf(false) }
    var exportClipIndex by remember(p.id) { mutableIntStateOf(0) }
    var previewExpanded by rememberSaveable(p.id) { mutableStateOf(false) }
    var sampleStart by remember(p.id) { mutableStateOf<Long?>(null) }
    var exportPreviewMs by remember(p.id) { mutableLongStateOf(initialPositionMs.coerceIn(0L,p.durationMs)) }
    val previewActive = previewExpanded && p.outputDestination.hasFixedFrame &&
        !working && sampleStart == null && p.clips.isNotEmpty()
    LaunchedEffect(previewPlayer, p.clips, previewActive) {
        if (!previewActive) {
            previewPlaying = false
            previewPlayer.pause()
            previewPlayer.stop()
            previewPlayer.clearMediaItems()
            return@LaunchedEffect
        }
        val durations = p.clips.map { it.durationMs }
        val index = TimelinePositionIndex(durations)
        val seek = TimelinePlaybackCoordinator.target(durations,exportPreviewMs) ?: return@LaunchedEffect
        previewPlayer.setMediaItems(p.clips.map(ClipMediaItems::playback),seek.clipIndex,seek.localMs)
        previewPlayer.prepare()
        while (true) {
            exportClipIndex = previewPlayer.currentMediaItemIndex.coerceIn(0,p.clips.lastIndex)
            exportPreviewMs = index.projectPosition(exportClipIndex,previewPlayer.currentPosition)
            if (previewPlayer.playbackState == androidx.media3.common.Player.STATE_ENDED) previewPlaying=false
            delay(if (previewPlayer.isPlaying) 100L else 300L)
        }
    }
    val watermarkCue = remember(p.clips, p.textWatermark) { p.textWatermark?.toSubtitle(p.clips) }
    val exportPreviewClip = p.clips.getOrNull(exportClipIndex)
    val exportPreviewAspect=remember(exportPreviewClip?.uri, exportPreviewClip?.isImage) {
        exportPreviewClip?.let { mediaAspect(context,it.uri,it.isImage) } ?: 16f/9f
    }
    var balanceClipAudio by rememberSaveable(p.id) { mutableStateOf(p.compilation) }

    var showFrameGuides by rememberSaveable(p.id) { mutableStateOf(false) }
    val destination = p.outputDestination
    val frameMode = p.outputFrameMode
    val previewAspect = destination.aspectRatio ?: exportPreviewAspect
    DisposableEffect(previewPlayer) { onDispose {previewPlayer.release()} }
    var name by rememberSaveable(p.id) { mutableStateOf(ProjectNaming.exportName(p.title).removeSuffix(".mp4")) }
    var quality by rememberSaveable(p.id) {mutableIntStateOf(if (defaultQuality in listOf(720, 1080)) defaultQuality else if (defaultQuality < 720) 720 else 1080)}
    var bitratePresetName by rememberSaveable(p.id) { mutableStateOf(ExportBitratePreset.HIGH.name) }
    var reportExpanded by rememberSaveable(p.id) { mutableStateOf(false) }
    var framingHelpExpanded by rememberSaveable(p.id) { mutableStateOf(false) }
    var guideKind by rememberSaveable(p.id) { mutableStateOf("BOTH") }
    val bitratePreset = ExportBitratePreset.fromId(bitratePresetName)
    val subtitleSummary = remember(p.subtitles, p.clips) {
        ExportSubtitlePolicy.summarize(p.subtitles, p.durationMs)
    }
    val activeAudios = remember(p.audioTracks, p.clips) { ExportAudioPolicy.activeExtraTracks(p) }
    val musicEnabled = ExportAudioPolicy.activeMusic(p) != null
    val pipAudios = p.overlays.count {
        !it.isImage && !it.muted && ExportAudioPolicy.audible(it.volume)
    }
    var sourceShortSide by remember(p.id, p.clips) { mutableStateOf<Int?>(null) }
    var sourceRates by remember(p.id, p.clips) { mutableStateOf<List<Int>>(emptyList()) }
    // Só consulta metadados locais em IO: não bloqueia a tela e não faz upload da mídia.
    LaunchedEffect(p.id, p.clips) {
        val sources = p.clips.filterNot { it.isImage }.distinctBy { it.uri }
        sourceShortSide = withContext(Dispatchers.IO) {
            sources.mapNotNull { clip ->
                runCatching {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, Uri.parse(clip.uri))
                        val width = retriever.extractMetadata(
                            MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
                        val height = retriever.extractMetadata(
                            MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
                        if (width != null && height != null && width > 0 && height > 0)
                            minOf(width, height) else null
                    } finally { runCatching { retriever.release() } }
                }.getOrNull()
            }.minOrNull()
        }
        sourceRates = withContext(Dispatchers.IO) {
            sources.mapNotNull { VideoFrameRate.read(context, it.uri)?.toInt() }.distinct().sorted()
        }
    }
    var showStutter by remember(p.id) { mutableStateOf(false) }
    var confirmCancelExport by remember {mutableStateOf(false)}
    var confirmStartExport by remember {mutableStateOf(false)}
    // Conteúdo rolável e ação principal fixa. Em telas pequenas/alto zoom, as opções
    // permanecem acessíveis sem esconder o botão de exportação.
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())
            .padding(horizontal=16.dp)) {
            Heading("Exportar vídeo", { if(!working) back() else confirmCancelExport=true })
            Text("Nome do arquivo", style=MaterialTheme.typography.labelMedium,
                color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(value=name,onValueChange={name=it},singleLine=true,
                modifier=Modifier.fillMaxWidth(),textStyle=MaterialTheme.typography.bodyMedium,
                suffix={Text(".mp4")},
                shape=ALStudioShapes.card,enabled=!working)
            Spacer(Modifier.height(20.dp))
            CompactExportLabel("Qualidade",Icons.Default.AspectRatio)
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
                listOf(720,1080).forEach { q ->
                    CompactExportOption("${q}p",
                        if (q == 720) Icons.Default.Hd else Icons.Default.HighQuality,q==quality,!working,
                        Modifier.weight(1f).height(92.dp)) { quality=q }
                }
            }
            if (ExportSourceQualityPolicy.warning(sourceShortSide, quality) != null) {
                Text("Há clipes em ${sourceShortSide}p; eles serão ampliados.",
                    style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.tertiary,
                    modifier=Modifier.padding(top=5.dp))
            }
            Spacer(Modifier.height(20.dp))
            CompactExportLabel("Formato",Icons.Default.MovieFilter)
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
                listOf(
                    Triple(ExportDestination.ORIGINAL,Icons.Default.CropOriginal,"Original"),
                    Triple(ExportDestination.VERTICAL,Icons.Default.CropPortrait,"9:16"),
                    Triple(ExportDestination.HORIZONTAL,Icons.Default.CropLandscape,"16:9")
                ).forEach { (item, icon, label) ->
                    CompactExportOption(label,icon,destination==item,!working,
                        Modifier.weight(1f).height(92.dp)) {
                        if (destination != item) {
                            onOutputChange(item.name, frameMode.name)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            if (destination.hasFixedFrame) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.SpaceBetween) {
                    CompactExportLabel("Enquadramento",Icons.Default.AspectRatio)
                    Text(destination.label,style=MaterialTheme.typography.labelSmall,
                        color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(7.dp),modifier=Modifier.fillMaxWidth()) {
                    CompactExportOption("Mostrar tudo",Icons.Default.AspectRatio,
                        frameMode==VerticalFrameMode.FIT,!working,
                        Modifier.weight(1f).height(42.dp), horizontal=true) {
                        onOutputChange(destination.name, VerticalFrameMode.FIT.name)
                    }
                    CompactExportOption("Preencher",Icons.Default.CenterFocusStrong,
                        frameMode==VerticalFrameMode.CENTER_CROP,!working,
                        Modifier.weight(1f).height(50.dp),horizontal=true) {
                        onOutputChange(destination.name, VerticalFrameMode.CENTER_CROP.name)
                    }
                }
                Spacer(Modifier.height(5.dp))
                CompactExportOption("Fundo desfocado", Icons.Default.AspectRatio,
                    frameMode==VerticalFrameMode.BLUR,!working,
                    Modifier.fillMaxWidth().height(44.dp),horizontal=true) {
                    onOutputChange(destination.name, VerticalFrameMode.BLUR.name)
                }
                VerticalFrameMode.entries.filter { it.backgroundStyle != 0 }.forEach { mode ->
                    CompactExportOption(mode.label, Icons.Default.AspectRatio,
                        frameMode == mode, !working,
                        Modifier.fillMaxWidth().height(44.dp), horizontal=true) {
                        onOutputChange(destination.name, mode.name)
                    }
                }
                if (frameMode.backgroundStyle != 0) {
                    Text("Confira a cor das laterais no trecho renderizado.",
                        fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (frameMode==VerticalFrameMode.BLUR) {
                    Text("A prévia rápida mostra o enquadramento. Use o trecho renderizado para conferir o desfoque.",
                        fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (destination.isVertical) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.SpaceBetween) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(checked=showFrameGuides,onCheckedChange={
                            showFrameGuides=it
                            if(it) previewExpanded=true
                        },
                            enabled=!working,modifier=Modifier.size(38.dp))
                        Text("Guias na prévia",style=MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick={framingHelpExpanded=true},enabled=!working,
                        contentPadding=PaddingValues(horizontal=4.dp,vertical=0.dp)) {
                        Icon(Icons.Default.HelpOutline,contentDescription=null,modifier=Modifier.size(17.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Ver exemplos",fontSize=12.sp)
                    }
                }
                if (frameMode==VerticalFrameMode.CENTER_CROP) {
                    Text("Atenção: o corte central pode ocultar pessoas ou legendas nas bordas.",
                        fontSize=11.sp,color=MaterialTheme.colorScheme.tertiary,
                        lineHeight=14.sp)
                }
            }
            if(destination.hasFixedFrame) {
            Surface(onClick={previewExpanded=!previewExpanded},
                modifier=Modifier.fillMaxWidth(),shape=ALStudioShapes.card,
                color=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.48f)) {
                Row(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=8.dp),
                    verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Visibility,contentDescription=null,modifier=Modifier.size(18.dp),tint=Blue)
                    Spacer(Modifier.width(8.dp))
                    Text("Prévia do enquadramento",fontSize=12.sp,
                        modifier=Modifier.weight(1f),fontWeight=FontWeight.Medium)
                    Icon(if(previewExpanded)Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription=if(previewExpanded)"Recolher prévia" else "Expandir prévia",
                        modifier=Modifier.size(20.dp))
                }
            }
            if(previewExpanded) {
                if (previewActive) {
                Spacer(Modifier.height(8.dp))
                if(destination.isVertical && showFrameGuides) {
                    Row(horizontalArrangement=Arrangement.spacedBy(5.dp),
                        modifier=Modifier.fillMaxWidth()) {
                        listOf("TEXT" to "Legendas", "UI" to "Interface", "BOTH" to "Ambas").forEach { (key,label) ->
                            FilterChip(selected=guideKind==key,onClick={guideKind=key},
                                label={Text(label,fontSize=11.sp)},modifier=Modifier.height(32.dp),
                                enabled=!working)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
                    Box(Modifier.width(if(destination.isVertical) 204.dp else 300.dp)) {
                    InlineVideoPreview(previewAspect) {
                        AndroidView(factory={previewPlayer(it).apply {
                                player=previewPlayer; useController=false
                                configureExportPreviewFrame(this,
                                    destination.hasFixedFrame && frameMode==VerticalFrameMode.CENTER_CROP)
                            }},modifier=Modifier.fillMaxSize(),update={
                                it.player=previewPlayer
                                configureExportPreviewFrame(it,
                                    destination.hasFixedFrame && frameMode==VerticalFrameMode.CENTER_CROP)
                            })
                        p.clips.getOrNull(exportClipIndex)?.let { clip ->
                            val clipStart=p.clips.take(exportClipIndex).sumOf { it.durationMs }
                            val local=(exportPreviewMs-clipStart).coerceIn(0L,clip.durationMs)
                            val previous=EditFeatures.boundary(p,exportClipIndex-1)
                            val next=EditFeatures.boundary(p,exportClipIndex)
                            val fadeIn=EditFeatures.transitionMs(previous,
                                p.clips.getOrElse(exportClipIndex-1){clip}.durationMs,clip.durationMs)
                            val fadeOut=EditFeatures.transitionMs(next,clip.durationMs,
                                p.clips.getOrElse(exportClipIndex+1){clip}.durationMs)
                            TransitionPreviewTint(previous, fadeIn, next, fadeOut,
                                local, clip.durationMs)
                        }
                        p.overlays.forEach { pip ->
                            if(exportPreviewMs>=pip.startAtMs && exportPreviewMs<pip.startAtMs+pip.durationMs) {
                                key(pip.id) {
                                    PipLayer(pip,exportPreviewMs-pip.startAtMs,previewPlayer.isPlaying,
                                        editable=false) { }
                                }
                            }
                        }
                        SubtitlePreviewPolicy.firstAt(p.subtitles, exportPreviewMs)
                            ?.let { cue -> SubtitleOverlayOnFrame(cue,editable=false,playbackMs=exportPreviewMs) }
                        watermarkCue
                            ?.takeIf { exportPreviewMs >= it.startMs && exportPreviewMs < it.endMs }?.let { watermark ->
                            TextWatermarkOverlayOnFrame(watermark,editable=false,playbackMs=exportPreviewMs)
                        }
                        if(destination.isVertical && showFrameGuides) {
                            if(guideKind != "UI") {
                                Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
                                    Box(Modifier.fillMaxWidth(.82f).fillMaxHeight(.72f).border(
                                        1.dp,Color(0xFF5ED1E6),RoundedCornerShape(6.dp)))
                                }
                            }
                            if(guideKind != "TEXT") {
                                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                    .height(29.dp).background(Color.Black.copy(alpha=.47f)))
                                Box(Modifier.align(Alignment.CenterEnd).width(24.dp)
                                    .fillMaxHeight(.42f).background(Color.Black.copy(alpha=.30f)))
                            }
                        }
                        Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
                            IconButton(onClick={
                                previewPlaying=!previewPlaying
                                if(previewPlaying) {
                                    if (previewPlayer.playbackState == androidx.media3.common.Player.STATE_ENDED)
                                        previewPlayer.seekTo(0,0L)
                                    previewPlayer.play()
                                } else previewPlayer.pause()
                            }) {
                                Icon(if(previewPlaying)Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                    "Reproduzir prévia",tint=Color.White,
                                    modifier=Modifier.size(45.dp))
                            }
                        }
                    }
                    }
                }
                }
                if (p.clips.any { it.localizedBlur != null }) Text(
                    "Desfoque ativo: a prévia rápida não exibe esse efeito. Confira o vídeo renderizado.",
                    style=MaterialTheme.typography.labelSmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Esta prévia reproduz os clipes, mas NÃO a mixagem final de narração, música e áudios extras. " +
                    "Guias não entram no MP4. Confira o som e as legendas no arquivo salvo.",
                    style=MaterialTheme.typography.labelSmall,
                    color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            }
            subtitleSummary.warnings.forEach { warning ->
                Text("Atenção: $warning", style=MaterialTheme.typography.bodySmall,
                    color=MaterialTheme.colorScheme.error)
            }
            if(result.isNotBlank()) Text(result,modifier=Modifier.padding(vertical=5.dp),
                color=if(result.startsWith("Erro"))MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface)
            qualityReport?.takeIf { it.fellBackInResolution }?.lines()?.filter { it.startsWith("Aviso:") }
                ?.forEach { line -> Text(line, style=MaterialTheme.typography.bodySmall,
                    color=MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(8.dp))
            CompactExportLabel("Tamanho e nitidez",Icons.Default.Tune)
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
                ExportBitratePreset.values().forEach { preset ->
                    val label = if (preset == ExportBitratePreset.COMPACT) "Menor" else preset.label
                    val icon = when (preset) {
                        ExportBitratePreset.COMPACT -> Icons.Default.Compress
                        ExportBitratePreset.HIGH -> Icons.Default.Star
                        else -> Icons.Default.AutoAwesome
                    }
                    CompactExportOption(label,icon,bitratePreset==preset,!working,
                        Modifier.weight(1f).height(92.dp)) {
                        bitratePresetName=preset.name
                    }
                }
            }
            if (sourceRates.size > 1) Text("Há clipes com taxas de quadros diferentes. Teste a mudança de cena.",
                style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.tertiary)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeUp,null,tint=Blue,modifier=Modifier.size(34.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Equilibrar volume dos clipes")
                    Text("Reduz os clipes mais altos. A análise pode demorar.",
                        style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = balanceClipAudio, onCheckedChange = { balanceClipAudio = it }, enabled = !working)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    previewPlayer.pause()
                    previewPlaying = false
                    sampleStart = if (previewExpanded) exportPreviewMs else initialPositionMs
                }, enabled = !working && p.durationMs > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 88.dp), shape = ALStudioShapes.card,
                    contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PlayCircle,null,Modifier.size(36.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Testar trecho",maxLines=1,fontSize=13.sp)
                    }
                }
                OutlinedButton(onClick = {
                    previewPlayer.pause()
                    showStutter = true
                }, modifier = Modifier.weight(1f).heightIn(min = 88.dp), shape = ALStudioShapes.card,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    enabled = !working && p.clips.any { !it.isImage && it.durationMs >= 500L }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Speed,null,Modifier.size(36.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Analisar engasgos",maxLines=1,fontSize=13.sp)
                    }
                }
            }
            qualityReport?.let { report ->
                TextButton(onClick = { reportExpanded = !reportExpanded }) {
                    Icon(Icons.Default.Info,null,Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (reportExpanded) "Ocultar detalhes do último MP4" else "Ver detalhes do último MP4")
                }
                if (reportExpanded) report.lines().forEach { line ->
                    Text(line,style=MaterialTheme.typography.bodySmall,
                        color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        Surface(shadowElevation=8.dp,color=MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal=16.dp,vertical=7.dp)) {
                Text("≈ ${(VideoExportQuality.estimatedMiBForDuration(p.durationMs,quality,true,bitratePreset) * 1.048576).roundToInt()} MB",
                    style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,
                    modifier=Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(5.dp))
                Row(Modifier.fillMaxWidth()) {
                    Button(onClick={
                        if(name.isNotBlank() && p.clips.isNotEmpty() && !working)
                            confirmStartExport=true
                    },enabled=!working && name.isNotBlank() && p.clips.isNotEmpty(),
                        modifier=Modifier.weight(1f).heightIn(min = 48.dp),
                        shape=ALStudioShapes.card,
                        colors=ButtonDefaults.buttonColors(containerColor=Blue)) {
                        Icon(Icons.Default.SaveAlt,contentDescription=null,modifier=Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Salvar vídeo",fontWeight=FontWeight.SemiBold)
                    }
                }
            }
        }
    }
    sampleStart?.let { start ->
        ExportSampleDialog(p, start, quality, bitratePreset, destination, frameMode, balanceClipAudio) { sampleStart = null }
    }
    if (confirmStartExport) {
        val safeName = ProjectNaming.exportName(name)
        val estimated = VideoExportQuality.estimatedMiBForDuration(
            p.durationMs, quality, true, bitratePreset)
        val requiredBytes = VideoExportQuality.minimumFreeBytes(p.durationMs, quality, true, bitratePreset)
        val availableBytes = context.cacheDir.usableSpace
        val storageEnough = availableBytes >= requiredBytes
        ALStudioActionDialog(title = "Tudo pronto para exportar",
            description = "Confira as configurações antes de salvar seu vídeo.",
            icon = Icons.Default.SaveAlt,
            primaryLabel = "Exportar vídeo", secondaryLabel = "Voltar e revisar",
            onDismiss = { confirmStartExport = false },
            onConfirm = {
                confirmStartExport = false
                if (!working && p.clips.isNotEmpty()) {
                    previewPlayer.pause()
                    previewPlaying = false
                    exportVm.start(p, quality, safeName, bitratePreset, destination, frameMode, balanceClipAudio)
                }
            }, confirmEnabled = !working && p.clips.isNotEmpty() && storageEnough) {
            Surface(shape = ALStudioShapes.item,
                color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VideoFile, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(9.dp))
                        Text(safeName, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Text("Destino · Filmes/" + MediaOutputFolders.VIDEO_DIR,
                        style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    Text("Som: ${activeAudios.size} faixa(s) adicional(is), " +
                        "${if (musicEnabled) "música ativa" else "música ausente/silenciada"}, " +
                        "$pipAudios PiP(s) com áudio habilitado (origem será verificada).", style=MaterialTheme.typography.bodySmall)
                    Text("Reserva estimada: ${VideoExportQuality.roundedMiB(requiredBytes)} MiB · " +
                        "livres: ${availableBytes / 1048576L} MiB (armazenamento interno).",
                        style=MaterialTheme.typography.bodySmall,
                        color=if (storageEnough) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
                    if (!storageEnough) Text("Libere espaço ou reduza a qualidade antes de exportar.",
                        style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.error)
                    Text("Legendas: ${subtitleSummary.valid} visíveis no intervalo do vídeo.",
                        style=MaterialTheme.typography.bodySmall)
                    subtitleSummary.warnings.forEach { warning ->
                        Text("Atenção: $warning", style=MaterialTheme.typography.bodySmall,
                            color=MaterialTheme.colorScheme.error)
                    }
                    HorizontalDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("${quality}p", fontWeight = FontWeight.Bold)
                            Text("Resolução", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("${VideoExportQuality.videoBitrateBps(quality, bitratePreset)/1_000_000} Mb/s",
                                fontWeight = FontWeight.Bold)
                            Text("Solicitado", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("≈ ${(estimated * 1.048576).roundToInt()} MB", fontWeight = FontWeight.Bold)
                            Text("Estimativa", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Info, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp))
                Text("Mantenha o aplicativo aberto. O arquivo será salvo na galeria, " +
                    "sem publicar automaticamente em nenhuma rede.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f))
            }
        }
    }
    if(framingHelpExpanded) {
        AlertDialog(onDismissRequest={framingHelpExpanded=false},
            title={Text("Enquadramento e margens")},
            text={Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Row(horizontalArrangement=Arrangement.SpaceEvenly,modifier=Modifier.fillMaxWidth()) {
                    ExportFrameIllustration(false)
                    ExportFrameIllustration(true)
                }
                Text("Mostrar tudo: mantém o quadro completo, com barras quando a proporção muda.",
                    style=MaterialTheme.typography.bodySmall)
                Text("Preencher: usa toda a altura e largura do formato, mas corta as laterais (ou topo/baixo) da origem.",
                    style=MaterialTheme.typography.bodySmall)
                Text("Guias de legendas: contorno central indica área sugerida. " +
                    "Guias de interface: faixas sombreadas simulam botões e descrição. " +
                    "As margens reais variam por rede e podem mudar.",
                    style=MaterialTheme.typography.bodySmall)
            }},
            confirmButton={TextButton(onClick={
                showFrameGuides=true
                previewExpanded=true
                framingHelpExpanded=false
            }) {Text("Ver guias na prévia")}},
            dismissButton={TextButton(onClick={framingHelpExpanded=false}) {Text("Fechar")}})
    }
    // Uma tela de progresso clara, com progresso verdadeiro somente durante RENDERING.
    if (working) {
        Dialog(onDismissRequest = {}, properties = DialogProperties(
            dismissOnBackPress = false, dismissOnClickOutside = false,
            usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxSize(), color=MaterialTheme.colorScheme.background) {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                        .padding(horizontal=24.dp, vertical=24.dp),
                    horizontalAlignment=Alignment.CenterHorizontally,
                    verticalArrangement=Arrangement.SpaceBetween) {
                    Column(horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Surface(shape=RoundedCornerShape(20.dp),
                            color=MaterialTheme.colorScheme.primaryContainer) {
                            Icon(Icons.Default.MovieFilter, null, tint=Blue,
                                modifier=Modifier.padding(17.dp).size(34.dp))
                        }
                        Spacer(Modifier.height(3.dp))
                        Text("Preparando seu vídeo", style=MaterialTheme.typography.headlineSmall,
                            fontWeight=FontWeight.Bold)
                        Text(exportingName, style=MaterialTheme.typography.bodyMedium,
                            color=MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign=TextAlign.Center, maxLines=2,
                            overflow=TextOverflow.Ellipsis)
                        Text("${VideoExportFormatPolicy.requestedLabel(destination,exportState.quality)} · " +
                            "${bitratePreset.label} · MP4",
                            style=MaterialTheme.typography.labelMedium,
                            color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Card(Modifier.fillMaxWidth(), shape=RoundedCornerShape(22.dp),
                        colors=CardDefaults.cardColors(
                            containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment=Alignment.CenterHorizontally,
                            verticalArrangement=Arrangement.spacedBy(13.dp)) {
                            val actualPercent=ExportProgressUi.renderPercent(exportPhase,progress)
                            Box(Modifier.size(164.dp), contentAlignment=Alignment.Center) {
                                if (actualPercent == null) {
                                    CircularProgressIndicator(modifier=Modifier.size(150.dp),
                                        strokeWidth=8.dp)
                                    Icon(Icons.Default.HourglassTop, null, tint=Blue,
                                        modifier=Modifier.size(38.dp))
                                } else {
                                    CircularProgressIndicator(progress={actualPercent/100f},
                                        modifier=Modifier.size(150.dp), strokeWidth=9.dp)
                                    Text("$actualPercent%",fontSize=36.sp,
                                        fontWeight=FontWeight.Bold)
                                }
                            }
                            Text(ExportProgressUi.stageLabel(exportPhase),
                                textAlign=TextAlign.Center,
                                style=MaterialTheme.typography.titleMedium,
                                fontWeight=FontWeight.SemiBold)
                            Text("Tempo decorrido: ${ExportProgressUi.elapsedLabel(elapsedSeconds)}",
                                style=MaterialTheme.typography.bodyMedium,
                                color=MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ExportProgressUi.progressExplanation(exportPhase),
                                textAlign=TextAlign.Center,
                                style=MaterialTheme.typography.bodySmall,
                                color=MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(),
                                horizontalArrangement=Arrangement.SpaceEvenly) {
                                listOf("Preparar", "Codificar", "Salvar").forEachIndexed { idx, label ->
                                    Column(horizontalAlignment=Alignment.CenterHorizontally,
                                        verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                        val done=when (exportPhase) {
                                            ExportPhase.PREPARING -> idx==0
                                            ExportPhase.RENDERING -> idx<=1
                                            ExportPhase.SAVING -> true
                                        }
                                        Icon(if(done)Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            null,Modifier.size(18.dp),
                                            tint=if(done)Blue else MaterialTheme.colorScheme.outline)
                                        Text(label,style=MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                    Column(horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Text("Você pode usar outro aplicativo ou bloquear a tela enquanto o vídeo é gerado.",
                            textAlign=TextAlign.Center,
                            style=MaterialTheme.typography.bodySmall,
                            color=MaterialTheme.colorScheme.onSurfaceVariant)
                        BackgroundMediaButton()
                        OutlinedButton(onClick={confirmCancelExport=true},
                            enabled=ExportProgressUi.canCancel(exportPhase),
                            modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),
                            shape=ALStudioShapes.button) {
                            Icon(Icons.Default.Close,null,Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if(exportPhase==ExportPhase.SAVING)
                                "Finalizando…" else "Cancelar exportação")
                        }
                    }
                }
            }
        }
    }
    if (confirmCancelExport && working && ExportProgressUi.canCancel(exportPhase)) {
        AlertDialog(onDismissRequest={confirmCancelExport=false},
            title={Text("Cancelar exportação?")},
            text={Text("O vídeo parcial será descartado. O projeto e os arquivos originais serão preservados.")},
            confirmButton={TextButton(onClick={
                confirmCancelExport=false
                exportVm.cancel()
            }) {Text("Cancelar exportação")}},
            dismissButton={TextButton(onClick={confirmCancelExport=false}) {Text("Continuar")}})
    }
    if (showStutter && !working) {
        ExportStutterDialog(p, if (previewExpanded) exportPreviewMs else initialPositionMs,
            exportVm.lastExportVideo?.takeIf { exportVm.isForProject(p.id) },
            quality, bitratePreset, destination, frameMode, onClose = { showStutter = false })
    }
    // Confirmação somente após MediaStore concluir.
    savedVideo?.takeIf { exportVm.isForProject(p.id) }?.let { savedUri ->
        VideoSavedDialog(uri=savedUri,name=savedName,editLabel="Voltar ao editor",
            exportDetails=qualityReport?.lines().orEmpty(), qualityReport=qualityReport,
            videoContext=remember(p.id, p.title, p.subtitles) {
                buildString {
                    if (p.title.isNotBlank() && p.title != "Meu vídeo")
                        append("Título do projeto: ${p.title.take(120)}\n")
                    val subtitleText = p.subtitles.sortedBy { it.startMs }
                        .map { it.text.trim() }.filter { it.isNotEmpty() }
                        .distinct().joinToString(" ").take(750)
                    if (subtitleText.isNotBlank()) append("Legendas do vídeo: $subtitleText")
                }
            },
            initialPublicationDraft=p.publicationDraft,
            projectPublicationTitle=p.title,
            onPublicationDraftSave=onPublicationDraftSave,
            onEdit={ _ -> exportVm.dismissSaved();back()},
            closeLabel="Concluir",
            onAnalyze = if (p.clips.any { !it.isImage && it.durationMs >= 500L }) ({
                exportVm.dismissSaved()
                previewPlayer.pause()
                showStutter = true
            }) else null,
            onClose={ if (onComplete()) exportVm.dismissSaved() })
    }

}
