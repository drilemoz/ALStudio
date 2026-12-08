package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
internal fun ClipTitleDialog(clip: Clip, dismiss: () -> Unit, save: (String) -> Boolean) {
    var title by remember(clip.id) { mutableStateOf(clip.title) }
    var failed by remember(clip.id) { mutableStateOf(false) }
    AlertDialog(onDismissRequest = dismiss, title = { Text("Renomear clipe") },
        text = { Column {
            OutlinedTextField(title, { title = it.take(120); failed = false },
                modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Nome no projeto") })
            Text("O arquivo original permanece intacto.", style = MaterialTheme.typography.bodySmall)
            if (failed) Text("Não foi possível salvar.", color = MaterialTheme.colorScheme.error)
        } }, confirmButton = { TextButton(enabled = ClipTitlePolicy.clean(title) != null,
            onClick = { if (save(title)) dismiss() else failed = true }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancelar") } })
}
