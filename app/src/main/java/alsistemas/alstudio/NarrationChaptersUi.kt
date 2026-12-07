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
import java.io.File

@Composable
internal fun NarrationChaptersDialog(plan: List<NarrationChapters.Chapter>, active: Int?, currentText: String,
    subtitleSource: String, store: NarrationChapterStore, library: StandaloneVoiceLibrary,
    onPlan: (List<NarrationChapters.Chapter>, Boolean) -> Unit, onOpen: (Int) -> Unit,
    onPlay: (File) -> Unit, onClose: () -> Unit, onSync: (() -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    var source by remember { mutableStateOf(if (plan.isEmpty()) currentText else "") }
    var message by remember { mutableStateOf("") }
    var working by remember { mutableStateOf(false) }
    var stored by remember { mutableStateOf(false) }
    var files by remember { mutableStateOf<Map<String, File>>(emptyMap()) }
    var page by remember { mutableIntStateOf(active ?: 0) }
    var pending by remember { mutableStateOf<String?>(null) }
    val index = page.coerceIn(0, (plan.size - 1).coerceAtLeast(0))
    val chapter = plan.getOrNull(index)
    LaunchedEffect(plan) {
        files = withContext(Dispatchers.IO) { plan.mapNotNull { item ->
            library.resolve(item.audioName)?.takeIf { it.length() > 44L }?.let { item.audioName to it }
        }.toMap() }
        stored = withContext(Dispatchers.IO) { store.exists() }
    }
    fun create() {
        val next = runCatching { NarrationChapters.split(source) }.getOrNull()
        if (next.isNullOrEmpty()) { message = "Informe um roteiro válido dentro do limite."; return }
        onPlan(next, true); page = 0; source = ""; message = "Plano criado. Salve-o no aparelho para continuar depois."
    }
    fun restore() {
        working = true
        scope.launch {
            val next = withContext(Dispatchers.IO) { store.load() }
            if (next != null) { onPlan(next, true); page = 0; message = "Plano restaurado." }
            else message = "Plano indisponível ou inválido. O atual foi preservado."
            working = false
        }
    }
    AlertDialog(onDismissRequest = { if (!working) onClose() }, title = { Text("Narração por capítulos") },
        text = { Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Divida roteiros longos em trechos independentes. Revise e gere cada um pelo Estúdio de Voz. Nenhuma API é chamada aqui.")
            OutlinedTextField(source, { if (it.length <= NarrationChapters.MAX_SOURCE) source = it
                else message = "Limite de 120.000 caracteres." }, enabled = !working,
                label = { Text("Roteiro completo (${source.length}/120.000)") }, minLines = 3, maxLines = 5,
                modifier = Modifier.fillMaxWidth())
            if (subtitleSource.isNotBlank()) TextButton(enabled = !working, onClick = {
                if (subtitleSource.length <= NarrationChapters.MAX_SOURCE) source = subtitleSource
                else message = "Legendas acima do limite. Use lotes menores."
            }) { Text("Copiar todas as legendas válidas") }
            OutlinedButton(enabled = !working && source.isNotBlank(), onClick = {
                if (plan.isNotEmpty()) pending = "create" else create()
            }) { Text("Dividir em capítulos") }
            if (chapter != null) {
                HorizontalDivider()
                Text("${plan.size} capítulos · ${plan.count { files.containsKey(it.audioName) }} com WAV salvo")
                val nextPending = plan.indices.firstOrNull { !files.containsKey(plan[it].audioName) }
                if (nextPending != null) TextButton(enabled = !working, onClick = { page = nextPending }) {
                    Text("Ir ao primeiro pendente")
                }
                Text("Ao confirmar a geração de um capítulo, o plano será salvo automaticamente. Restaure o plano após uma interrupção e gere somente os pendentes.", style = MaterialTheme.typography.bodySmall)
                if (onSync != null) OutlinedButton(enabled = !working && plan.all { files.containsKey(it.audioName) } &&
                    (active == null || plan.getOrNull(active)?.text == currentText), onClick = onSync) { Text("Sincronizar capítulos nas cenas") }
                if (onSync != null && plan.any { !files.containsKey(it.audioName) })
                    Text("Gere todos os capítulos para sincronizar.", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(enabled = !working && index > 0, onClick = { page = index - 1 }) { Text("Anterior") }
                    Text("${index + 1}/${plan.size}", modifier = Modifier.padding(top = 12.dp))
                    TextButton(enabled = !working && index < plan.lastIndex, onClick = { page = index + 1 }) { Text("Próximo") }
                }
                Text(chapter.text, Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()))
                Text("${chapter.text.length} caracteres · " + when {
                    files.containsKey(chapter.audioName) -> "WAV salvo (configuração da geração anterior)"
                    chapter.audioName.isNotEmpty() -> "WAV não encontrado"
                    else -> "Pendente"
                }, style = MaterialTheme.typography.labelMedium)
                Button(enabled = !working, onClick = {
                    if (currentText.isNotBlank() && currentText != chapter.text) pending = "open" else onOpen(index)
                }, modifier = Modifier.fillMaxWidth()) { Text("Abrir capítulo no estúdio") }
                if (active == index && currentText != chapter.text) TextButton(enabled = !working, onClick = {
                    val edited = NarrationChapters.edit(plan, index, currentText)
                    if (edited != null) { onPlan(edited, false); message = "Edição registrada; áudio anterior permanece na biblioteca." }
                    else message = "Texto inválido ou limite total excedido."
                }) { Text("Registrar edição atual neste capítulo") }
                files[chapter.audioName]?.let { file ->
                    TextButton(enabled = !working, onClick = { onPlay(file) }) { Text("Ouvir WAV salvo") }
                }
                OutlinedButton(enabled = !working, onClick = {
                    pending = "save"
                }) { Text("Salvar plano no aparelho") }
            }
            if (stored) TextButton(enabled = !working, onClick = { pending = "restore" }) { Text("Restaurar plano salvo") }
            if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
        } }, confirmButton = { TextButton(enabled = !working, onClick = onClose) { Text("Fechar") } })
    pending?.let { action -> AlertDialog(onDismissRequest = { pending = null },
        title = { Text("Confirmar operação") }, text = { Text(when (action) {
            "create" -> "Substituir o plano em memória? Os WAVs anteriores permanecem na biblioteca."
            "open" -> "Substituir o roteiro em edição pelo capítulo? Registre suas alterações antes, se necessário."
            "save" -> "Salvar este plano, substituindo eventual plano anterior deste projeto? Apenas o texto registrado e as referências WAV serão salvos."
            else -> "Substituir o plano em memória pelo plano salvo? Os WAVs não serão apagados."
        }) }, confirmButton = { TextButton(onClick = {
            pending = null
            when (action) {
                "create" -> create()
                "open" -> onOpen(index)
                "restore" -> restore()
                "save" -> { working = true; scope.launch {
                    val ok = withContext(Dispatchers.IO) { store.save(plan) }
                    if (ok) stored = true
                    message = if (ok) "Plano privado salvo." else "Falha ao salvar; plano em memória preservado."
                    working = false
                } }
            }
        }) { Text("Confirmar") } }, dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } }) }
}
