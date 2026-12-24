package alsistemas.alstudio

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
internal fun PipDefaultsScreen(back: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { PipDefaultsStore(context) }
    val initial = remember(store) { store.load() }
    var size by rememberSaveable { mutableIntStateOf(initial.sizePercent) }
    var row by rememberSaveable { mutableIntStateOf(initial.row) }
    var column by rememberSaveable { mutableIntStateOf(initial.column) }
    var margin by rememberSaveable { mutableIntStateOf(initial.marginPercent) }
    var portrait by rememberSaveable { mutableStateOf(true) }
    var logoId by rememberSaveable { mutableStateOf(initial.logoId) }
    var automatic by rememberSaveable { mutableStateOf(initial.automatic) }
    var opacity by rememberSaveable { mutableIntStateOf(initial.opacityPercent) }
    var choosingLibrary by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val logo = remember(logoId, importing) { PrivateOverlayLibrary.entries(context).firstOrNull { it.name == logoId } }
    val bitmap by produceState<ImageBitmap?>(null, logoId) {
        value = null
        if (logo != null) value = withContext(Dispatchers.IO) {
            decodePipPreviewImage(context.contentResolver, PrivateOverlayLibrary.uri(context, logo))?.asImageBitmap()
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && !importing) {
            importing = true
            scope.launch {
                try {
                    val file = withContext(Dispatchers.IO) {
                        val check = decodePipPreviewImage(context.contentResolver, uri)
                            ?: error("Imagem inválida")
                        check.recycle()
                        val entry = PrivateOverlayLibrary.save(context, uri, false, false)
                        if (PrivateOverlayLibrary.displayName(context, entry) == entry.name.take(12)) {
                            val name = runCatching { mediaName(context, uri) }.getOrNull()?.take(120)
                            if (!name.isNullOrBlank()) runCatching { PrivateOverlayLibrary.rename(context, entry.name, name) }
                        }
                        entry
                    }
                    logoId = file.name
                    automatic = true
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { Toast.makeText(context, "Não foi possível importar a imagem.", Toast.LENGTH_LONG).show() }
                finally { importing = false }
            }
        }
    }
    if (choosingLibrary) {
        val images = remember { PrivateOverlayLibrary.entries(context).filter {
            context.contentResolver.getType(PrivateOverlayLibrary.uri(context, it))?.startsWith("image/") == true
        } }
        AlertDialog(onDismissRequest = { choosingLibrary = false },
            title = { Text("Escolher da biblioteca") },
            text = { Column(Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                if (images.isEmpty()) Text("Nenhuma imagem na biblioteca.")
                images.forEach { file ->
                    TextButton(onClick = { logoId = file.name; automatic = true; choosingLibrary = false },
                        modifier = Modifier.fillMaxWidth()) { Text(PrivateOverlayLibrary.displayName(context, file)) }
                }
            } }, confirmButton = { TextButton(onClick = { choosingLibrary = false }) { Text("Fechar") } })
    }
    val preset = PipDefaults(size, row, column, margin, logoId, automatic, opacity)
    val canvasAspect = if (portrait) 9f / 16f else 16f / 9f
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp)) {
        Heading("PiP padrão", back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("PiP automático", style = MaterialTheme.typography.titleMedium)
                    Text("Adicionar logo aos novos projetos", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = automatic, onCheckedChange = { checked ->
                    if (checked && logo == null) picker.launch(arrayOf("image/*")) else automatic = checked
                }, enabled = !importing)
            }
            Text(logo?.let { PrivateOverlayLibrary.displayName(context, it) } ?: "Nenhuma imagem selecionada",
                fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }, enabled = !importing,
                    modifier = Modifier.weight(1f)) { Text("Escolher imagem") }
                OutlinedButton(onClick = { choosingLibrary = true }, enabled = !importing,
                    modifier = Modifier.weight(1f)) { Text("Biblioteca") }
            }
            if (logoId != null) TextButton(onClick = { logoId = null; automatic = false }, enabled = !importing) { Text("Remover vínculo") }
            if (importing) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Duração: vídeo inteiro, do começo ao fim. Ajustada automaticamente ao editar.",
                style = MaterialTheme.typography.bodyMedium)
            Text("Posição e tamanho também se aplicam aos PiPs inseridos manualmente.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(shape = ALStudioShapes.card, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        FilterChip(selected = portrait, onClick = { portrait = true }, label = { Text("9:16") })
                        Spacer(Modifier.width(10.dp))
                        FilterChip(selected = !portrait, onClick = { portrait = false }, label = { Text("16:9") })
                    }
                    PipDefaultsPreview(preset, canvasAspect, bitmap)
                    Text("${preset.positionLabel} · ${preset.sizePercent}%",
                        fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    Text(if (bitmap == null) "Prévia ilustrativa · mídia de exemplo 4:3" else "Prévia da imagem escolhida",
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("Posição", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val labels = listOf(listOf("Superior\nesquerdo", "Superior\ncentro", "Superior\ndireito"),
                    listOf("Centro\nesquerdo", "Centro", "Centro\ndireito"),
                    listOf("Inferior\nesquerdo", "Inferior\ncentro", "Inferior\ndireito"))
                for (r in 0..2) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0..2) {
                            FilterChip(selected = row == r && column == c,
                                onClick = { row = r; column = c },
                                label = { Text(labels[r][c], textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp))
                        }
                    }
                }
            }
            PipPercentControl("Tamanho", size, 5, 100) { size = it }
            PipPercentControl("Margem da borda", margin, 0, 10) { margin = it }
            PipPercentControl("Opacidade da logo", opacity, 0, 100) { opacity = it }
            Text("0% encosta na borda. A margem usa o lado curto do vídeo, respeitando o espaço disponível.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("O ajuste mantém a proporção da mídia e não altera PiPs existentes. Você pode editar cada camada depois.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = {
                val original = PipDefaults()
                size = original.sizePercent; row = original.row; column = original.column; margin = original.marginPercent; opacity = 100
            }, modifier = Modifier.fillMaxWidth()) { Text("Restaurar padrão") }
            Spacer(Modifier.height(4.dp))
        }
        HorizontalDivider()
        BlueButton("Salvar padrão", onClick = {
            if (store.save(preset)) {
                Toast.makeText(context, "Padrão de PiP salvo", Toast.LENGTH_SHORT).show()
                back()
            } else Toast.makeText(context, "Não foi possível salvar. Tente novamente.", Toast.LENGTH_LONG).show()
        }, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), enabled = !importing && (!automatic || logo != null))
    }
}

@Composable
private fun PipPercentControl(title: String, value: Int, minValue: Int, maxValue: Int, onChange: (Int) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text("$value%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value.toFloat(), onValueChange = { onChange(it.roundToInt()) },
            valueRange = minValue.toFloat()..maxValue.toFloat(), modifier = Modifier.semantics {
                contentDescription = title
            })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = { onChange((value - 1).coerceAtLeast(minValue)) },
                enabled = value > minValue) { Text("−1%") }
            OutlinedButton(onClick = { onChange((value + 1).coerceAtMost(maxValue)) },
                enabled = value < maxValue) { Text("+1%") }
        }
    }
}

@Composable
private fun PipDefaultsPreview(preset: PipDefaults, canvasAspect: Float, bitmap: ImageBitmap?) {
    val background = MaterialTheme.colorScheme.surface
    val frame = MaterialTheme.colorScheme.outline
    val grid = MaterialTheme.colorScheme.outlineVariant
    val overlay = MaterialTheme.colorScheme.primary
    val overlayBorder = MaterialTheme.colorScheme.onPrimary
    Canvas(Modifier.fillMaxWidth().height(180.dp).semantics {
        contentDescription = "Prévia: ${preset.positionLabel}, tamanho ${preset.sizePercent}%, margem ${preset.marginPercent}%"
    }) {
        val h = min(size.height, size.width / canvasAspect)
        val w = h * canvasAspect
        val origin = Offset((size.width - w) / 2, (size.height - h) / 2)
        drawRect(background, origin, Size(w, h))
        for (i in 1..2) {
            drawLine(grid, origin + Offset(w * i / 3, 0f), origin + Offset(w * i / 3, h), 1.dp.toPx())
            drawLine(grid, origin + Offset(0f, h * i / 3), origin + Offset(w, h * i / 3), 1.dp.toPx())
        }
        drawRect(frame, origin, Size(w, h), style = Stroke(1.dp.toPx()))
        val assetAspect = bitmap?.let { it.width.toFloat() / it.height } ?: 4f / 3f
        val (ow, oh) = OverlayEditorLogic.dimensions(preset.scale, assetAspect, canvasAspect)
        val (x, y) = preset.position(assetAspect, canvasAspect)
        val overlayOrigin = origin + Offset((x - ow / 2) * w, (y - oh / 2) * h)
        val overlaySize = Size(ow * w, oh * h)
        if (bitmap == null) drawRect(overlay, overlayOrigin, overlaySize)
        else drawImage(bitmap, dstOffset = IntOffset(overlayOrigin.x.roundToInt(), overlayOrigin.y.roundToInt()),
            dstSize = IntSize(overlaySize.width.roundToInt().coerceAtLeast(1), overlaySize.height.roundToInt().coerceAtLeast(1)),
            alpha = preset.opacityPercent / 100f)
        drawRect(overlayBorder, overlayOrigin, overlaySize, style = Stroke(1.dp.toPx()))
    }
}
