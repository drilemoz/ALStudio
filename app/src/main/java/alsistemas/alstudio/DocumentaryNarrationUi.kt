package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun DocumentaryNarrationRequest(model: String, initial: DocumentaryOptions, onClose: () -> Unit,
    onConfirm: (DocumentaryOptions) -> Unit) {
    var options by remember { mutableStateOf(initial) }
    AlertDialog(onDismissRequest = onClose, title = { Text("Revisão documental") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                DocumentaryOptionFields(options) { options = it }
                Text("O texto atual será enviado ao Gemini (${model.ifBlank { "modelo automático" }}). Pode consumir cota ou gerar cobrança. Você revisará a sugestão antes de aplicá-la.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }, confirmButton = { TextButton(onClick = { onConfirm(options) }) { Text("Revisar") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancelar") } })
}

@Composable
internal fun DocumentaryNarrationComparison(proposal: DocumentaryNarrationPolicy.Proposal,
    current: String, onClose: () -> Unit, onApply: () -> Unit) {
    var showOriginal by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onClose, title = { Text("Comparar roteiro") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = showOriginal, onClick = { showOriginal = true }, label = { Text("Original") })
                    FilterChip(selected = !showOriginal, onClick = { showOriginal = false }, label = { Text("Revisado") })
                }
                Text("${proposal.original.length} → ${proposal.revised.length} caracteres", style = MaterialTheme.typography.labelSmall)
                key(showOriginal) {
                    Text(if (showOriginal) proposal.original else proposal.revised,
                        Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()))
                }
                Text("Confira os fatos e a atribuição das falas. A IA pode cometer erros. Aplicar altera apenas o roteiro e limpa a seleção de áudio anterior, sem apagar arquivos.",
                    style = MaterialTheme.typography.bodySmall)
                if (!proposal.canApply(current)) Text("O roteiro mudou. Feche e revise novamente.", color = MaterialTheme.colorScheme.error)
            }
        }, confirmButton = { TextButton(onClick = onApply, enabled = proposal.canApply(current)) { Text("Usar revisão") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Manter original") } })
}

@Composable
internal fun DocumentaryOptionFields(options: DocumentaryOptions, onChange: (DocumentaryOptions) -> Unit) {
    Text("Estilo de narração", style = MaterialTheme.typography.titleSmall)
    DocumentaryStyle.entries.forEach { option ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = options.style == option, onClick = { onChange(options.copy(style = option)) })
            Text(option.label)
        }
    }
    Text("Pessoa narrativa", style = MaterialTheme.typography.titleSmall)
    DocumentaryPerson.entries.forEach { option ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = options.person == option, onClick = { onChange(options.copy(person = option)) })
            Text(option.label)
        }
    }
    OutlinedTextField(value = options.instructions, onValueChange = {
        if (it.length <= DocumentaryOptions.MAX_INSTRUCTIONS) onChange(options.copy(instructions = it))
    }, label = { Text("Instruções de redação (opcional)") }, modifier = Modifier.fillMaxWidth(),
        minLines = 2, maxLines = 4, supportingText = { Text("${options.instructions.length}/500 · enviadas somente ao revisar com IA") })
}
