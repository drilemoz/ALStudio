package alsistemas.alstudio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.BorderStroke
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val THUMB_PX = 480
private const val STILL_MS = 600

/** Android 8.0 só entrega o quadro no tamanho original: reduz e libera o grande. */
private fun shrinkFrame(frame: Bitmap): Bitmap {
    val scale = THUMB_PX.toFloat() / maxOf(frame.width, frame.height)
    if (scale >= 1f) return frame
    return Bitmap.createScaledBitmap(frame, maxOf(1, (frame.width * scale).toInt()),
        maxOf(1, (frame.height * scale).toInt()), true).also { frame.recycle() }
}

/** Um quadro reduzido do clipe; null quando a mídia não pode ser lida. */
private fun transitionFrame(context: Context, clip: Clip, atMs: Long): Bitmap? = runCatching {
    val uri = Uri.parse(clip.uri)
    if (clip.isImage) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > THUMB_PX * 2) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    } else {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            if (Build.VERSION.SDK_INT >= 27) retriever.getScaledFrameAtTime(atMs * 1000L,
                MediaMetadataRetriever.OPTION_CLOSEST, THUMB_PX, THUMB_PX)
            else retriever.getFrameAtTime(atMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST)
                ?.let(::shrinkFrame)
        } finally { retriever.release() }
    }
}.getOrNull()

/** Último quadro do clipe que sai e primeiro do que entra, lidos uma vez por junção. */
@Composable
internal fun rememberTransitionFrames(from: Clip, to: Clip): Pair<Bitmap?, Bitmap?> {
    val context = LocalContext.current
    var frames by remember(from, to) { mutableStateOf<Pair<Bitmap?, Bitmap?>>(null to null) }
    LaunchedEffect(from, to) {
        frames = withContext(Dispatchers.IO) {
            transitionFrame(context, from, maxOf(from.startMs, from.endMs - 1L)) to
                transitionFrame(context, to, to.startMs)
        }
    }
    return frames
}

@Composable
internal fun TransitionThumbnail(bitmap: Bitmap?, modifier: Modifier = Modifier) {
    Box(modifier.background(Color.Black)) {
        bitmap?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
    }
}

/** Animação ilustrativa com quadros parados. Usa os mesmos cálculos de movimento e
 * intensidade da exportação, sem renderizar vídeo. */
@Composable
internal fun TransitionAnimation(frames: Pair<Bitmap?, Bitmap?>, from: Clip, to: Clip, kind: String,
    durationMs: Long, aspect: Float,
    modifier: Modifier = Modifier.fillMaxWidth().height(220.dp), showLoading: Boolean = true) {
    val join = JunctionTransitionPlan.boundary(from, to, from.durationMs, kind, durationMs)
    val blackMs = if (kind == TransitionEffects.BLACK) EditFeatures.transitionMs(
        ClipTransition(from.id, to.id, kind, durationMs.coerceIn(250L, 1000L)), from.durationMs, to.durationMs) else 0L
    val effectMs = (join?.durationMs ?: (blackMs * 2L)).toInt()
    val total = STILL_MS * 2 + effectMs
    val time by key(total) {
        rememberInfiniteTransition(label = "transition").animateFloat(0f, total.toFloat(),
            infiniteRepeatable(tween(total, easing = LinearEasing)), label = "time")
    }
    BoxWithConstraints(modifier.background(Color.Black),
        contentAlignment = Alignment.Center) {
        val ratio = aspect.coerceIn(.3f, 3f)
        val width = minOf(maxWidth, maxHeight * ratio)
        Box(Modifier.size(width, width / ratio).clipToBounds()) {
            // Posição relativa ao corte, em milissegundos.
            val fromCut = time - total / 2f
            val before = fromCut < 0f
            val main = if (before) frames.first else frames.second
            val support = if (before) frames.second else frames.first
            val placement = join?.let {
                JunctionTransitionPlan.placement(listOf(it), ((it.cutMs + fromCut) * 1000f).toLong())
            } ?: JunctionTransitionPlan.Placement()
            if (placement.supportVisible) TransitionThumbnail(support, Modifier.fillMaxSize()
                .graphicsLayer {
                    translationX = placement.supportX / 2f * size.width
                    scaleX = placement.supportScale
                    scaleY = placement.supportScale
                })
            TransitionThumbnail(main, Modifier.fillMaxSize().graphicsLayer {
                alpha = placement.mainAlpha
                translationX = placement.mainX / 2f * size.width
                scaleX = placement.mainScale
                scaleY = placement.mainScale
            })
            if (blackMs > 0L) {
                val shade = TransitionEffects.intensity(kind,
                    (1f - kotlin.math.abs(fromCut) / blackMs).coerceIn(0f, 1f))
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = shade.coerceIn(0f, 1f))))
            }
        }
        if (showLoading && frames.first == null && frames.second == null)
            Text("Carregando as cenas…", color = Color.White, style = MaterialTheme.typography.bodySmall)
    }
}

/** Card de um efeito: miniatura animada e nome, com destaque no escolhido. */
@Composable
internal fun TransitionEffectCard(label: String, selected: Boolean, onSelect: () -> Unit,
    preview: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.secondaryContainer else colors.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
        modifier = Modifier.width(112.dp).clip(RoundedCornerShape(14.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)) {
        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(10.dp))) { preview() }
            Box(Modifier.fillMaxWidth().heightIn(min = 40.dp), contentAlignment = Alignment.Center) {
                Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center,
                    color = if (selected) colors.onSecondaryContainer else colors.onSurface, maxLines = 2)
            }
        }
    }
}
