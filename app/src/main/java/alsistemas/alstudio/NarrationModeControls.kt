package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Compact touch target; keeps labels and descriptions readable without fixed-height clipping. */
@Composable
internal fun NarrationToolRow(icon: ImageVector, title: String, subtitle: String,
    enabled: Boolean = true, onClick: () -> Unit) {
    Surface(onClick = onClick, enabled = enabled, shape = ALStudioShapes.card,
        color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            val tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = .38f)
            Icon(icon, null, Modifier.size(22.dp), tint = tint)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else tint)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else tint)
            }
            Icon(Icons.Default.ChevronRight, null, Modifier.size(18.dp), tint = tint)
        }
    }
}

/** The full checklist is optional, not a long inline list before the tools. */
@Composable
internal fun NarrationChecklistDialog(guide: NarrationGuideSession, onClose: () -> Unit,
    onSelect: (NarrationGuideStep) -> Unit, onReset: () -> Unit) {
    AlertDialog(onDismissRequest = onClose, title = { Text("Etapas da narração") }, text = {
        Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            NarrationGuideStep.entries.forEach { step ->
                val status = when (step) {
                    in guide.reviewed -> "Conferida"
                    in guide.skipped -> "Dispensada"
                    else -> "Pendente"
                }
                val icon = when (step) {
                    in guide.reviewed -> Icons.Default.CheckCircle
                    in guide.skipped -> Icons.Default.RemoveCircleOutline
                    else -> Icons.Default.RadioButtonUnchecked
                }
                TextButton(onClick = { onSelect(step) }, enabled = step.ordinal <= guide.step.ordinal ||
                    step in guide.reviewed || step in guide.skipped, modifier = Modifier.fillMaxWidth()) {
                    Icon(icon, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${step.ordinal + 1}. ${step.label}")
                        Text(if (step == guide.step) "$status · atual" else status,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("O progresso conta as etapas conferidas ou dispensadas. Reconfira depois de editar.",
                style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Fechar") } },
        dismissButton = { TextButton(onClick = onReset) { Text("Reiniciar checklist") } })
}

@Composable
internal fun NarrationModeHelpDialog(onClose: () -> Unit) {
    AlertDialog(onDismissRequest = onClose, title = { Text("Como narrar um vídeo") }, text = {
        Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("No modo guiado, abra a ferramenta, confira o resultado e confirme a etapa. Use Etapas para retornar às já visitadas.")
            Text("Ferramentas livres mostra todos os atalhos. O cursor recolhível define a referência para imagens, diário e áudio.")
            Text("Na mixagem, legendas finais ou exportação, abra Prévia do vídeo narrado para conferir o projeto sem editar. O cursor acompanha a reprodução.")
            Text("Use Etapas → Reiniciar checklist após grandes alterações. Antes de exportar, confira o relatório local de narração.")
            Text("Abrir a central não chama a API. O checklist é manual, não comprova exportação e não substitui o salvamento do projeto.")
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Entendi") } })
}
