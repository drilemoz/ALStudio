package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun VoiceDownloadStatus(showFinished: Boolean = false) {
    val state by VoiceModelDownloads.state.collectAsState()
    if (state.model == null || (!state.active && !showFinished)) return
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("${state.model?.label} · ${state.status}", style = MaterialTheme.typography.bodySmall)
        if (state.active) {
            val percent = Regex("(\\d+)%").find(state.status)?.groupValues?.get(1)?.toIntOrNull()
            if (percent != null) LinearProgressIndicator(progress = { percent.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth())
            else LinearProgressIndicator(Modifier.fillMaxWidth())
            TextButton(onClick = { VoiceModelDownloads.cancel() }, enabled = !state.status.startsWith("Cancelando")) { Text("Cancelar download") }
        }
    }
}
