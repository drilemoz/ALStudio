package alsistemas.alstudio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

internal data class ViewerImage(val bitmap: Bitmap, val width: Int, val height: Int)

private sealed interface ViewerLoad {
    data object Loading : ViewerLoad
    data class Ready(val image: ViewerImage) : ViewerLoad
    data object Failed : ViewerLoad
}

/** Read-only, bounded preview. The stored file is never re-encoded or modified. */
internal object ViewerImageReader {
    fun read(context: Context, uri: Uri): ViewerImage {
        if (Build.VERSION.SDK_INT >= 28) return modern(context, uri)
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        val width = options.outWidth
        val height = options.outHeight
        options.inSampleSize = ImageViewerPolicy.sampleSize(width, height)
        options.inJustDecodeBounds = false
        options.inPreferredConfig = Bitmap.Config.ARGB_8888
        val bitmap = requireNotNull(context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        })
        return ViewerImage(bitmap, width, height)
    }

    @RequiresApi(28)
    private fun modern(context: Context, uri: Uri): ViewerImage {
        val source = if (uri.scheme == "file") ImageDecoder.createSource(File(requireNotNull(uri.path)))
            else ImageDecoder.createSource(context.contentResolver, uri)
        var width = 0
        var height = 0
        // ImageDecoder handles the orientation metadata on supported Android versions.
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            width = info.size.width
            height = info.size.height
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSampleSize(ImageViewerPolicy.sampleSize(width, height))
        }
        return ViewerImage(bitmap, width, height)
    }
}

@Composable
internal fun ImageViewerDialog(uri: Uri, savedFrame: Boolean = false, onClose: () -> Unit) {
    val context = LocalContext.current
    var retry by remember(uri) { mutableIntStateOf(0) }
    val load by produceState<ViewerLoad>(ViewerLoad.Loading, uri, retry) {
        value = ViewerLoad.Loading
        value = try {
            ViewerLoad.Ready(withContext(Dispatchers.IO) { ViewerImageReader.read(context, uri) })
        } catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) { ViewerLoad.Failed }
        catch (_: OutOfMemoryError) { ViewerLoad.Failed }
    }
    val name by produceState("Imagem", uri) {
        value = withContext(Dispatchers.IO) {
            if (uri.scheme == "file") uri.lastPathSegment ?: "Imagem"
            else runCatching { mediaName(context, uri) }.getOrDefault("Imagem")
        }
    }
    var maximized by remember(uri) { mutableStateOf(false) }
    var windowOffset by remember(uri) { mutableStateOf(Offset.Zero) }
    var zoom by remember(uri) { mutableFloatStateOf(1f) }
    var pan by remember(uri) { mutableStateOf(Offset.Zero) }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding(), contentAlignment = Alignment.Center) {
            val density = LocalDensity.current
            val windowWidth = if (maximized) maxWidth else minOf(maxWidth * .86f, 520.dp)
            val windowHeight = if (maximized) maxHeight else minOf(maxHeight * .77f, 660.dp)
            val availableW = with(density) { maxWidth.toPx() }
            val availableH = with(density) { maxHeight.toPx() }
            val windowW = with(density) { windowWidth.toPx() }
            val windowH = with(density) { windowHeight.toPx() }
            fun bounded(offset: Offset): Offset = Offset(
                ImageViewerPolicy.clampOffset(offset.x, availableW, windowW),
                ImageViewerPolicy.clampOffset(offset.y, availableH, windowH))
            Surface(modifier = Modifier.offset {
                val actual = if (maximized) Offset.Zero else bounded(windowOffset)
                IntOffset(actual.x.roundToInt(), actual.y.roundToInt())
            }.size(windowWidth, windowHeight), shape = ALStudioShapes.card,
                color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(start = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f).heightIn(min = 48.dp)
                            .pointerInput(maximized, availableW, availableH, windowW, windowH) {
                                if (!maximized) detectDragGestures { change, drag ->
                                    change.consume()
                                    windowOffset = bounded(windowOffset + drag)
                                }
                            }, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Image, null, tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(21.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (savedFrame) "Quadro salvo" else name, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                        }
                        IconButton(onClick = { maximized = !maximized }) {
                            Icon(if (maximized) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                if (maximized) "Restaurar janela" else "Maximizar janela")
                        }
                        IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Fechar visualizador") }
                    }
                    HorizontalDivider()
                    BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).clipToBounds()
                        .background(Color(0xFF111318)), contentAlignment = Alignment.Center) {
                        when (val state = load) {
                            ViewerLoad.Loading -> CircularProgressIndicator()
                            ViewerLoad.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(12.dp)) {
                                Text(if (savedFrame) "O quadro foi salvo, mas a prévia não abriu."
                                    else "Não foi possível abrir esta imagem.", color = Color.White)
                                TextButton(onClick = { retry++ }) { Text("Tentar novamente") }
                            }
                            is ViewerLoad.Ready -> {
                                val bitmap = state.image.bitmap
                                val image = remember(bitmap) { bitmap.asImageBitmap() }
                                val viewW = with(density) { maxWidth.toPx() }
                                val viewH = with(density) { maxHeight.toPx() }
                                val fit = minOf(viewW / bitmap.width, viewH / bitmap.height)
                                val fittedW = bitmap.width * fit
                                val fittedH = bitmap.height * fit
                                fun boundPan(value: Offset, scale: Float) = Offset(
                                    ImageViewerPolicy.clampImagePan(value.x, viewW, fittedW * scale),
                                    ImageViewerPolicy.clampImagePan(value.y, viewH, fittedH * scale))
                                Box(Modifier.fillMaxSize().pointerInput(bitmap, viewW, viewH) {
                                    detectTransformGestures { centroid, motion, factor, _ ->
                                        val next = ImageViewerPolicy.zoom(zoom * factor)
                                        val ratio = next / zoom
                                        val relative = centroid - Offset(viewW / 2f, viewH / 2f)
                                        pan = boundPan(pan * ratio + relative * (1f - ratio) + motion, next)
                                        zoom = next
                                    }
                                }, contentAlignment = Alignment.Center) {
                                    Image(image, contentDescription = "Imagem visualizada",
                                        modifier = Modifier.fillMaxSize().graphicsLayer {
                                            val offset = boundPan(pan, zoom)
                                            scaleX = zoom; scaleY = zoom
                                            translationX = offset.x; translationY = offset.y
                                        }, contentScale = ContentScale.Fit)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(start = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 7.dp)) {
                            val data = (load as? ViewerLoad.Ready)?.image
                            Text(if (savedFrame) "PNG salvo" else "Somente visualização",
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            if (data != null) Text("${data.width} × ${data.height} px",
                                style = MaterialTheme.typography.labelSmall)
                            if (savedFrame) Text(MediaOutputFolders.imageLabel, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { zoom = 1f; pan = Offset.Zero },
                            enabled = load is ViewerLoad.Ready) {
                            Icon(Icons.Default.CenterFocusStrong, "Ajustar imagem à janela")
                        }
                    }
                }
            }
        }
    }
}
