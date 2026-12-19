package alsistemas.alstudio

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

/** Mapeamento visual sem depender de Compose ou de codec para permitir testes JVM. */
internal object TrimVisualMath {
    fun timeAt(x: Float, width: Float, duration: Long): Long {
        if (width <= 0f || duration <= 0) return 0L
        return (((x / width).coerceIn(0f, 1f).toDouble()) * duration.toDouble()).toLong().coerceIn(0L, duration)
    }
    fun fraction(time: Long, duration: Long): Float =
        if (duration <= 0L) 0f else (time.toDouble() / duration).toFloat().coerceIn(0f, 1f)

    fun timeInClip(x: Float, width: Float, clipStart: Long, clipEnd: Long): Long =
        clipStart + timeAt(x, width, clipEnd - clipStart)

    fun selection(start: Long, end: Long, touched: Long, target: Int,
        minStart: Long, maxEnd: Long): Pair<Long, Long> {
        val minMs = TrimLogic.MIN_SEGMENT_MS
        if (end - start < minMs || start < minStart || end > maxEnd) return start to end
        return when (target) {
            1 -> touched.coerceIn(minStart, end - minMs) to end
            2 -> start to touched.coerceIn(start + minMs, maxEnd)
            else -> start to end
        }
    }
}

/** Uma única régua: tocar ou deslizar procura o quadro, arrastar as alças altera a seleção. */
@Composable
internal fun TrimVisualTimeline(
    uri: String, clipStartMs: Long, clipEndMs: Long,
    cursorMs: Long, rangeStartMs: Long, rangeEndMs: Long,
    handleStartMs: Long, handleEndMs: Long, removing: Boolean, onSeek: (Long) -> Unit,
    onDragBegin: () -> Unit,
    onRangeChange: (Long, Long, Long) -> Unit
) {
    val context = LocalContext.current
    val durationMs = (clipEndMs - clipStartMs).coerceAtLeast(1L)
    var view by remember(uri, clipStartMs, clipEndMs) { mutableStateOf(TrimWindow(clipStartMs, clipEndMs)) }
    val full = TrimWindow(clipStartMs, clipEndMs)
    val wave by produceState<AudioClipWaveform.Inspection?>(null, uri) {
        value = null
        try { value = AudioClipWaveform.inspect(context.applicationContext, Uri.parse(uri), 4096) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { value = null }
    }
    val frames by produceState<List<ImageBitmap?>>(emptyList(), uri, view) {
        value = emptyList()
        val visible = view
        delay(110L)
        value = withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, Uri.parse(uri))
                (0 until 8).map { i ->
                    coroutineContext.ensureActive()
                    runCatching {
                        val frameUs = (visible.startMs + visible.durationMs * (i * 2L + 1L) / 16L) * 1000L
                        val bitmap = if (Build.VERSION.SDK_INT >= 27) {
                            retriever.getScaledFrameAtTime(frameUs,
                                MediaMetadataRetriever.OPTION_CLOSEST, 224, 224)
                        } else retriever.getFrameAtTime(frameUs,
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { original ->
                                val scaled = android.graphics.Bitmap.createScaledBitmap(original, 224, 224, true)
                                if (scaled !== original) original.recycle()
                                scaled
                            }
                        bitmap?.asImageBitmap()
                    }.getOrNull()
                }
            } catch (_: Exception) { List(8) { null } }
            finally { runCatching { retriever.release() } }
        }
    }
    val currentSeek by rememberUpdatedState(onSeek)
    val startDrag by rememberUpdatedState(onDragBegin)
    val currentRange by rememberUpdatedState(onRangeChange)
    val currentBegin by rememberUpdatedState(rangeStartMs)
    val currentEnd by rememberUpdatedState(rangeEndMs)
    val minStart by rememberUpdatedState(handleStartMs)
    val maxEnd by rememberUpdatedState(handleEndMs)
    val handlesEnabled = rangeEndMs - rangeStartMs >= TrimLogic.MIN_SEGMENT_MS
    val currentHandles by rememberUpdatedState(handlesEnabled)
    val density = LocalDensity.current
    val hitPx = with(density) { 28.dp.toPx() }
    val selectionColor = if (removing) Color(0xFFFF805C) else Color(0xFFFFD54F)
    var touching by remember { mutableStateOf(false) }
    LaunchedEffect(cursorMs) {
        if (!touching && cursorMs !in view.startMs..view.endMs) {
            val start = (cursorMs - view.durationMs / 2).coerceIn(clipStartMs, clipEndMs - view.durationMs)
            view = TrimWindow(start, start + view.durationMs)
        }
    }
    val audio = wave?.takeIf { it.peaks.isNotEmpty() }
    val waveHeight = if (audio == null) 0.dp else 34.dp
    BoxWithConstraints(Modifier.fillMaxWidth().height(86.dp + waveHeight)
        .clip(RoundedCornerShape(10.dp)).background(Color(0xFF171B25))) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        Row(Modifier.fillMaxWidth().height(86.dp)) {
            repeat(8) { i ->
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    val frame = frames.getOrNull(i)
                    if (frame != null) Image(frame, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(Icons.Default.Movie, null, tint = Color.Gray)
                }
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val left = view.startMs
            val span = view.durationMs.coerceAtLeast(1L)
            fun px(ms: Long) = ((ms - left).toDouble() / span * size.width).toFloat()
            if (audio != null) {
                val count = (size.width / 3.dp.toPx()).toInt().coerceAtLeast(1)
                val mid = size.height - waveHeight.toPx() / 2
                val peaks = audio.peaks
                for (i in 0 until count) {
                    val first = ((left + span * i / count) * peaks.size / audio.durationMs).toInt()
                    if (first !in peaks.indices) continue
                    val last = ((left + span * (i + 1) / count) * peaks.size / audio.durationMs).toInt()
                    var peak = peaks[first]
                    for (j in first + 1 until minOf(last, peaks.size)) peak = maxOf(peak, peaks[j])
                    val h = maxOf(1f, peak * 15.dp.toPx())
                    val x = (i + .5f) * size.width / count
                    drawLine(Color(0xFF80DAFF), Offset(x, mid-h), Offset(x, mid+h), 2.dp.toPx())
                }
            }
            val a = px(rangeStartMs)
            val b = px(rangeEndMs)
            val x0 = a.coerceIn(0f, size.width)
            val x1 = b.coerceIn(0f, size.width)
            val shade = Color.Black.copy(alpha = .68f)
            if (removing) drawRect(shade, Offset(x0,0f), Size(x1-x0,size.height))
            else {
                drawRect(shade, size = Size(x0,size.height))
                drawRect(shade, Offset(x1,0f), Size(size.width-x1,size.height))
            }
            if (x1 > x0) {
                for (y in listOf(0f, size.height)) drawLine(selectionColor, Offset(x0,y), Offset(x1,y), 5.dp.toPx())
            }
            if (handlesEnabled) for (x in listOf(a,b)) {
                if (x !in 0f..size.width) continue
                val w = 20.dp.toPx()
                val edge = (x-w/2).coerceIn(0f, (size.width-w).coerceAtLeast(0f))
                drawRoundRect(selectionColor, Offset(edge,0f), Size(w,size.height),
                    androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
                drawLine(Color(0xFF382900),Offset(edge+w/2, size.height*.39f),
                    Offset(edge+w/2,size.height*.61f), 2.dp.toPx())
            }
            val cursorX = px(cursorMs)
            drawLine(Color.Black.copy(alpha=.65f),Offset(cursorX,0f),Offset(cursorX,size.height),4.dp.toPx())
            drawLine(Color.White,Offset(cursorX,0f),Offset(cursorX,size.height),2.dp.toPx())
        }
        Box(Modifier.fillMaxSize().semantics {
            contentDescription = "Arraste as alças para cortar. Use dois dedos para ampliar ou deslocar a linha do tempo."
        }.pointerInput(uri, clipStartMs, clipEndMs, removing) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                touching = true
                try {
                    val initial = view
                    val startX = (currentBegin-initial.startMs).toFloat()/initial.durationMs*widthPx
                    val endX = (currentEnd-initial.startMs).toFloat()/initial.durationMs*widthPx
                    val x = down.position.x
                    val target = when {
                        !currentHandles -> 0
                        startX in 0f..widthPx && abs(x-startX) <= hitPx && abs(x-startX) <= abs(x-endX) -> 1
                        endX in 0f..widthPx && abs(x-endX) <= hitPx -> 2
                        else -> 0
                    }
                    var multi = false
                    var drag = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val fingers = event.changes.filter { it.pressed }
                        if (fingers.size >= 2) {
                            multi = true
                            val center = event.calculateCentroid(false)
                            if (center != Offset.Unspecified) {
                                val scale = event.calculateZoom().takeIf { it.isFinite() && it > 0f } ?: 1f
                                val span = (view.durationMs / scale).toLong().coerceIn(
                                    minOf(durationMs, maxOf(durationMs/16, 500L)), durationMs)
                                val anchor = view.startMs + (center.x/widthPx * view.durationMs).toLong()
                                val left = (anchor - ((center.x + event.calculatePan().x)/widthPx * span).toLong())
                                    .coerceIn(clipStartMs, clipEndMs-span)
                                view = TrimWindow(left, left+span)
                            }
                            event.changes.forEach { it.consume() }
                            continue
                        }
                        if (multi) { if (fingers.isEmpty()) break else continue }
                        val change = event.changes.first()
                        if (change.isConsumed) break
                        val delta = change.position - down.position
                        if (!drag && abs(delta.y) > viewConfiguration.touchSlop && abs(delta.y) > abs(delta.x)) break
                        if (!drag && abs(delta.x) > viewConfiguration.touchSlop) {
                            drag = true
                            if (target != 0) startDrag()
                        }
                        if (drag || !change.pressed) {
                            change.consume()
                            val touched = TrimVisualMath.timeInClip(change.position.x, widthPx, initial.startMs, initial.endMs)
                            if (!drag || target == 0) currentSeek(touched)
                            else {
                                val (begin,end) = TrimVisualMath.selection(currentBegin,currentEnd,touched,target,minStart,maxEnd)
                                currentRange(begin,end,if (target == 1) begin else end)
                            }
                        }
                        if (!change.pressed) break
                    }
                } finally { touching = false }
            }
        })
    }
    if (view != full) TextButton(onClick = { view = full }, modifier = Modifier.fillMaxWidth()) {
        Text("Ver tudo · ${trimClock(view.startMs-clipStartMs)} – ${trimClock(view.endMs-clipStartMs)}")
    }
}
