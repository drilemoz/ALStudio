package alsistemas.uaicortes.music

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable internal fun TagBackupDialog(songs: List<Song>, onClose: () -> Unit, onStart: (String, List<Song>) -> Unit) {
    val eligible = remember(songs) { songs.filter { it.supportsTagEditing() }.distinctBy { it.uri } }
    var restore by remember { mutableStateOf(false) }
    var confirmed by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onClose, title = { Text("Backup de metadados") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${eligible.size} de ${songs.size} músicas compatíveis (MP3/M4A/FLAC).")
            Text("O primeiro conjunto de metadados de cada música é protegido automaticamente antes de editar tags ou capas. O backup não contém o áudio.", style = MaterialTheme.typography.bodySmall)
            Row {
                FilterChip(selected = !restore, onClick = { restore = false; confirmed = false }, label = { Text("Criar backup") })
                Spacer(Modifier.width(6.dp))
                FilterChip(selected = restore, onClick = { restore = true; confirmed = false }, label = { Text("Restaurar") })
            }
            if (restore) {
                Text("Restaura as tags e capas do primeiro backup. As alterações de tags posteriores serão substituídas. Arquivos sem backup válido serão ignorados/com falha.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Row { Checkbox(checked = confirmed, onCheckedChange = { confirmed = it }); Text("Confirmo a restauração das tags originais.", modifier = Modifier.padding(top = 12.dp)) }
            } else Text("Backups existentes não serão sobrescritos. A operação não altera suas músicas.", style = MaterialTheme.typography.bodySmall)
            Text("Mantenha a mesma pasta e nome. Exporte os backups em Ajustes antes de desinstalar ou limpar os dados.", style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = {
        Button(enabled = eligible.isNotEmpty() && (!restore || confirmed), onClick = { onStart(if (restore) "Restaurar tags" else "Backup de tags", eligible) }) { Text(if (restore) "Restaurar" else "Criar backup") }
    }, dismissButton = { TextButton(onClick = onClose) { Text("Cancelar") } })
}
