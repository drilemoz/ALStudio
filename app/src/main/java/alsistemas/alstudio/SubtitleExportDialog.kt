package alsistemas.alstudio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun SubtitleExportDialog(onClose: () -> Unit, projectTitle: String,
    onSave: (SubtitleFileExport.Format, String) -> Unit) {
    var name by rememberSaveable(projectTitle) { mutableStateOf(SubtitleFileExport.baseName(projectTitle)) }
    var format by rememberSaveable { mutableStateOf(SubtitleFileExport.Format.SRT) }
    var help by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onClose, shape = ALStudioShapes.dialog,
        title = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Exportar legendas", Modifier.weight(1f))
                IconButton(onClick = { help = !help }) { Icon(Icons.Default.Info, "Sobre os formatos") }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Os dois formatos mantêm os horários.")
                if (help) Text("SRT e TXT incluem o início e o fim com milissegundos e podem ser reimportados. " +
                    "Cores e animações não fazem parte do arquivo.",
                    style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = format == SubtitleFileExport.Format.SRT,
                        onClick = { format = SubtitleFileExport.Format.SRT },
                        label = { Text("SRT") }, modifier = Modifier.weight(1f))
                    FilterChip(selected = format == SubtitleFileExport.Format.TXT,
                        onClick = { format = SubtitleFileExport.Format.TXT },
                        label = { Text("TXT") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = name, onValueChange = { name = it },
                    singleLine = true, label = { Text("Nome do arquivo (sem extensão)") },
                    modifier = Modifier.fillMaxWidth())
                Text("Download/ALStudio/${format.fileName(name)}", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(enabled = name.isNotBlank(), onClick = { onSave(format, name) }) { Text("Salvar") }
        },
        dismissButton = { OutlinedButton(onClick = onClose) { Text("Fechar") } })
}
