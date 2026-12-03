package alsistemas.uaicortes.music

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date

fun HistoryEntry.undoLabel(): String = when(undoState) {
    UndoState.NONE -> "Sem reversão disponível"
    UndoState.READY -> "Pode desfazer após verificação"
    UndoState.RUNNING -> "Reversão iniciada · confira se interrompida"
    UndoState.DONE -> "Desfeita"
    UndoState.REVIEW -> "Revisão necessária"
}
fun HistoryEntry.resultLabel(): String = when(result) {
    OperationResult.OK -> "Concluída"
    OperationResult.FAILED -> "Ignorada / falhou"
    OperationResult.REVIEW -> "Revisar"
}
@Composable fun HistoryCard(entry: HistoryEntry, enabled: Boolean, onUndo: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Text("${entry.mode} · ${entry.resultLabel()}",style=MaterialTheme.typography.labelMedium,color=if(entry.result==OperationResult.OK) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Text(entry.name,style=MaterialTheme.typography.titleMedium,maxLines=2,overflow=TextOverflow.Ellipsis)
            Text(DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT).format(Date(entry.time)),style=MaterialTheme.typography.labelSmall)
            Text(entry.message,style=MaterialTheme.typography.bodySmall)
            entry.receipt?.let { if (it.originalName != it.targetName) Text("${it.originalName} → ${it.targetName}",style=MaterialTheme.typography.bodySmall) }
            Text(entry.undoLabel(),style=MaterialTheme.typography.labelMedium,color=if(entry.undoState in listOf(UndoState.REVIEW,UndoState.RUNNING)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            if(entry.undoMessage.isNotBlank()) Text(entry.undoMessage,style=MaterialTheme.typography.bodySmall)
            if(entry.canUndo) OutlinedButton(onClick=onUndo,enabled=enabled,modifier=Modifier.fillMaxWidth()) { Text("Desfazer") }
        }
    }
}
@Composable fun UndoConfirm(entries: List<HistoryEntry>, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val copies = entries.count { it.mode=="Copiar" }; val moves = entries.count { it.mode=="Mover" }; val renames = entries.count { it.mode=="Renomear" }
    AlertDialog(onDismissRequest=onDismiss,title={Text("Desfazer ${entries.size} operação(ões)?")},text={
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            if(copies>0) Text("$copies cópia(s): remover somente a cópia criada, se o original ainda existir e ambos estiverem idênticos ao registro.")
            if(moves>0) Text("$moves movimentação(ões): devolver à pasta original, sem sobrescrever arquivos.")
            if(renames>0) Text("$renames renomeação(ões): restaurar o nome original.")
            Text("Arquivos alterados, ausentes ou com conflitos serão sinalizados para revisão. A fila pode continuar em segundo plano.",style=MaterialTheme.typography.bodySmall)
        }
    },confirmButton={Button(onClick=onConfirm){Text("Confirmar reversão")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancelar")}})
}
