package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun NarrationDuckingControls(project: VideoProject, update: (VideoProject) -> Unit) {
    AudioTrackCard {
        Text("Som ambiente durante narração", style = MaterialTheme.typography.titleSmall)
        Text("${project.narrationDuckingPercent}% do volume original · apenas vídeo principal",
            style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(10, 25, 40, 100).forEach { value ->
                FilterChip(selected = project.narrationDuckingPercent == value,
                    onClick = { update(project.copy(narrationDuckingPercent = value)) },
                    label = { Text("$value%") })
            }
        }
        Text("100% desliga a redução. Ajuste cada faixa pelo botão de volume. A dublagem de legendas mantém a regra própria.",
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun NarrationTrackControl(track: AudioTrack, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Tratar como narração", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Switch(checked = track.narration, onCheckedChange = change)
    }
}
