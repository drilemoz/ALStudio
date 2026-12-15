package alsistemas.alstudio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
internal fun FrameTreatmentDialog(onDismiss: () -> Unit, onSave: (FrameTreatment) -> Unit) {
    var filter by remember { mutableStateOf(FrameFilter.ORIGINAL) }
    var strength by remember { mutableStateOf(35f) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Salvar quadro") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text("Tratamento opcional do PNG. O vídeo original não será alterado.", style = MaterialTheme.typography.bodySmall)
                FrameFilter.values().forEach { item ->
                    Row(Modifier.fillMaxWidth().clickable { filter = item }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = filter == item, onClick = { filter = item })
                        Text(item.label)
                    }
                }
                if (filter != FrameFilter.ORIGINAL) {
                    Text("Intensidade: ${strength.roundToInt()}%")
                    Slider(value = strength, onValueChange = { strength = it }, valueRange = 0f..100f)
                    Text("O filtro não reconstrói detalhes ausentes nem corrige erros anatômicos.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(FrameTreatment(filter, strength.roundToInt())) }) { Text("Salvar PNG") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
