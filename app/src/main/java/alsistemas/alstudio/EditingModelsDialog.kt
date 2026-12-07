package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun EditingModelsDialog(project: VideoProject, onApply: (VideoProject) -> Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { EditingModels(context) }
    val scope = rememberCoroutineScope()
    var models by remember { mutableStateOf<List<VideoProject>>(emptyList()) }
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var ready by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<VideoProject?>(null) }
    var deleting by remember { mutableStateOf(false) }
    LaunchedEffect(store) {
        try { models = withContext(Dispatchers.IO) { store.read() }; ready = true }
        catch (e: Exception) { error = "Não foi possível ler os modelos." }
    }
    fun save(next: List<VideoProject>) {
        busy = true
        scope.launch {
            try { withContext(Dispatchers.IO) { store.write(next) }; models = next; name = ""; error = "" }
            catch (e: Exception) { error = "Não foi possível salvar os modelos." }
            finally { busy = false }
        }
    }
    AlertDialog(onDismissRequest = { if (!busy) onClose() }, title = { Text("Modelos de edição") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Guarde PiPs, marca de texto global, formato e transição padrão. Vídeos e legendas não são copiados.")
            OutlinedTextField(value = name, onValueChange = { name = it.take(60) }, label = { Text("Nome do modelo") }, singleLine = true)
            TextButton(enabled = ready && !busy && name.isNotBlank() && models.size < 30 && models.none { it.title.equals(name.trim(), true) }, onClick = { save(models + EditingModels.capture(project, name)) }) { Text("Salvar configuração atual") }
            models.forEach { model ->
                HorizontalDivider()
                Text(model.title)
                Text("${model.overlays.size} PiPs", style = MaterialTheme.typography.bodySmall)
                Row {
                    TextButton(enabled = !busy && project.durationMs > 0, onClick = { selected = model; deleting = false }) { Text("Aplicar") }
                    TextButton(enabled = !busy, onClick = { selected = model; deleting = true }) { Text("Excluir") }
                }
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        }
    }, confirmButton = { TextButton(enabled = !busy, onClick = onClose) { Text("Fechar") } })
    selected?.let { model ->
        AlertDialog(onDismissRequest = { selected = null }, title = { Text(if (deleting) "Excluir modelo?" else "Aplicar modelo?") },
            text = { Text(if (deleting) "Os projetos existentes não serão alterados." else "Substitui PiPs, marca de texto, formato e transição padrão. Confira posições e sobreposições depois de aplicar.") },
            confirmButton = { TextButton(onClick = {
                selected = null
                if (deleting) save(models.filterNot { it.id == model.id }) else {
                    busy = true
                    scope.launch {
                        try {
                            val available = withContext(Dispatchers.IO) { model.overlays.all { ProjectMediaAvailability.canOpen(context, it.uri) } }
                            if (!available) error = "Uma mídia do modelo não está disponível."
                            else if (onApply(EditingModels.apply(model, project))) onClose()
                            else error = "Não foi possível aplicar o modelo."
                        } finally { busy = false }
                    }
                }
            }) { Text("Confirmar") } }, dismissButton = { TextButton(onClick = { selected = null }) { Text("Cancelar") } })
    }
}
