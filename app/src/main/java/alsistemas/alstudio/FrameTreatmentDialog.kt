package alsistemas.alstudio

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private data class FilterPreview(val treatment: FrameTreatment, val bitmap: Bitmap)

private fun FrameFilter.shortName(): String = when (this) {
    FrameFilter.ORIGINAL -> "Original"
    FrameFilter.AUTO -> "Automático"
    FrameFilter.DENOISE -> "Reduzir ruído"
    FrameFilter.SHARPEN -> "Nitidez"
    FrameFilter.SMOOTH -> "Suavizar"
    FrameFilter.CONTRAST -> "Contraste"
    FrameFilter.COLOR -> "Cores"
}

private fun FrameFilter.description(): String = when (this) {
    FrameFilter.ORIGINAL -> "Mantém a imagem como foi capturada."
    FrameFilter.AUTO -> "Equilibra ruído, detalhes e contraste."
    FrameFilter.DENOISE -> "Reduz granulação de áreas parecidas."
    FrameFilter.SHARPEN -> "Realça bordas e detalhes existentes."
    FrameFilter.SMOOTH -> "Suaviza pequenas irregularidades."
    FrameFilter.CONTRAST -> "Aumenta a diferença entre claros e escuros."
    FrameFilter.COLOR -> "Intensifica a saturação das cores."
}

@Composable
internal fun FrameTreatmentDialog(captureMs: Long, session: FramePreviewSession,
    loadPreview: suspend (FrameCaptureMode) -> FramePreviewData,
    onDismiss: () -> Unit, onSave: (FrameTreatment, FramePreviewData?, FrameCaptureMode) -> Unit) {
    var captureMode by remember(session) { mutableStateOf(FrameCaptureMode.CLEAN) }
    var modeMenu by remember(session) { mutableStateOf(false) }
    var treatmentExpanded by remember(session) { mutableStateOf(false) }
    var filter by remember(session) { mutableStateOf(FrameFilter.ORIGINAL) }
    var strength by remember(session) { mutableFloatStateOf(35f) }
    var showOriginal by remember(session) { mutableStateOf(false) }
    var retry by remember(session) { mutableIntStateOf(0) }
    var loading by remember(session) { mutableStateOf(true) }
    var preview by remember(session) { mutableStateOf<FramePreviewData?>(null) }
    var failure by remember(session) { mutableStateOf<String?>(null) }
    var processed by remember(session) { mutableStateOf<FilterPreview?>(null) }
    var filterError by remember(session) { mutableStateOf<FrameTreatment?>(null) }
    val currentTreatment = FrameTreatment(filter, strength.roundToInt())
    val originalTreatment = filter == FrameFilter.ORIGINAL || currentTreatment.strength == 0

    LaunchedEffect(session, retry, captureMode) {
        loading = true
        preview = null
        failure = null
        try {
            preview = loadPreview(captureMode)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            DiagnosticRecorder.exception("frame_preview", error)
            failure = (error as? FrameCaptureFailure)?.kind?.detail
                ?: "Não foi possível preparar a prévia deste quadro."
        } finally {
            loading = false
        }
    }
    // Uma prévia pequena é suficiente para comparar. O PNG completo usa o mesmo filtro
    // com resolução original; o kernel é cancelado entre linhas ao mudar a intensidade.
    LaunchedEffect(preview, currentTreatment) {
        processed = null
        filterError = null
        val base = preview?.bitmap ?: return@LaunchedEffect
        if (originalTreatment) return@LaunchedEffect
        delay(120L)
        try {
            val bitmap = withContext(Dispatchers.Default) {
                val jobContext = currentCoroutineContext()
                FrameEnhancement.apply(base, currentTreatment) { jobContext.ensureActive() }
            }
            processed = FilterPreview(currentTreatment, bitmap)
        } catch (error: CancellationException) {
            throw error
        } catch (error: OutOfMemoryError) {
            filterError = currentTreatment
        } catch (error: Exception) {
            DiagnosticRecorder.exception("frame_filter_preview", error)
            filterError = currentTreatment
        }
    }
    val filtered = processed?.takeIf { it.treatment == currentTreatment }?.bitmap
    val waitingForFilter = preview != null && !originalTreatment &&
        filtered == null && filterError != currentTreatment
    val visibleBitmap = if (showOriginal || originalTreatment) preview?.bitmap
        else filtered ?: preview?.bitmap
    val previewLabel = when {
        loading -> "Preparando"
        preview == null -> "Sem prévia"
        showOriginal || originalTreatment -> "Original"
        waitingForFilter || filtered == null -> "Original"
        else -> "Com filtro"
    }
    Dialog(onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxSize().systemBarsPadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
                    .heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Cancelar captura") }
                    Column(Modifier.weight(1f).padding(start = 6.dp)) {
                        Text("Salvar quadro", style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold)
                        Text(formatPipMs(captureMs), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("PNG", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 10.dp))
                }
                HorizontalDivider()
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp)) {
                    OutlinedButton(onClick = { modeMenu = true }, enabled = !loading,
                        modifier = Modifier.fillMaxWidth()) {
                        Text(captureMode.label, Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, "Modo de captura")
                    }
                    DropdownMenu(expanded = modeMenu, onDismissRequest = { modeMenu = false }) {
                        FrameCaptureMode.entries.forEach { mode ->
                            DropdownMenuItem(text = {
                                Column {
                                    Text(mode.label)
                                    Text(mode.detail, style = MaterialTheme.typography.bodySmall)
                                }
                            }, onClick = {
                                modeMenu = false
                                if (mode != captureMode) {
                                    loading = true
                                    preview = null
                                    processed = null
                                    filterError = null
                                    captureMode = mode
                                }
                            }, leadingIcon = {
                                if (mode == captureMode) Icon(Icons.Default.Check, null)
                            })
                        }
                    }
                }
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val compactHeight = maxHeight < 540.dp || LocalDensity.current.fontScale > 1.2f
                    val previewHeight = if (treatmentExpanded) (maxHeight * .40f).coerceIn(120.dp, 300.dp)
                    else (maxHeight * (if (originalTreatment) .70f else .58f)).coerceIn(120.dp, 500.dp)
                    val outerScroll = rememberScrollState()
                    val controlsScroll = rememberScrollState()
                    LaunchedEffect(filter) { if (!compactHeight) controlsScroll.scrollTo(0) }
                    Column(Modifier.fillMaxSize()
                        .then(if (compactHeight || !treatmentExpanded) Modifier.verticalScroll(outerScroll) else Modifier)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.fillMaxWidth().height(previewHeight)
                            .clip(ALStudioShapes.card).background(Color(0xFF111318)),
                            contentAlignment = Alignment.Center) {
                            val image = visibleBitmap
                            if (image != null) {
                                Image(remember(image) { image.asImageBitmap() },
                                    contentDescription = "Prévia do quadro: $previewLabel",
                                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                                Surface(color = Color(0xCC111318), shape = ALStudioShapes.chip,
                                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)) {
                                    Text(previewLabel, color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            } else if (loading) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                                    Text("Preparando o quadro…", color = Color.White,
                                        textAlign = TextAlign.Center)
                                }
                            } else {
                                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Image, null, tint = Color.White,
                                        modifier = Modifier.size(34.dp))
                                    Text(failure ?: "Prévia indisponível.", color = Color.White,
                                        textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
                                    TextButton(onClick = { loading = true; retry++ }) {
                                        Text("Tentar novamente", color = Color.White)
                                    }
                                }
                            }
                            if (waitingForFilter && !showOriginal) {
                                Surface(color = Color(0xDD111318), shape = ALStudioShapes.chip,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp)) {
                                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(color = Color.White,
                                            modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Text("Aplicando filtro…", color = Color.White,
                                            style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        if (!originalTreatment) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = showOriginal || originalTreatment,
                                onClick = { showOriginal = true }, enabled = preview != null,
                                label = { Text("Antes") }, modifier = Modifier.weight(1f))
                            FilterChip(selected = !showOriginal && !originalTreatment && filtered != null,
                                onClick = { showOriginal = false }, enabled = filtered != null,
                                label = { Text("Depois") }, modifier = Modifier.weight(1f))
                        }
                        preview?.let { data ->
                            Text("${data.width} × ${data.height} px · PNG na resolução da captura",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        // O tratamento é opcional; fechado, deixa mais espaço ao quadro.
                        OutlinedButton(onClick = { treatmentExpanded = !treatmentExpanded },
                            modifier = Modifier.fillMaxWidth(), shape = ALStudioShapes.button) {
                            Text("Tratamento · ${filter.shortName()}", modifier = Modifier.weight(1f))
                            Icon(if (treatmentExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                if (treatmentExpanded) "Recolher tratamento" else "Expandir tratamento")
                        }
                        if (treatmentExpanded) Column(Modifier.fillMaxWidth().then(if (compactHeight) Modifier
                            else Modifier.weight(1f).verticalScroll(controlsScroll)),
                            verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { filter = FrameFilter.ORIGINAL; strength = 35f; showOriginal = true },
                                enabled = filter != FrameFilter.ORIGINAL || strength != 35f) { Text("Restaurar") }
                            Text("${filter.shortName()} · ${filter.description()}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (filter != FrameFilter.ORIGINAL) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Intensidade", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                                    Text("${strength.roundToInt()}%", color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.titleSmall)
                                }
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { strength = (strength - 5f).coerceAtLeast(0f); showOriginal = false },
                                        enabled = strength > 0f, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("−5%") }
                                    Slider(value = strength, onValueChange = { strength = it; showOriginal = false },
                                        valueRange = 0f..100f, modifier = Modifier.weight(1f))
                                    OutlinedButton(onClick = { strength = (strength + 5f).coerceAtMost(100f); showOriginal = false },
                                        enabled = strength < 100f, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("+5%") }
                                }
                                if (filterError == currentTreatment)
                                    Text("Prévia do filtro indisponível. Você ainda pode tentar salvar.",
                                        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                Text("Prévia reduzida; o efeito pode variar em resolução completa. Filtros não recriam detalhes ausentes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            // Dois botões por linha deixam os filtros legíveis sem uma lista longa de rádios.
                            FrameFilter.entries.chunked(2).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { item ->
                                        FilterChip(selected = filter == item, onClick = {
                                            filter = item
                                            showOriginal = item == FrameFilter.ORIGINAL
                                        }, modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                                            label = { Text(item.shortName()) },
                                            leadingIcon = if (filter == item) {
                                                { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                                            } else null)
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                HorizontalDivider()
                Surface(tonalElevation = 2.dp) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Destino · " + MediaOutputFolders.imageLabel, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (showOriginal && !originalTreatment)
                            Text("Comparação Antes: o PNG será salvo com o filtro selecionado.",
                                style = MaterialTheme.typography.bodySmall)
                        Text("O vídeo original não será alterado.", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                shape = ALStudioShapes.button) { Text("Cancelar") }
                            Button(onClick = { onSave(currentTreatment, preview, captureMode) },
                                enabled = !loading && !waitingForFilter,
                                modifier = Modifier.weight(1.6f).heightIn(min = 52.dp),
                                shape = ALStudioShapes.button) {
                                Icon(Icons.Default.SaveAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (preview == null) "Tentar salvar PNG" else "Salvar PNG")
                            }
                        }
                    }
                }
            }
        }
    }
}
