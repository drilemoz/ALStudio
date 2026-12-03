package alsistemas.uaicortes.music

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

internal fun normalizationGroups(songs: List<Song>) = NormalizationRules.groups(songs.map {
    NameInput(it.uri.toString(), it.artist, it.album, it.year, it.artistMissing, it.supportsTagEditing())
})

internal fun normalizationPlans(group: NameGroup, target: String, songs: List<Song>): List<Plan> {
    val indexed = songs.associateBy { it.uri.toString() }
    return group.changes(target).map { member ->
        val song = requireNotNull(indexed[member.id]) { "Biblioteca alterada; revise novamente" }
        require(song.supportsTagEditing() && !song.artistMissing && (if (group.field == NameField.ARTIST) song.artist else song.album) == member.value) { "Tags alteradas; revise novamente" }
        val patch = if (group.field == NameField.ARTIST) TagPatch(artist = target) else TagPatch(album = target)
        patch.validate()
        Plan(song, "", "", song.original, patch)
    }
}

internal fun LazyListScope.normalizationContent(groups: List<NameGroup>, enabled: Boolean, onBack: () -> Unit, onOpen: (NameGroup) -> Unit) {
    item {
        TextButton(onClick = onBack) { Text("Voltar à qualidade") }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${groups.size} grupos de grafias", style = MaterialTheme.typography.titleLarge)
                Text("${groups.count { it.field == NameField.ARTIST }} de artistas · ${groups.count { it.field == NameField.ALBUM }} de álbuns")
                Text("Compara acentos, maiúsculas e espaços. Mantém pontuação e separa álbuns por artista e ano (inclusive ano ausente). Sugestões não comprovam identidade.", style = MaterialTheme.typography.bodySmall)
                Text("Escolha um grupo e confira as músicas antes de gravar. Apenas tags são alteradas; arquivos incompatíveis são ignorados.", style = MaterialTheme.typography.bodySmall)
                if (!enabled) Text("Atualize o índice ou finalize a operação em andamento para aplicar alterações.", style = MaterialTheme.typography.bodySmall)
                if (groups.isEmpty()) Text("Nenhuma variação ortográfica encontrada no índice.")
            }
        }
    }
    items(groups, key = { "normalization:${it.field.name}:${it.key}" }) { group ->
        OutlinedCard(onClick = { onOpen(group) }, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(group.suggested, style = MaterialTheme.typography.titleMedium)
                Text(if (group.field == NameField.ARTIST) "Artista" else "Álbum · ${group.artistScope} · ${group.year.ifBlank { "Ano ausente" }}", style = MaterialTheme.typography.bodySmall)
                Text("${group.members.map { it.value }.distinct().size} grafias · ${group.members.size} músicas · ${group.eligible} compatíveis", style = MaterialTheme.typography.bodySmall)
                Text("${group.changes(group.suggested).size} alterações sugeridas", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable internal fun NormalizationDialog(group: NameGroup, songs: List<Song>, enabled: Boolean, onClose: () -> Unit, onSave: (List<Plan>) -> Unit) {
    var target by remember(group) { mutableStateOf(group.suggested) }
    var preview by remember(group) { mutableStateOf<List<Plan>?>(null) }
    var error by remember(group) { mutableStateOf("") }
    AlertDialog(onDismissRequest = onClose,
        title = { Text(if (preview == null) "Padronizar ${group.field.label.lowercase()}" else "Conferir alterações") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (preview == null) {
                    Text("Sugestão baseada na frequência, não na grafia oficial. Escolha qual nome manter.", style = MaterialTheme.typography.bodySmall)
                    if (group.field == NameField.ALBUM) Text("${group.artistScope} · ${group.year.ifBlank { "Ano ausente" }}", style = MaterialTheme.typography.titleSmall)
                    LazyColumn(Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items(group.options, key = { it }) { option ->
                            Row(Modifier.fillMaxWidth().selectable(selected = target == option, onClick = { target = option; error = "" }, role = Role.RadioButton).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = target == option, onClick = null)
                                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                    Text(option)
                                    Text("${group.members.count { NormalizationRules.clean(it.value) == option }} músicas${if (option == group.suggested) " · sugerida" else ""}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    Text("${group.changes(target).size} para alterar · ${group.members.size - group.eligible} incompatíveis. Nenhuma alteração automática.", style = MaterialTheme.typography.bodySmall)
                } else {
                    val plans = requireNotNull(preview)
                    Text("${plans.size} músicas serão alteradas. Backup original e verificação de integridade pela fila de metadados.", style = MaterialTheme.typography.bodySmall)
                    LazyColumn(Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(plans, key = { it.song.uri.toString() }) { plan ->
                            OutlinedCard { Column(Modifier.fillMaxWidth().padding(8.dp)) {
                                Text(plan.song.original, style = MaterialTheme.typography.titleSmall)
                                Text("${if (group.field == NameField.ARTIST) plan.song.artist else plan.song.album} → $target", style = MaterialTheme.typography.bodySmall)
                            } }
                        }
                    }
                }
                if (!enabled) Text("Gravação indisponível. Finalize a operação ou atualize o índice.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(enabled = enabled && group.changes(target).isNotEmpty(), onClick = {
                try {
                    if (preview == null) preview = normalizationPlans(group, target, songs)
                    else onSave(requireNotNull(preview))
                } catch (e: Exception) { error = e.message ?: "Não foi possível preparar alterações" }
            }) { Text(if (preview == null) "Conferir" else "Aplicar (${preview?.size ?: 0})") }
        },
        dismissButton = { TextButton(onClick = { if (preview != null) preview = null else onClose() }) { Text(if (preview == null) "Cancelar" else "Voltar") } }
    )
}
