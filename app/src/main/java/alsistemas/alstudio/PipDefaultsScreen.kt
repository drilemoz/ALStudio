package alsistemas.alstudio

import android.widget.Toast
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
    val preset = PipDefaults(size, row, column, margin)
    val canvasAspect = if (portrait) 9f / 16f else 16f / 9f
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 18.dp)) {
        Heading("PiP padrão", back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Use estes ajustes iniciais ao adicionar imagens ou vídeos em PiP em qualquer projeto.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(shape = ALStudioShapes.card, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        FilterChip(selected = portrait, onClick = { portrait = true }, label = { Text("9:16") })
                        Spacer(Modifier.width(10.dp))
                        FilterChip(selected = !portrait, onClick = { portrait = false }, label = { Text("16:9") })
                    }
                    PipDefaultsPreview(preset, canvasAspect)
                    Text("${preset.positionLabel} · ${preset.sizePercent}%",
                        fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    Text("Prévia ilustrativa · mídia de exemplo 4:3",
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
            Text("0% encosta na borda. A margem usa o lado curto do vídeo, respeitando o espaço disponível.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("O ajuste mantém a proporção da mídia e não altera PiPs existentes. Você pode editar cada camada depois.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = {
                val original = PipDefaults()
                size = original.sizePercent; row = original.row; column = original.column; margin = original.marginPercent
            }, modifier = Modifier.fillMaxWidth()) { Text("Restaurar padrão") }
            Spacer(Modifier.height(4.dp))
        }
        HorizontalDivider()
        BlueButton("Salvar padrão", onClick = {
            if (store.save(preset)) {
                Toast.makeText(context, "Padrão de PiP salvo", Toast.LENGTH_SHORT).show()
                back()
            } else Toast.makeText(context, "Não foi possível salvar. Tente novamente.", Toast.LENGTH_LONG).show()
        }, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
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
private fun PipDefaultsPreview(preset: PipDefaults, canvasAspect: Float) {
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
        val assetAspect = 4f / 3f
        val (ow, oh) = OverlayEditorLogic.dimensions(preset.scale, assetAspect, canvasAspect)
        val (x, y) = preset.position(assetAspect, canvasAspect)
        val overlayOrigin = origin + Offset((x - ow / 2) * w, (y - oh / 2) * h)
        val overlaySize = Size(ow * w, oh * h)
        drawRect(overlay, overlayOrigin, overlaySize)
        drawRect(overlayBorder, overlayOrigin, overlaySize, style = Stroke(1.dp.toPx()))
    }
}
