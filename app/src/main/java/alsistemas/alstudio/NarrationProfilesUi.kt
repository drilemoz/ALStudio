package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun NarrationProfilesDialog(store: NarrationProfileStore, voice: GeminiVoice?, model: String,
    interpretation: String, language: String, initial: DocumentaryOptions,
    onClose: () -> Unit, onApply: (NarrationProfile) -> Unit) {
    val scope = rememberCoroutineScope()
    var profiles by remember { mutableStateOf<List<NarrationProfile>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var options by remember { mutableStateOf(initial) }
    var pendingDelete by remember { mutableStateOf<NarrationProfile?>(null) }
    var pendingReplace by remember { mutableStateOf<NarrationProfile?>(null) }
    LaunchedEffect(store) {
        profiles = withContext(Dispatchers.IO) { store.load() }
        loading = false
    }
    fun save(replace: NarrationProfile? = null) {
        val selected = voice ?: return
        val profile = NarrationProfile(name.trim(), selected.id, selected.name.take(120), model, interpretation, language, options)
        loading = true
        scope.launch {
            val ok = withContext(Dispatchers.IO) { store.save(profile, replace) }
            profiles = withContext(Dispatchers.IO) { store.load() }
            message = if (ok) "Perfil salvo no aparelho." else "Não foi possível salvar. Confira nome, limite e catálogo."
            loading = false
        }
    }
    AlertDialog(onDismissRequest = { if (!loading) onClose() }, title = { Text("Perfis de narração") },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reutilize configurações entre vídeos. Não salva roteiro, áudio nem chave da API.", style = MaterialTheme.typography.bodySmall)
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (!loading && profiles == null) Text("Catálogo indisponível. Nenhum perfil será sobrescrito.", color = MaterialTheme.colorScheme.error)
                profiles.orEmpty().forEach { p ->
                    Text(p.name, style = MaterialTheme.typography.titleSmall)
                    Text("${p.voiceName.ifBlank { p.voiceId }} · ${p.interpretation} · ${p.documentary.style.label} · ${p.documentary.person.label}",
                        style = MaterialTheme.typography.bodySmall)
                    Row {
                        TextButton(enabled = !loading, onClick = { onApply(p) }) { Text("Aplicar") }
                        TextButton(enabled = !loading, onClick = { pendingDelete = p }) { Text("Excluir") }
                    }
                    HorizontalDivider()
                }
                Text("Salvar configurações atuais", style = MaterialTheme.typography.titleSmall)
                Text(voice?.name?.let { "$it · $interpretation · ${GeminiSpeechLanguage.label(language)}" }
                    ?: "Escolha uma voz no Estúdio antes de salvar.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = name, onValueChange = { if (it.length <= NarrationProfileStore.MAX_NAME) name = it },
                    label = { Text("Nome do perfil") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                DocumentaryOptionFields(options) { options = it }
                Button(enabled = !loading && profiles != null && voice != null && name.isNotBlank(), onClick = {
                    val selected = requireNotNull(voice)
                    val candidate = NarrationProfile(name.trim(), selected.id, selected.name.take(120), model, interpretation, language, options)
                    val existing = profiles.orEmpty().firstOrNull { it.key == candidate.key }
                    if (existing != null) pendingReplace = existing else save()
                }) { Text("Salvar perfil") }
                if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
            }
        }, confirmButton = { TextButton(enabled = !loading, onClick = onClose) { Text("Fechar") } })
    pendingReplace?.let { p ->
        AlertDialog(onDismissRequest = { pendingReplace = null }, title = { Text("Atualizar ${p.name}?") },
            text = { Text("Substituir as configurações deste perfil pelas opções atuais?") },
            confirmButton = { TextButton(onClick = { pendingReplace = null; save(p) }) { Text("Atualizar") } },
            dismissButton = { TextButton(onClick = { pendingReplace = null }) { Text("Cancelar") } })
    }
    pendingDelete?.let { p ->
        AlertDialog(onDismissRequest = { pendingDelete = null }, title = { Text("Excluir ${p.name}?") },
            text = { Text("Somente o perfil será removido. Projetos e arquivos de áudio não serão alterados.") },
            confirmButton = { TextButton(onClick = {
                pendingDelete = null; loading = true
                scope.launch {
                    val ok = withContext(Dispatchers.IO) { store.delete(p) }
                    profiles = withContext(Dispatchers.IO) { store.load() }
                    message = if (ok) "Perfil excluído." else "Não foi possível excluir o perfil."
                    loading = false
                }
            }) { Text("Excluir") } }, dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") } })
    }
}
