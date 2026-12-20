package alsistemas.alstudio

import kotlin.math.roundToInt

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

// Extraído da MainActivity na v0.1.53 para reutilização de componentes.

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PipScreen(p: VideoProject, selectedId: String, onSelect: (String) -> Unit,
                      back: () -> Unit, onChange: (Overlay) -> Unit,
                      onRemove: (String) -> Unit, choose: (Boolean) -> Unit,
                      tabs: @Composable () -> Unit = {},
                      chooseLibrary: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val pip = p.overlays.firstOrNull { it.id == selectedId } ?: p.overlays.firstOrNull()
    val total = p.durationMs.coerceAtLeast(1L)
    val sourceAspect = remember(pip?.uri, pip?.isImage) {
        pip?.let { mediaAspect(context, it.uri, it.isImage) } ?: 16f / 9f
    }
    val player = remember(p.id) { diagnosticPlayer(context) }
    var playing by remember(p.id) { mutableStateOf(false) }
    var previewTime by remember(p.id) { mutableLongStateOf(pip?.startAtMs ?: 0L) }
    val canvasIndex=AdaptiveVideoLayout.activeClipIndex(p.clips.map { it.durationMs },previewTime)
    val canvasClip=p.clips.getOrNull(canvasIndex)
    val canvasSourceAspect=remember(canvasClip?.uri,canvasClip?.isImage) {
        canvasClip?.let { mediaAspect(context,it.uri,it.isImage) } ?: 16f/9f
    }
    val canvasAspect = p.outputDestination.aspectRatio ?: canvasSourceAspect
    val sideAnchors = SideBranding.anchors(p.outputDestination, p.outputFrameMode, canvasSourceAspect)
    var activePanel by remember(p.id) { mutableStateOf<String?>(null) }
    val panelVisible = activePanel != null
    var optionsVisible by remember(p.id) { mutableStateOf(false) }
    var showTimePresets by remember(p.id) { mutableStateOf(false) }
    val tools = listOf(
        Triple("position", "Posição", Icons.Default.OpenWith),
        Triple("size", "Tamanho", Icons.Default.AspectRatio),
        Triple("duration", "Duração", Icons.Default.Schedule),
        Triple("opacity", "Opacidade", Icons.Default.Opacity)
    )
    fun openPanel(section: String) {
        player.pause()
        activePanel = section
    }
    fun closePanel() {
        showTimePresets = false
        activePanel = null
    }
    var previewExpanded by remember(p.id) { mutableStateOf(false) }
    var showPipHelp by remember(p.id) { mutableStateOf(false) }
    val overlaySourceDuration by produceState<Long?>(null, pip?.uri, pip?.isImage) {
        value = if (pip == null || pip.isImage) null else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            verifiedMediaDuration(context, android.net.Uri.parse(pip.uri)).takeIf { it > 0L }
        }
    }
    fun applyPreset(period: PipTimePresets.Period) {
        val selected = pip ?: return
        val adjusted = PipTimePresets.limited(period, selected.isImage,
            overlaySourceDuration?.minus(selected.sourceStartMs)?.coerceAtLeast(0L))
        if (adjusted == null) {
            android.widget.Toast.makeText(context,
                "Não foi possível confirmar a duração do vídeo do PiP.",
                android.widget.Toast.LENGTH_LONG).show()
            return
        }
        if (adjusted.durationMs != period.durationMs) {
            android.widget.Toast.makeText(context,
                "PiP limitado à duração da mídia original.",
                android.widget.Toast.LENGTH_LONG).show()
        }
        onChange(selected.copy(startAtMs=adjusted.startMs, durationMs=adjusted.durationMs))
        showTimePresets = false
    }
    var limited by remember(pip?.id) { mutableStateOf(false) }
    fun resize(request: Float, mode: String) {
        val layer = pip ?: return
        val scale = OverlayEditorLogic.editedScale(request, mode)
        val (w, h) = OverlayEditorLogic.dimensions(scale, sourceAspect, canvasAspect, mode)
        val free = mode == OverlayEditorLogic.FILL
        val (oldW, oldH) = OverlayEditorLogic.dimensions(layer.scale, sourceAspect, canvasAspect, layer.fitMode)
        val x = OverlayEditorLogic.position(layer.x, oldW, layer.freePosition)
        val y = OverlayEditorLogic.position(layer.y, oldH, layer.freePosition)
        onChange(layer.copy(scale = scale, fitMode = mode, freePosition = free,
            x = OverlayEditorLogic.position(x, w, free), y = OverlayEditorLogic.position(y, h, free)))
        limited = request > scale
    }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(p.clips) {
        if (p.clips.isNotEmpty()) {
            player.setMediaItems(p.clips.map { clip ->
                ClipMediaItems.playback(clip)
            })
            player.prepare()
            seekProjectPosition(player, p.clips, previewTime)
        }
    }
    // A seleção de camada posiciona o cursor no início dela; mexer no slider não força seek.
    LaunchedEffect(pip?.id) {
        if (pip != null && p.clips.isNotEmpty() && !player.isPlaying) {
            previewTime = pip.startAtMs
            seekProjectPosition(player, p.clips, previewTime)
        }
        closePanel()
    }
    LaunchedEffect(player, p.clips) {
        while (true) {
            playing = player.isPlaying
            if (player.isPlaying) previewTime = projectPosition(player, p.clips, p.durationMs)
            delay(150)
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        if (!previewExpanded) {
            Heading("Camadas", back)
            tabs()
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!previewExpanded) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (p.overlays.isEmpty()) Text("Adicione uma imagem ou vídeo", Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall)
                else Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    p.overlays.forEachIndexed { index, item ->
                        FilterChip(selected = pip?.id == item.id, onClick = { onSelect(item.id) },
                            label = { Text("PiP ${index + 1}", fontSize = 12.sp, maxLines = 1) })
                    }
                }
                IconButton(onClick = { player.pause(); chooseLibrary(false) },
                    enabled = p.overlays.size < OverlayPlacement.MAX_PIPS) {
                    Icon(Icons.Default.Folder, "Biblioteca de marcas e PiPs")
                }
                IconButton(onClick = { player.pause(); choose(false) },
                    enabled = p.overlays.size < OverlayPlacement.MAX_PIPS) {
                    Icon(Icons.Default.Add, "Adicionar PiP")
                }
                if (pip != null) Box {
                    IconButton(onClick = { optionsVisible = true }) {
                        Icon(Icons.Default.MoreVert, "Mais opções do PiP selecionado")
                    }
                    DropdownMenu(expanded = optionsVisible, onDismissRequest = { optionsVisible = false }) {
                        DropdownMenuItem(text = { Text("Trocar mídia") }, onClick = {
                            optionsVisible = false
                            player.pause()
                            choose(true)
                        })
                        DropdownMenuItem(text = { Text("Trocar pela biblioteca") }, onClick = { optionsVisible = false; player.pause(); chooseLibrary(true) })
                        if (!pip.isImage) DropdownMenuItem(text = { Text("Som do PiP") }, onClick = {
                            optionsVisible = false
                            openPanel("sound")
                        })
                    }
                }
            }
            if (pip != null) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Prévia", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    if (!previewExpanded) IconButton(onClick = { showPipHelp = !showPipHelp }) {
                        Icon(Icons.Default.HelpOutline, "Ajuda dos controles", Modifier.size(18.dp))
                    }
                    TextButton(onClick = { previewExpanded = !previewExpanded },
                        contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)) {
                        Icon(if (previewExpanded) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            if (previewExpanded) "Reduzir prévia" else "Ampliar prévia",
                            modifier = Modifier.size(19.dp))
                        Text(if (previewExpanded) "Reduzir" else "Ampliar", fontSize = 12.sp)
                    }
                }
                LayerPreviewFrame(canvasAspect, Modifier.weight(1f)) {
                    AndroidView(factory = { previewPlayer(it).apply {
                        this.player = player
                        useController = false
                    } }, update = { it.player = player; configureExportPreviewFrame(it, p.outputFrameMode == VerticalFrameMode.CENTER_CROP && p.outputDestination.hasFixedFrame) }, modifier = Modifier.fillMaxSize())
                    p.overlays.forEach { layer ->
                        val active = previewTime >= layer.startAtMs &&
                            previewTime < layer.startAtMs + layer.durationMs
                        if (active || (layer.id == pip?.id && !playing)) {
                            key(layer.id) {
                                PipLayer(layer, (previewTime - layer.startAtMs).coerceAtLeast(0L),
                                    playing && active, editable = layer.id == pip?.id,
                                    onUpdate = onChange)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Text("Vídeo:", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        EditableSeekTime(previewTime, total, onSeek = { ms ->
                            previewTime = ms
                            seekProjectPosition(player, p.clips, ms)
                        }, modifier = Modifier.weight(1f))
                    }
                    TextButton(onClick = {
                        if (player.isPlaying) player.pause() else player.play()
                        playing = player.isPlaying
                    }, contentPadding = PaddingValues(horizontal = 2.dp)) {
                        Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                            "Reproduzir ou pausar vídeo")
                        Text(if (playing) "Pausar" else "Reproduzir", fontSize = 12.sp)
                    }
                }
                Slider(value = previewTime.toFloat().coerceIn(0f, total.toFloat()),
                    onValueChange = { next ->
                        previewTime = next.toLong()
                        seekProjectPosition(player, p.clips, previewTime)
                    }, valueRange = 0f..total.toFloat(),
                    modifier = Modifier.fillMaxWidth().height(36.dp))
                if (!previewExpanded && showPipHelp) Text(
                    "Arraste ou pince o PiP. Toque no horário para digitar ou abra um ajuste abaixo.",
                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!previewExpanded) Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    tools.forEach { (key, label, icon) ->
                        LayerTool(label, icon, Modifier.weight(1f),
                            value = when (key) {
                                "position" -> "Ajustar"
                                "size" -> "${(pip.scale * 100).roundToInt()}%"
                                "duration" -> displayEditableTime(pip.durationMs)
                                "opacity" -> "${(pip.opacity * 100).roundToInt()}%"
                                else -> null
                            }) {
                            openPanel(key)
                        }
                    }
                }
            }
        }
        if (!previewExpanded) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { pip?.let { onRemove(it.id) } }, enabled = pip != null,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = ALStudioShapes.button) {
                Icon(Icons.Default.Delete, null)
                Text(" Remover")
            }
            Button(onClick = back, modifier = Modifier.weight(1f).height(48.dp),
                shape = ALStudioShapes.button) {
                Icon(Icons.Default.Check, null)
                Text(" Aplicar")
            }
        }
    }
    androidx.activity.compose.BackHandler(enabled = previewExpanded && !panelVisible) { previewExpanded = false }
    // Uma janela por ferramenta; somente o conteúdo central rola.
    if (panelVisible && pip != null) {
        val section = activePanel
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val sheetHeight = (LocalConfiguration.current.screenHeightDp * 0.64f).dp
        ModalBottomSheet(
            onDismissRequest = ::closePanel,
            sheetState = sheetState,
            shape = ALStudioShapes.sheet,
            containerColor = MaterialTheme.colorScheme.surface,
            scrimColor = Color.Black.copy(alpha = 0.12f),
            dragHandle = null
        ) {
            Column(Modifier.fillMaxWidth()
                .heightIn(max = sheetHeight)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    val title = tools.firstOrNull { it.first == section }?.second ?: "Som"
                    Text("$title • PiP ${p.overlays.indexOfFirst { it.id == pip.id } + 1}",
                        style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = ::closePanel) { Icon(Icons.Default.Close, "Fechar painel") }
                }
                key(section, pip.id) {
                    Column(Modifier.weight(1f, fill = false).fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        when (section) {
                            "position" -> {
                                Text("Escolha um ponto ou ajuste com as setas. Conflitos continuam exigindo confirmação.",
                                    style = MaterialTheme.typography.bodySmall)
                                if (pip != null && pip.isImage && sideAnchors != null) {
                                    Text("Logotipo nas laterais", style = MaterialTheme.typography.titleSmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Esquerda" to sideAnchors.first, "Direita" to sideAnchors.second).forEach { (label, x) ->
                                            OutlinedButton(onClick = {
                                                val scale = SideBranding.logoScale(pip.scale, sourceAspect, canvasAspect, sideAnchors.first * 2f)
                                                onChange(pip.copy(x = x, y = .5f, scale = scale, fitMode = OverlayEditorLogic.FIT))
                                            }, modifier = Modifier.weight(1f)) { Text(label) }
                                        }
                                    }
                                    Text("Ajuste a duração para cobrir toda a compilação, se desejar.", style = MaterialTheme.typography.bodySmall)
                                }
                                PipPrecisionControls(pip, sourceAspect, canvasAspect, onChange)
                            }
                            "size" -> {
                                if (pip != null) {
                                    Text("Enquadramento",fontWeight=FontWeight.Medium)
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        FilterChip(selected=pip.fitMode==OverlayEditorLogic.FIT,
                                            onClick={resize(pip.scale, OverlayEditorLogic.FIT)},
                                            label={Text("Ajustar")})
                                        FilterChip(selected=pip.fitMode==OverlayEditorLogic.FILL,
                                            onClick={resize(pip.scale, OverlayEditorLogic.FILL)},
                                            label={Text("Preencher")})
                                    }
                                    val maxScale = OverlayEditorLogic.editedScale(1.5f, pip.fitMode)
                                    Slider(value = pip.scale.coerceIn(.05f, maxScale),
                                        onValueChange = {
                                            resize(it, pip.fitMode)
                                        }, valueRange = .05f..maxScale)
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween) {
                                        OutlinedButton(onClick = { resize(pip.scale - .01f, pip.fitMode) },
                                            enabled = pip.scale > OverlayEditorLogic.MIN_SCALE) { Text("−1%") }
                                        Text("${(pip.scale * 100).roundToInt()}%")
                                        OutlinedButton(onClick = { resize(pip.scale + .01f, pip.fitMode) },
                                            enabled = pip.scale < OverlayEditorLogic.editedScale(1.5f, pip.fitMode)) { Text("+1%") }
                                    }
                                    OutlinedButton(onClick = {
                                        onChange(pip.copy(scale = 1f, fitMode = OverlayEditorLogic.FIT,
                                            freePosition = false, x = .5f, y = .5f))
                                    }, modifier = Modifier.fillMaxWidth()) { Text("Maior tamanho sem corte") }
                                    var sizesOpen by remember { mutableStateOf(false) }
                                    Box {
                                        OutlinedButton(onClick = { sizesOpen = true }) { Text("Escolher tamanho · ${ (pip.scale * 100).roundToInt() }%") }
                                        DropdownMenu(expanded = sizesOpen, onDismissRequest = { sizesOpen = false }) {
                                            (listOf(5) + (10..(if (pip.fitMode == OverlayEditorLogic.FILL) 150 else 100) step 10).toList()).forEach { percent ->
                                                DropdownMenuItem(text = { Text("$percent%") }, onClick = { sizesOpen = false; resize(percent / 100f, pip.fitMode) })
                                            }
                                        }
                                    }
                                    Text(if (limited) "Ajustado para 100% para caber no vídeo." else
                                        "Ajustar encaixa a camada até 100%. Preencher permite ampliar até 150%.",
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            "duration" -> {
                                if (pip != null && pip.isImage) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Acompanhar duração do projeto", modifier = Modifier.weight(1f))
                                        Switch(checked = pip.followProjectDuration, onCheckedChange = { linked ->
                                            onChange(if (linked) pip.copy(followProjectDuration = true, startAtMs = 0L, durationMs = total)
                                                else pip.copy(followProjectDuration = false))
                                        })
                                    }
                                }
                                if (pip?.followProjectDuration == true) {
                                    Text("Do início ao fim · ${formatPipMs(total)}. Desative para ajustar manualmente.")
                                } else if (pip != null) {
                                    Box {
                                        OutlinedButton(onClick = { showTimePresets = true }) {
                                            Text("Aplicar a")
                                            Icon(Icons.Default.ArrowDropDown, null)
                                        }
                                        DropdownMenu(expanded = showTimePresets,
                                            onDismissRequest = { showTimePresets = false }) {
                                            DropdownMenuItem(text = { Text("Projeto inteiro") },
                                                onClick = { applyPreset(PipTimePresets.Period(0L, total)) })
                                            PipTimePresets.clipPeriods(p.clips.map { it.durationMs })
                                                .forEachIndexed { i, period ->
                                                    DropdownMenuItem(text = {
                                                        Text("${i + 1}º clipe · ${displayEditableTime(period.durationMs)}")
                                                    }, onClick = { applyPreset(period) })
                                                }
                                            DropdownMenuItem(text = { Text("Do cursor até o fim") },
                                                enabled = total - previewTime >= 500L,
                                                onClick = { applyPreset(PipTimePresets.Period(previewTime, total)) })
                                        }
                                    }
                                    val end = (pip.startAtMs + pip.durationMs).coerceAtMost(total)
                                    val minLength = minOf(500L, total)
                                    // A edição por horários deve respeitar também o recorte
                                    // da origem feito com as alças da timeline.
                                    val sourceRemaining = if (pip.isImage) total else
                                        (overlaySourceDuration?.minus(pip.sourceStartMs)
                                            ?.coerceAtLeast(minLength) ?: pip.durationMs)
                                    fun limitedEnd(at: Long): Long =
                                        minOf(total,at+sourceRemaining)
                                            .coerceAtLeast(at+minLength).coerceAtMost(total)
                                    Row(Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        TimeDigitsField("Início", pip.startAtMs, total,
                                            valid={it in 0L..(end-minLength).coerceAtLeast(0L)},
                                            onCommit={ typed -> onChange(pip.copy(
                                                startAtMs=typed,durationMs=minOf(end,limitedEnd(typed))-typed)) },
                                            modifier=Modifier.weight(1f),compact=true)
                                        TimeDigitsField("Fim", end, total,
                                            valid={it in (pip.startAtMs+minLength).coerceAtMost(total)..limitedEnd(pip.startAtMs)},
                                            onCommit={ typed -> onChange(pip.copy(
                                                durationMs=typed-pip.startAtMs)) },
                                            modifier=Modifier.weight(1f),compact=true)
                                    }
                                    Text("Intervalo selecionado: ${formatPipMs(pip.durationMs)}",
                                        style=MaterialTheme.typography.bodySmall)
                                    if (total > minLength) RangeSlider(
                                        value=pip.startAtMs.toFloat().coerceIn(0f,total.toFloat())..
                                            end.toFloat().coerceIn(0f,total.toFloat()),
                                        onValueChange={ range ->
                                            val begin=range.start.toLong().coerceIn(0L,total-minLength)
                                            val finish=range.endInclusive.toLong().coerceIn(begin+minLength,total)
                                            onChange(pip.copy(startAtMs=begin,
                                                durationMs=minOf(finish,limitedEnd(begin))-begin))
                                        },
                                        valueRange=0f..total.toFloat())
                                    Text("Toque em Início ou Fim para digitar; use a barra para ajustar ambos.",
                                        style=MaterialTheme.typography.bodySmall)
                                }
                            }
                            "opacity" -> {
                                Text("Opacidade do PiP · ${(pip.opacity * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.bodySmall)
                                Slider(value = pip.opacity.coerceIn(0f, 1f),
                                    onValueChange = { value -> onChange(pip.copy(opacity=value)) },
                                    valueRange = 0f..1f)
                            }
                            "sound" -> if (!pip.isImage) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Som do PiP selecionado", Modifier.weight(1f))
                                    Switch(checked = !pip.muted,
                                        onCheckedChange = { onChange(pip.copy(muted = !it)) })
                                }
                                if (!pip.muted) {
                                    Text("Volume: ${(pip.volume * 100).toInt()}%")
                                    Slider(value = pip.volume.coerceIn(0f, 1f),
                                        onValueChange = { onChange(pip.copy(volume = it)) }, valueRange = 0f..1f)
                                }
                            }
                            else -> Unit
                        }
                    }
                }
                Button(onClick = ::closePanel,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ALStudioShapes.item) {
                    Icon(Icons.Default.Check, null)
                    Text(" Concluído")
                }
            }
        }
    }
}

/** Tocar no horário substitui o texto por um campo numérico na própria tela. */
@Composable
internal fun EditableSeekTime(currentMs: Long, totalMs: Long, onSeek: (Long) -> Unit,
                             modifier: Modifier = Modifier) {
    var editing by remember { mutableStateOf(false) }
    if (!editing) {
        TextButton(onClick = {
            editing = true
        }, modifier = modifier, contentPadding = PaddingValues(horizontal = 3.dp)) {
            Text("${displayEditableTime(currentMs)} / ${displayEditableTime(totalMs)}",
                style = MaterialTheme.typography.bodySmall)
            Icon(Icons.Default.Edit, "Digitar horário", Modifier.size(14.dp))
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            TimeDigitsField("Ir para", currentMs, totalMs,
                onCommit = { onSeek(it); editing = false },
                modifier = Modifier.weight(1f))
            IconButton(onClick = { editing = false }) {
                Icon(Icons.Default.Close, "Cancelar edição")
            }
        }
    }
}

internal fun displayEditableTime(ms: Long): String =
    if (ms % 1000L == 0L) formatMs(ms) else formatPipMs(ms)

internal fun formatPipMs(ms: Long): String {
    val minutes = (ms / 60000L)
    val seconds = (ms % 60000L) / 1000L
    val tenths = (ms % 1000L) / 100L
    return "%02d:%02d.%d".format(minutes, seconds, tenths)
}
