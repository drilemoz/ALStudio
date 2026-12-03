package alsistemas.uaicortes.music

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

fun Song.isM4a() = original.endsWith(".m4a", true)
fun Song.isFlac() = original.endsWith(".flac", true)
fun Song.supportsTagEditing() = (original.endsWith(".mp3", true) || isM4a() || isFlac()) && uri.authority == "com.android.externalstorage.documents"

private fun Song.currentTags() = MetadataFormRules.actual(title, artist, album, year, genre, track, titleMissing, artistMissing)

@Composable fun MetadataDialog(songs: List<Song>, onDismiss: () -> Unit, onSave: (List<Plan>) -> Unit) {
    val eligible = remember(songs) { songs.filter { it.supportsTagEditing() } }
    val single = eligible.singleOrNull()?.takeIf { songs.size == 1 }
    val seed = remember(eligible) { MetadataFormRules.seed(eligible.map { it.currentTags() }) }
    var patch by remember(eligible) { mutableStateOf(seed.values) }
    var preview by remember(eligible) { mutableStateOf<List<Plan>?>(null) }
    var error by remember(eligible) { mutableStateOf("") }
    fun plan(s: Song): Plan? {
        val tags = MetadataFormRules.changes(seed, patch, s.currentTags(), s.original)
        tags.validate()
        return if (tags.values().isEmpty()) null else Plan(s, "", "", s.original, tags)
    }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (preview == null) "Editar metadados" else "Revisar alterações") }, text = {
        if (preview == null) Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (single != null) single.original else "${eligible.size} de ${songs.size} músicas compatíveis", style = MaterialTheme.typography.titleSmall)
            Text("MP3 / M4A / FLAC · Campos vazios mantêm as tags atuais.", style = MaterialTheme.typography.bodySmall)
            if (seed.mixed.isNotEmpty()) Text("Valores diferentes são mantidos, salvo se você os editar.", style = MaterialTheme.typography.bodySmall)
            if (eligible.size != songs.size) Text("${songs.size - eligible.size} arquivos não suportados serão ignorados.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            TagField(MetadataField.TITLE, if (patch.fromFilename && single != null) single.original.substringBeforeLast('.') else patch.title, seed, { patch = patch.copy(title = it); error = "" }, !patch.fromFilename)
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(patch.fromFilename, { patch = patch.copy(fromFilename = it); error = "" }); Text("Usar nome do arquivo como título", style = MaterialTheme.typography.bodySmall) }
            TagField(MetadataField.ARTIST, patch.artist, seed, { patch = patch.copy(artist = it); error = "" })
            TagField(MetadataField.ALBUM, patch.album, seed, { patch = patch.copy(album = it); error = "" })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TagField(MetadataField.YEAR, patch.year, seed, { patch = patch.copy(year = it); error = "" }, modifier = Modifier.weight(1f))
                TagField(MetadataField.TRACK, patch.track, seed, { patch = patch.copy(track = it); error = "" }, modifier = Modifier.weight(1f))
            }
            TagField(MetadataField.GENRE, patch.genre, seed, { patch = patch.copy(genre = it); error = "" })
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(patch.clean, { patch = patch.copy(clean = it); error = "" }); Text("Limpar espaços e caracteres de controle nas tags", style = MaterialTheme.typography.bodySmall) }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val list = requireNotNull(preview)
            Text("${list.size} músicas serão alteradas. ${songs.size - list.size} sem alteração ou incompatíveis.")
            Text("O áudio não será recodificado. A gravação usa um temporário verificado; faça backup antes de editar em lote.", style = MaterialTheme.typography.bodySmall)
            LazyColumn(Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(list, key = { it.song.uri.toString() }) { p ->
                    OutlinedCard { Column(Modifier.fillMaxWidth().padding(8.dp)) {
                        Text(p.song.original, style = MaterialTheme.typography.titleSmall)
                        val old = mapOf("Título" to if (p.song.titleMissing) "" else p.song.title, "Artista" to if (p.song.artistMissing) "" else p.song.artist, "Álbum" to p.song.album, "Ano" to p.song.year, "Gênero" to p.song.genre, "Faixa" to p.song.track)
                        p.tags?.values()?.forEach { (key,value) -> Text("$key: ${old[key].orEmpty().ifBlank { "Ausente" }} → $value", style = MaterialTheme.typography.bodySmall) }
                    } }
                }
            }
        }
    }, confirmButton = {
        Button(enabled = eligible.isNotEmpty(), onClick = {
            if (preview != null) onSave(requireNotNull(preview)) else try {
                val list = eligible.mapNotNull(::plan)
                require(list.isNotEmpty()) { "Nenhuma alteração para salvar" }
                preview = list; error = ""
            } catch (e: Exception) { error = e.message ?: "Dados inválidos" }
        }) { Text(if (preview == null) "Visualizar" else "Salvar tags") }
    }, dismissButton = { TextButton(onClick = { if (preview != null) preview = null else onDismiss() }) { Text(if (preview == null) "Cancelar" else "Voltar") } })
}

@Composable private fun TagField(field: MetadataField, value: String, seed: MetadataFormSeed, change: (String) -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(value, change, label = { Text(field.label) },
        supportingText = if (field in seed.mixed && value.isBlank() && enabled) { { Text("Valores diferentes", style = MaterialTheme.typography.labelSmall) } } else null,
        singleLine = true, enabled = enabled, modifier = modifier)
}
