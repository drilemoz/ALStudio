package alsistemas.uaicortes.music

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OrganizationPatternDialog(folder: String, name: String, sample: Song?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var folderDraft by remember { mutableStateOf(folder) }
    var nameDraft by remember { mutableStateOf(name) }
    var editFolder by remember { mutableStateOf(true) }
    val values = remember(sample) { sample?.let { OrganizationRules.Values(it.title, it.artist, it.album, it.year, it.track, it.genre, it.original) }
        ?: OrganizationRules.Values("Nome da música", "Artista", "Álbum", "2020", "1", "Rock", "arquivo.mp3") }
    val compiled = remember(folderDraft, nameDraft) { runCatching { OrganizationRules.compile(folderDraft, nameDraft) } }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Personalizar organização") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Modelos prontos", style = MaterialTheme.typography.titleSmall)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OrganizationRules.presets.forEach { (label, f, n) ->
                    FilterChip(selected = folderDraft == f && nameDraft == n, onClick = { folderDraft = f; nameDraft = n }, label = { Text(label) })
                }
            }
            OutlinedTextField(folderDraft, { folderDraft = it.take(OrganizationRules.MAX_TEMPLATE) }, label = { Text("Estrutura de pastas") },
                supportingText = { Text("Separe níveis com /. Vazio = pasta de destino.") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(nameDraft, { nameDraft = it.take(OrganizationRules.MAX_TEMPLATE) }, label = { Text("Nome do arquivo") },
                supportingText = { Text("A extensão original é mantida.") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = editFolder, onClick = { editFolder = true }, label = { Text("Inserir na pasta") })
                FilterChip(selected = !editFolder, onClick = { editFolder = false }, label = { Text("Inserir no nome") })
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OrganizationRules.fields.forEach { field ->
                    AssistChip(onClick = { val token = "{$field}"; if (editFolder) { if (folderDraft.length + token.length <= OrganizationRules.MAX_TEMPLATE) folderDraft += token } else if (nameDraft.length + token.length <= OrganizationRules.MAX_TEMPLATE) nameDraft += token }, label = { Text(field) })
                }
            }
            Text("Use colchetes para omitir trechos quando faltarem dados. Ex.: [{ano} - ]{album}.", style = MaterialTheme.typography.bodySmall)
            compiled.fold(onSuccess = { pattern ->
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (sample == null) "Exemplo ilustrativo" else "Prévia da primeira música", style = MaterialTheme.typography.labelMedium)
                        Text((pattern.folderPath(values) + pattern.filename(values)).joinToString(" / "), color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text("Só renomear: ${pattern.filename(values)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }, onFailure = { Text(it.message ?: "Padrão inválido", color = MaterialTheme.colorScheme.error) })
            TextButton(onClick = { folderDraft = OrganizationRules.DEFAULT_FOLDER; nameDraft = OrganizationRules.DEFAULT_NAME }) { Text("Restaurar padrão") }
        }
    }, confirmButton = { Button(onClick = { onSave(folderDraft, nameDraft) }, enabled = compiled.isSuccess) { Text("Salvar padrão") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
