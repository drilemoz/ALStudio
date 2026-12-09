package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Shared compact catalogue. The filter never changes the selected or assigned profile. */
@Composable
internal fun VoiceCloneCatalog(
    profiles: List<VoiceCloneProfile>, enabled: Boolean = true,
    selectedId: String? = null, assignedId: String? = null,
    onSelect: ((VoiceCloneProfile) -> Unit)? = null,
    onTest: ((VoiceCloneProfile) -> Unit)? = null,
    onRename: (VoiceCloneProfile, String) -> Unit,
    onDelete: (VoiceCloneProfile) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("all") }
    var renameId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    val visible = remember(profiles, query, filter) {
        profiles.filter { profile ->
            val allowed = when (filter) {
                "pt" -> profile.engine == VoiceClonePolicy.POCKET_PT
                "local" -> profile.engine == VoiceClonePolicy.POCKET
                "server" -> VoiceClonePolicy.remoteEngine(profile.engine)
                else -> true
            }
            allowed && VoiceCloneCatalogPolicy.matches(profile.name, VoiceClonePolicy.label(profile.engine), query)
        }.sortedWith(compareBy<VoiceCloneProfile> { it.name.lowercase(java.util.Locale.ROOT) }.thenBy { it.id })
    }
    if (profiles.isEmpty()) {
        Text("Nenhuma voz cadastrada.", style = MaterialTheme.typography.bodyMedium)
        return
    }
    OutlinedTextField(query, { query = it.take(100) }, label = { Text("Buscar voz ou motor") },
        modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = enabled)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("all" to "Todas", "pt" to "PT", "local" to "Local", "server" to "Servidor").forEach { (id, label) ->
            FilterChip(selected = filter == id, onClick = { filter = id }, label = { Text(label) }, enabled = enabled)
        }
    }
    Text("${visible.size} de ${profiles.size} vozes", style = MaterialTheme.typography.labelSmall)
    if (visible.isEmpty()) Text("Nenhuma voz encontrada. Altere a busca ou o filtro.", style = MaterialTheme.typography.bodySmall)
    visible.forEach { profile -> key(profile.id) {
        var menu by remember { mutableStateOf(false) }
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
            containerColor = if (selectedId == profile.id) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onSelect != null) RadioButton(selected = selectedId == profile.id, enabled = enabled, onClick = { onSelect(profile) })
                else Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.padding(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(profile.name, style = MaterialTheme.typography.titleSmall)
                    Text(VoiceClonePolicy.label(profile.engine), style = MaterialTheme.typography.labelSmall)
                    if (assignedId == profile.id) Text("Vinculada à fala/personagem", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Box {
                    IconButton(onClick = { menu = true }, enabled = enabled) { Icon(Icons.Default.MoreVert, contentDescription = "Opções de ${profile.name}") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        if (onTest != null && !VoiceClonePolicy.remoteEngine(profile.engine)) DropdownMenuItem(text = { Text("Testar voz") }, onClick = { menu = false; onTest(profile) })
                        DropdownMenuItem(text = { Text("Renomear") }, onClick = { menu = false; name = profile.name; renameId = profile.id })
                        DropdownMenuItem(text = { Text("Excluir") }, onClick = { menu = false; onDelete(profile) })
                    }
                }
            }
        }
    } }
    val target = profiles.firstOrNull { it.id == renameId }
    if (target != null) AlertDialog(onDismissRequest = { renameId = null },
        title = { Text("Renomear voz") },
        text = { OutlinedTextField(name, { name = it.take(60) }, singleLine = true, label = { Text("Nome da voz") }) },
        confirmButton = { TextButton(enabled = enabled && runCatching { VoiceCloneCatalogPolicy.validName(name) }.isSuccess, onClick = {
            onRename(target, name); renameId = null
        }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = { renameId = null }) { Text("Cancelar") } })
}
