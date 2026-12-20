package alsistemas.alstudio

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Controles explícitos; não alteram projetos antigos até o usuário aplicar uma ação. */
@Composable
internal fun PipPrecisionControls(pip: Overlay, sourceAspect: Float, canvasAspect: Float,
                                  onChange: (Overlay) -> Unit) {
    var margin by remember(pip.id) { mutableStateOf(OverlayEditorLogic.DEFAULT_PIP_MARGIN) }
    var step by remember(pip.id) { mutableStateOf(.01f) }
    val (wf, hf) = OverlayEditorLogic.dimensions(pip.scale, sourceAspect, canvasAspect, pip.fitMode)
    val x = OverlayEditorLogic.position(pip.x, wf, pip.freePosition)
    val y = OverlayEditorLogic.position(pip.y, hf, pip.freePosition)
    fun place(point: Pair<Float, Float>, free: Boolean = false) {
        onChange(pip.copy(x = point.first, y = point.second, freePosition = free))
    }
    fun nudge(dx: Int, dy: Int) = place(OverlayEditorLogic.nudge(x, y, wf, hf,
        canvasAspect, dx, dy, step, pip.freePosition), pip.freePosition)
    Text("Margem dos atalhos · lado curto", style = MaterialTheme.typography.titleSmall)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf(0, 1, 2, 4, 6, 10).forEach { percent ->
            FilterChip(selected = margin == percent / 100f, onClick = { margin = percent / 100f },
                label = { Text("$percent%") })
        }
    }
    val names = listOf("Superior esquerdo", "Superior central", "Superior direito",
        "Meio esquerdo", "Centro", "Meio direito", "Inferior esquerdo", "Inferior central", "Inferior direito")
    val icons = listOf(Icons.Default.NorthWest, Icons.Default.North, Icons.Default.NorthEast,
        Icons.Default.West, Icons.Default.CenterFocusStrong, Icons.Default.East,
        Icons.Default.SouthWest, Icons.Default.South, Icons.Default.SouthEast)
    for (row in 0..2) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (col in 0..2) {
                val i = row * 3 + col
                OutlinedButton(onClick = {
                    place(OverlayEditorLogic.quickPreset(row, col, wf, hf, canvasAspect, margin))
                }, modifier = Modifier.weight(1f).height(46.dp), contentPadding = PaddingValues(0.dp)) {
                    Icon(icons[i], names[i])
                }
            }
        }
    }
    OutlinedButton(onClick = {
        place(OverlayEditorLogic.nearestPreset(x, y, wf, hf, canvasAspect, margin))
    }, modifier = Modifier.fillMaxWidth()) { Text("Alinhar ao ponto mais próximo") }
    Text("Centro: X ${(x * 1000).roundToInt() / 10f}% · Y ${(y * 1000).roundToInt() / 10f}%",
        style = MaterialTheme.typography.bodySmall)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Setas: permitir sair do quadro", Modifier.weight(1f))
        Switch(checked = pip.freePosition, onCheckedChange = { free ->
            place(OverlayEditorLogic.position(x, wf, free) to OverlayEditorLogic.position(y, hf, free), free)
        })
    }
    Text("Passo do ajuste fino · lado curto", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf(.005f to "0,5%", .01f to "1%", .05f to "5%").forEach { (value, label) ->
            FilterChip(selected = step == value, onClick = { step = value }, label = { Text(label) })
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        IconButton(onClick = { nudge(-1, 0) }) { Icon(Icons.Default.West, "Mover para esquerda") }
        IconButton(onClick = { nudge(0, -1) }) { Icon(Icons.Default.North, "Mover para cima") }
        IconButton(onClick = { nudge(0, 1) }) { Icon(Icons.Default.South, "Mover para baixo") }
        IconButton(onClick = { nudge(1, 0) }) { Icon(Icons.Default.East, "Mover para direita") }
    }
    Text("Margem e passo valem para os próximos ajustes. Arrastar na prévia continua livre.",
        style = MaterialTheme.typography.bodySmall)
}
