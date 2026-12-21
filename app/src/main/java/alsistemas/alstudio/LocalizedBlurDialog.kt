package alsistemas.alstudio

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
internal fun LocalizedBlurDialog(clip: Clip, sourceMs: Long, canApplyAll: Boolean,
    onDismiss: () -> Unit, onApply: (LocalizedBlur?, Boolean) -> Boolean) {
    val context = LocalContext.current
    var area by remember(clip.id) { mutableStateOf(clip.localizedBlur?.safe()) }
    var strength by remember(clip.id) { mutableFloatStateOf(area?.strength ?: .6f) }
    var all by remember(clip.id) { mutableStateOf(false) }
    var after by remember(clip.id) { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var failedSave by remember { mutableStateOf(false) }
    var start by remember { mutableStateOf<Offset?>(null) }
    var end by remember { mutableStateOf<Offset?>(null) }
    val latestStrength by rememberUpdatedState(strength)
    val safe = area?.copy(strength=strength)?.safe()
    val frame by produceState<Bitmap?>(null,clip.uri,sourceMs) {
        try {
            value = withContext(Dispatchers.IO) {
                val coroutine = currentCoroutineContext()
                val original = VideoFrameSaver.readSourceFrame(context, FrameCaptureTarget(clip.uri,
                    sourceMs.coerceIn(clip.startMs, maxOf(clip.startMs,clip.endMs-1)))) { coroutine.ensureActive() }
                try {
                    val ratio = minOf(1f, 480f/maxOf(original.width,original.height))
                    val scaled = Bitmap.createScaledBitmap(original,
                        (original.width*ratio).roundToInt().coerceAtLeast(1),
                        (original.height*ratio).roundToInt().coerceAtLeast(1),true)
                    if (scaled !== original) original.recycle()
                    if (scaled.config == Bitmap.Config.HARDWARE) {
                        val copy = scaled.copy(Bitmap.Config.ARGB_8888,false)
                        scaled.recycle()
                        copy
                    } else scaled
                } catch (e: Throwable) { if (!original.isRecycled) original.recycle(); throw e }
            }
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = true }
        catch (_: OutOfMemoryError) { error = true }
    }
    val rendered by produceState<Bitmap?>(null,frame,safe,after) {
        value = null
        val input = frame
        if (input != null && safe != null && after) {
            try {
                value = withContext(Dispatchers.Default) {
                    val coroutine=currentCoroutineContext()
                    LocalizedBlurPreview.render(input,safe) { coroutine.ensureActive() }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { error=true }
            catch (_: OutOfMemoryError) { error=true }
        }
    }
    fun save(value: LocalizedBlur?) {
        if (onApply(value,all)) onDismiss() else failedSave=true
    }
    Dialog(onDismissRequest=onDismiss, properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(shape=MaterialTheme.shapes.large, modifier=Modifier.fillMaxWidth(.95f).fillMaxHeight(.94f)) {
            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("Desfoque localizado",style=MaterialTheme.typography.titleLarge)
                Text("Arraste sobre o vídeo para selecionar a área. O original será preservado.",
                    style=MaterialTheme.typography.bodySmall)
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    if (error) Text("Não foi possível preparar a prévia.",color=MaterialTheme.colorScheme.error)
                    val input=frame
                    if (input == null && !error) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                    if (input != null) {
                        BoxWithConstraints(Modifier.fillMaxWidth().height(320.dp).background(Color(0xFF101014)),
                            contentAlignment=Alignment.Center) {
                            val fit=AdaptiveVideoLayout.fit(maxWidth.value,maxHeight.value,input.width.toFloat()/input.height)
                            Box(Modifier.width(fit.width.dp).height(fit.height.dp)) {
                                val display = if (after) rendered ?: input else input
                                Image(remember(display) { display.asImageBitmap() },"Quadro para edição",
                                    Modifier.fillMaxSize(),contentScale=ContentScale.FillBounds)
                                Canvas(Modifier.matchParentSize().pointerInput(clip.id,input) {
                                    fun normalized(p:Offset) = Offset((p.x/size.width).coerceIn(0f,1f),
                                        (p.y/size.height).coerceIn(0f,1f))
                                    detectDragGestures(onDragStart={ p -> start=normalized(p);end=start },
                                        onDragCancel={ start=null;end=null },
                                        onDragEnd={
                                            val a=start;val b=end
                                            if(a!=null && b!=null) LocalizedBlur(a.x,a.y,b.x,b.y,latestStrength).safe()?.let { area=it }
                                            start=null;end=null
                                        }) { change, _ -> change.consume();end=normalized(change.position) }
                                }) {
                                    val a=start;val b=end
                                    val region=if(a!=null && b!=null)
                                        LocalizedBlur(a.x,a.y,b.x,b.y).safe() else safe
                                    if(region!=null) drawRect(Color.Cyan,
                                        topLeft=Offset(region.left*size.width,region.top*size.height),
                                        size=Size((region.right-region.left)*size.width,(region.bottom-region.top)*size.height),
                                        style=Stroke(2.dp.toPx()))
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected=!after,onClick={after=false},label={Text("Antes")})
                            FilterChip(selected=after,onClick={after=true},label={Text("Depois")})
                            if(after && safe!=null && rendered==null && !error) CircularProgressIndicator(Modifier.size(24.dp))
                        }
                        Text("Intensidade · ${(strength*100).roundToInt()}%")
                        Slider(value=strength,onValueChange={strength=it},valueRange=.1f..1f)
                    }
                    if(canApplyAll) Row(verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(checked=all,onCheckedChange={all=it})
                        Text("Aplicar aos vídeos atuais do projeto")
                    }
                    Text("Região fixa por clipe, sem rastreamento de objetos. Prévia aproximada de um quadro; confira toda a duração no vídeo exportado.",
                        style=MaterialTheme.typography.bodySmall)
                    TextButton(onClick={save(null)},enabled=clip.localizedBlur!=null || all) { Text("Remover desfoque") }
                    if(failedSave) Text("Não foi possível salvar a edição.",color=MaterialTheme.colorScheme.error)
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick=onDismiss,modifier=Modifier.weight(1f)) { Text("Cancelar") }
                    Button(onClick={save(safe)},enabled=safe!=null && frame!=null && rendered!=null && after && !error,
                        modifier=Modifier.weight(1f)) { Text("Aplicar") }
                }
            }
        }
    }
}
