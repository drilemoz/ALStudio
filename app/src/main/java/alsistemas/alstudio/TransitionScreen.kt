package alsistemas.alstudio

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Aproxima a tintura das transições na prévia do ExoPlayer.
 * O painel de transição mostra uma animação com quadros parados;
 * a renderização em vídeo usa Media3 no MP4 exportado.
 */
@Composable
internal fun TransitionPreviewTint(incoming: ClipTransition?, incomingMs: Long,
    outgoing: ClipTransition?, outgoingMs: Long, localMs: Long, clipDurationMs: Long) {
    val incomingKind=incoming?.kind ?: TransitionEffects.CUT
    val outgoingKind=outgoing?.kind ?: TransitionEffects.CUT
    val at = localMs.coerceIn(0L,clipDurationMs.coerceAtLeast(0L))
    val inStrength = if (incomingMs > 0L) TransitionEffects.intensity(incomingKind,
        ((incomingMs - at).toFloat() / incomingMs).coerceIn(0f,1f)) else 0f
    val outStrength = if (outgoingMs > 0L) TransitionEffects.intensity(outgoingKind,
        ((at - (clipDurationMs - outgoingMs)).toFloat() / outgoingMs).coerceIn(0f,1f)) else 0f
    val kind = if (inStrength >= outStrength) incomingKind else outgoingKind
    val strength = maxOf(inStrength,outStrength)
    val tint = when (kind) {
        TransitionEffects.BLACK,TransitionEffects.FLASH_BLACK -> Color.Black
        TransitionEffects.WHITE,TransitionEffects.FLASH_WHITE -> Color.White
        TransitionEffects.BLUE -> Color(0xFF1448F2)
        TransitionEffects.GOLD -> Color(0xFFFFAD2E)
        else -> null
    }
    if (tint != null && strength > .001f)
        Box(Modifier.fillMaxSize().background(tint.copy(alpha=strength)))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransitionScreen(p: VideoProject, back: () -> Unit, update: (VideoProject) -> Boolean,
    initialBoundary: Int = 0) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = back, sheetState = sheet) {
        if (p.clips.size < 2) {
            Text("Adicione dois clipes para editar a passagem entre eles.",
                Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp))
        } else {
            val context = androidx.compose.ui.platform.LocalContext.current
            var boundary by remember(p.id, initialBoundary) {
                mutableIntStateOf(TransitionBoundaryPolicy.clamp(initialBoundary, p.clips.size))
            }
            val safeBoundary = TransitionBoundaryPolicy.clamp(boundary, p.clips.size)
            val from = p.clips[safeBoundary]
            val to = p.clips[safeBoundary + 1]
            val stored = EditFeatures.boundary(p, safeBoundary)
            var kind by remember(p.id, from.id, to.id) {
                mutableStateOf(stored?.kind?.takeIf(TransitionEffects::supported) ?: TransitionEffects.CUT)
            }
            var durationMs by remember(p.id, from.id, to.id) {
                mutableLongStateOf(stored?.durationMs ?: 300L)
            }
            var keepMotion by remember(p.id, from.id, to.id) { mutableStateOf(stored?.keepMotion == true) }
            var applyAll by remember { mutableStateOf(false) }
            var onlyUnconfigured by remember { mutableStateOf(false) }
            var saveFailed by remember { mutableStateOf(false) }
            val first = p.clips.first()
            val aspect by produceState<Float?>(null, first.uri, first.isImage) {
                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    mediaAspect(context, first.uri, first.isImage)
                }
            }
            val modern = JunctionTransitionPlan.contains(kind)
            val selectable = modern || kind == TransitionEffects.CUT || kind == TransitionEffects.BLACK
            val useAll = applyAll && selectable
            val join = JunctionTransitionPlan.boundary(from, to, from.durationMs, kind, durationMs)
            val useUnconfigured = useAll && onlyUnconfigured && kind != TransitionEffects.CUT
            val unconfiguredCount = remember(p.clips, p.transitions, kind, durationMs, useUnconfigured) {
                if (useUnconfigured) TransitionBatch.unconfiguredBoundaries(p, kind, durationMs).size else 0
            }
            val allValid = !modern || !useAll || useUnconfigured || p.clips.zipWithNext().all { (a, b) ->
                JunctionTransitionPlan.boundary(a, b, a.durationMs, kind, durationMs) != null
            }
            val valid = if (useUnconfigured) unconfiguredCount > 0 else (!modern || join != null) && allValid
            Column(Modifier.fillMaxWidth().heightIn(max = 680.dp).padding(horizontal = 16.dp)) {
                Text("Transição", style = MaterialTheme.typography.titleLarge)
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val frames = rememberTransitionFrames(from, to)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        IconButton(onClick = { boundary = safeBoundary - 1 }, enabled = safeBoundary > 0) {
                            Icon(Icons.Default.ChevronLeft, "Junção anterior")
                        }
                        TransitionThumbnail(frames.first, Modifier.size(56.dp))
                        Text("Junção ${safeBoundary + 1} de ${p.clips.lastIndex}",
                            style = MaterialTheme.typography.labelLarge)
                        TransitionThumbnail(frames.second, Modifier.size(56.dp))
                        IconButton(onClick = { boundary = safeBoundary + 1 }, enabled = safeBoundary < p.clips.lastIndex - 1) {
                            Icon(Icons.Default.ChevronRight, "Próxima junção")
                        }
                    }
                    val previewAspect = aspect
                    if (modern && join == null) {
                        LaunchedEffect(safeBoundary, kind, durationMs) {
                            DiagnosticRecorder.transitionStage(true, EditorDiagnosticPolicy.TransitionStage.PLAN_FAILED,
                                TransitionDiagnosticContext(safeBoundary, kind))
                        }
                        Text("Os clipes são curtos demais para esta transição.",
                            color = MaterialTheme.colorScheme.error)
                    } else if (selectable && previewAspect != null) {
                        TransitionAnimation(frames, from, to, kind, durationMs, previewAspect)
                    }
                    val push = if (kind == JunctionTransitionPlan.PUSH_RIGHT ||
                        kind != JunctionTransitionPlan.PUSH_LEFT && stored?.kind == JunctionTransitionPlan.PUSH_RIGHT)
                        JunctionTransitionPlan.PUSH_RIGHT else JunctionTransitionPlan.PUSH_LEFT
                    val cards = listOf(
                        Triple("Corte direto", TransitionEffects.CUT, 300L),
                        Triple("Dissolver", JunctionTransitionPlan.DISSOLVE, 300L),
                        Triple("Dissolver com zoom", JunctionTransitionPlan.ZOOM_DISSOLVE, 500L),
                        Triple("Empurrão lateral", push, 250L),
                        Triple("Fade preto", TransitionEffects.BLACK, 400L))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        cards.forEach { (label, cardKind, defaultMs) ->
                            val selected = kind == cardKind
                            val cardMs = if (selected) durationMs
                                else stored?.takeIf { it.kind == cardKind }?.durationMs ?: defaultMs
                            TransitionEffectCard(label, selected, {
                                if (!selected) { kind = cardKind; durationMs = cardMs }
                            }) {
                                TransitionAnimation(frames, from, to, cardKind, cardMs, aspect ?: 1f,
                                    Modifier.fillMaxSize(), showLoading = false)
                            }
                        }
                    }
                    if (!selectable) Text("Efeito antigo mantido nesta junção até você escolher outro.",
                        style = MaterialTheme.typography.bodySmall)
                    if (kind == JunctionTransitionPlan.PUSH_LEFT || kind == JunctionTransitionPlan.PUSH_RIGHT) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(kind == JunctionTransitionPlan.PUSH_LEFT,
                                { kind = JunctionTransitionPlan.PUSH_LEFT }, label = { Text("Para esquerda") })
                            FilterChip(kind == JunctionTransitionPlan.PUSH_RIGHT,
                                { kind = JunctionTransitionPlan.PUSH_RIGHT }, label = { Text("Para direita") })
                        }
                    }
                    if (selectable && kind != TransitionEffects.CUT) {
                        val effective = join?.durationMs ?: if (!modern)
                            2L * EditFeatures.transitionMs(ClipTransition(from.id, to.id, kind,
                                durationMs.coerceIn(250L, 1000L)), from.durationMs, to.durationMs)
                        else 0L
                        Text("Duração · $effective ms", style = MaterialTheme.typography.labelLarge)
                        val range = if (modern) 120f..1000f else 250f..1000f
                        var slidingMs by remember(kind, durationMs) { mutableFloatStateOf(durationMs.toFloat()) }
                        Slider(value = slidingMs.coerceIn(range.start, range.endInclusive), valueRange = range,
                            onValueChange = { slidingMs = it }, onValueChangeFinished = {
                                durationMs = ((slidingMs.toLong() + 5L) / 10L) * 10L
                            })
                    }
                    if (JunctionTransitionPlan.contains(kind)) {
                        val spare = join?.hasSpareFootage == true
                        // Em todas as junções a escolha vale onde houver sobra.
                        val canChoose = spare || useAll
                        Row(Modifier.fillMaxWidth().toggleable(keepMotion, enabled = canChoose,
                            role = Role.Switch) { keepMotion = it }, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Manter movimento na transição")
                                Text(if (canChoose) "Usa um pedacinho do que foi cortado."
                                    else "Não há sobra de vídeo nesta junção.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = keepMotion && canChoose, onCheckedChange = null, enabled = canChoose)
                        }
                    }
                }
                if (selectable) {
                    Row(Modifier.fillMaxWidth().toggleable(applyAll, role = Role.Checkbox) { applyAll = it },
                        verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(applyAll, null, Modifier.padding(12.dp))
                        Text("Usar em todas as junções")
                    }
                    if (useAll && kind != TransitionEffects.CUT) Row(Modifier.fillMaxWidth()
                        .toggleable(onlyUnconfigured, role = Role.Checkbox) { onlyUnconfigured = it },
                        verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(onlyUnconfigured, null, Modifier.padding(12.dp))
                        Text(if (useUnconfigured) "Só nas junções sem efeito ($unconfiguredCount)"
                            else "Só nas junções sem efeito")
                    }
                }
                if (!allValid) Text("Há junções curtas demais. Aplique somente nesta junção.",
                    color = MaterialTheme.colorScheme.error)
                if (saveFailed) Text("Não foi possível salvar. Tente novamente.",
                    color = MaterialTheme.colorScheme.error)
                Button(onClick = {
                    val amended = if (!selectable) p
                        else if (useUnconfigured) TransitionBatch.applyUnconfigured(p, kind, durationMs, keepMotion)
                        else TransitionBatch.apply(p, safeBoundary, kind, durationMs, useAll, keepMotion)
                    if (amended == p || update(amended)) back() else saveFailed = true
                }, enabled = valid, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Icon(Icons.Default.Check, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (useUnconfigured) "Aplicar a $unconfiguredCount junções"
                        else if (useAll) "Aplicar a todas as junções" else "Aplicar nesta junção")
                }
            }
        }
    }
}
