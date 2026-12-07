package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** A mesma tela permite editar o diário e selecionar contexto para os fluxos existentes. */
@Composable
internal fun TravelDiaryDialog(project: VideoProject, cursorMs: Long, onClose: () -> Unit,
    onUse: (String, Long) -> Unit, useLabel: String, initialStart: Long? = null, initialEnd: Long? = null,
    existingContext: String = "", scriptHasDraft: Boolean = false) {
    val context = LocalContext.current
    val store = remember(project.id, context) { TravelDiaryStore(context.filesDir, project.id) }
    var entries by remember(store) { mutableStateOf(store.load()) }
    var selected by remember(store) { mutableStateOf(entries.orEmpty().filter {
        initialStart != null && initialEnd != null && it.positionMs >= initialStart && it.positionMs < initialEnd
    }.map { it.id }.toSet()) }
    var edit by remember { mutableStateOf<TravelDiaryEntry?>(null) }
    var delete by remember { mutableStateOf<TravelDiaryEntry?>(null) }
    var feedback by remember { mutableStateOf("") }
    val chosen = entries.orEmpty().filter { it.id in selected }
    val text = TravelDiary.context(chosen)
    val fits = text?.let { TravelDiary.append(existingContext, it) } != null
    fun persist(updated: List<TravelDiaryEntry>): Boolean {
        val before = entries ?: return false
        if (!store.save(before, updated)) { feedback = "Não foi possível salvar. Dados anteriores preservados; reabra o diário."; return false }
        entries = updated; feedback = "Diário salvo neste aparelho."; return true
    }
    AlertDialog(onDismissRequest = onClose, title = { Text("Diário de viagem") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Anote fatos reais, mesmo sem internet. As posições referem-se à linha do tempo atual; não acompanham cortes posteriores. Não há coleta de GPS.", style = MaterialTheme.typography.bodySmall)
            if (entries == null) Text("Diário ilegível. Não será sobrescrito.", color = MaterialTheme.colorScheme.error)
            OutlinedButton(enabled = entries != null && entries.orEmpty().size < TravelDiary.MAX_ENTRIES,
                onClick = { edit = TravelDiaryEntry(positionMs = cursorMs.coerceIn(0L, project.durationMs)) }, modifier = Modifier.fillMaxWidth()) { Text("Novo registro no cursor") }
            Text("${entries.orEmpty().size}/${TravelDiary.MAX_ENTRIES} registros · ${chosen.size} selecionados")
            entries.orEmpty().sortedBy { it.positionMs }.forEach { e ->
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = e.id in selected, onCheckedChange = { selected = if (it) selected + e.id else selected - e.id })
                    Column(Modifier.weight(1f)) {
                        Text("${formatMs(e.positionMs)} · ${e.place.ifBlank { "Registro" }}", style = MaterialTheme.typography.titleSmall)
                        Text(listOf(e.date, e.distance, e.road, e.notes).filter { it.isNotBlank() }.joinToString(" · "), maxLines = 3)
                    }
                }
                Row { TextButton(onClick = { edit = e }) { Text("Editar") }; TextButton(onClick = { delete = e }) { Text("Excluir") } }
            }
            if (chosen.isNotEmpty()) {
                Text(if (!fits) "Contexto acima de 4.000 caracteres. Desmarque registros ou reduza o contexto atual." else "Prévia do contexto (${text?.length ?: 0} caracteres)", style = MaterialTheme.typography.labelMedium)
                if (fits && text != null) Text(text, style = MaterialTheme.typography.bodySmall)
                if (scriptHasDraft) Text("Usar no roteiro substituirá o rascunho e a seleção de áudio, sem apagar WAVs.", style = MaterialTheme.typography.bodySmall)
                Text("Nenhuma API será chamada agora. Revise antes de enviar à IA.", style = MaterialTheme.typography.bodySmall)
            }
            if (feedback.isNotBlank()) Text(feedback, style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = { TextButton(enabled = fits && chosen.isNotEmpty(), onClick = {
        if (text != null && fits) onUse(text, chosen.minOf { it.positionMs }.coerceIn(0L, project.durationMs))
    }) { Text(useLabel) } }, dismissButton = { TextButton(onClick = onClose) { Text("Fechar") } })
    edit?.let { original ->
        TravelDiaryEdit(original, { edit = null }) { updated ->
            val current = entries.orEmpty()
            val next = current.filterNot { it.id == updated.id } + updated
            if (persist(next)) { edit = null; selected = selected + updated.id }
        }
    }
    delete?.let { entry ->
        AlertDialog(onDismissRequest = { delete = null }, title = { Text("Excluir registro?") },
            text = { Text("Somente esta anotação será excluída. Vídeos e roteiros continuam intactos.") },
            confirmButton = { TextButton(onClick = {
                if (persist(entries.orEmpty().filterNot { it.id == entry.id })) selected = selected - entry.id
                delete = null
            }) { Text("Excluir") } }, dismissButton = { TextButton(onClick = { delete = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun TravelDiaryEdit(original: TravelDiaryEntry, close: () -> Unit, save: (TravelDiaryEntry) -> Unit) {
    var draft by remember(original) { mutableStateOf(original) }
    AlertDialog(onDismissRequest = close, title = { Text("Registro · ${formatMs(draft.positionMs)}") }, text = {
        Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DiaryField(draft.date, "Data (opcional)", 30) { draft = draft.copy(date = it) }
            DiaryField(draft.place, "Cidade / local", 120) { draft = draft.copy(place = it) }
            DiaryField(draft.distance, "Distância (ex.: 35 km hoje)", 40) { draft = draft.copy(distance = it) }
            DiaryField(draft.road, "Condições da estrada", 240) { draft = draft.copy(road = it) }
            DiaryField(draft.notes, "Acontecimentos e observações", 1500, 4) { draft = draft.copy(notes = it) }
        }
    }, confirmButton = { TextButton(enabled = TravelDiary.valid(draft), onClick = { save(draft) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = close) { Text("Cancelar") } })
}

@Composable
private fun DiaryField(value: String, label: String, limit: Int, lines: Int = 1, change: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = { if (it.length <= limit) change(it) }, label = { Text(label) },
        minLines = lines, maxLines = if (lines == 1) 1 else 6, modifier = Modifier.fillMaxWidth())
}
