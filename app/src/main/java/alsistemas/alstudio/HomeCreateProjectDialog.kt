package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Entrada única; os três destinos reutilizam os fluxos existentes, sem criar projeto antecipadamente. */
@Composable internal fun HomeCreateProjectDialog(onDismiss: () -> Unit, onVideo: () -> Unit,
    onCompilation: () -> Unit, onNarration: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Novo projeto") }, text = {
        Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Escolha o tipo de produção", style = MaterialTheme.typography.bodyMedium)
            ItemCard(Icons.Default.Movie, "Edição de vídeo", "Edite vídeos e fotos no editor.", onClick = onVideo)
            ItemCard(Icons.Default.MovieCreation, "Compilação", "Reúna vídeos em uma produção horizontal.", onClick = onCompilation)
            ItemCard(Icons.Default.RecordVoiceOver, "Vídeo narrado", "Crie ou retome um projeto com roteiro e narração.", onClick = onNarration)
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
