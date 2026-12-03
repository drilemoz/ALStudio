package alsistemas.uaicortes.music

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

fun operationLabel(v: OperationView): String = when(v.phase) {
    OperationPhase.IDLE -> "Sem operações"
    OperationPhase.RUNNING -> if(v.stopping) "Interrompendo" else "Em andamento"
    OperationPhase.PAUSED -> "Pausada"
    OperationPhase.COMPLETE -> "Finalizada"
    OperationPhase.CANCELLED -> "Cancelada"
    OperationPhase.BLOCKED -> "Fila indisponível"
}
private fun timeText(seconds: Long): String = when {
    seconds >= 3600 -> "${seconds / 3600}h ${(seconds % 3600) / 60}min"
    seconds >= 60 -> "${seconds / 60}min ${seconds % 60}s"
    else -> "${seconds}s"
}
@Composable fun OperationPanel(v: OperationView, onResume: () -> Unit, onPause: () -> Unit, onCancel: () -> Unit, canResume: Boolean = true) {
    val c = v.cursor
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${v.mode.ifBlank { "Operações" }} · ${operationLabel(v)}", style = MaterialTheme.typography.titleMedium)
                Text("${v.percentage}%", style = MaterialTheme.typography.displaySmall)
                LinearProgressIndicator(progress = { v.percentage / 100f }, modifier = Modifier.fillMaxWidth())
                Text("${c.next} de ${c.total} músicas processadas")
                Text("${c.ok} concluídas · ${c.failed} ignoradas/com falha · ${c.review} para revisar", style = MaterialTheme.typography.bodySmall)
                if(v.active && v.speed > 0L) {
                    Text("${String.format(Locale.forLanguageTag("pt-BR"), "%.1f", v.speed / 1_000_000.0)} MB/s · ${v.eta?.let(::timeText) ?: "Estimando…"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Velocidade média da fila; tempo restante aproximado.", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if(v.current.isNotEmpty()) OutlinedCard {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(v.current, style = MaterialTheme.typography.titleMedium)
                Text(v.step)
                if(v.fileSize > 0 && v.bytes > 0) LinearProgressIndicator(progress = { (v.bytes.toDouble() / v.fileSize).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                else LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
        if(v.message.isNotBlank()) Text(if(v.phase == OperationPhase.PAUSED) "Motivo da pausa: ${v.message}" else v.message, style = MaterialTheme.typography.bodyMedium)
        if(v.active || v.resumable) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = if(v.active) onPause else onResume, enabled = !v.stopping && (v.active || canResume), modifier = Modifier.weight(1f)) { Text(if(v.active) "Pausar" else "Retomar") }
                OutlinedButton(onClick = onCancel, enabled = !v.stopping, modifier = Modifier.weight(1f)) { Text("Cancelar") }
            }
            Text(if(v.active) (if(v.mode == "Identificar") "Pode minimizar. Pausa e cancelamento aguardam a consulta atual." else "Pode minimizar ou apagar a tela. Pausa e cancelamento aguardam o arquivo atual.") else "Os itens concluídos não serão repetidos. Retome com o aplicativo aberto.", style = MaterialTheme.typography.bodySmall)
        }
        if(c.review > 0) Text("Confira os itens sinalizados no histórico. Não são repetidos automaticamente.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        if(v.phase == OperationPhase.CANCELLED) Text("${c.total - c.next} itens pendentes não executados.")
    }
}
