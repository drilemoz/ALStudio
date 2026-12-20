package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.net.Uri

/** Os modelos são referências reutilizáveis; cada projeto recebe seus próprios clipes. */
@Composable
internal fun CompilationBookendsDialog(
    intro: String, outro: String, includeIntro: Boolean, includeOutro: Boolean,
    onIntro: (Boolean) -> Unit, onOutro: (Boolean) -> Unit,
    choose: (Boolean) -> Unit, clear: (Boolean) -> Unit,
    onContinue: () -> Unit, onCancel: () -> Unit, standardEnding: Boolean = false
) {
    AlertDialog(onDismissRequest = onCancel, title = { Text("Abertura e encerramento") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Escolha vídeos reutilizáveis para a identidade do canal. Ambos são opcionais.")
                BookendRow("Introdução", intro, includeIntro, onIntro, { choose(true) }, { clear(true) })
                HorizontalDivider()
                if (standardEnding) Text("O vídeo final escolhido em Novo projeto substitui o encerramento desta compilação.")
                else BookendRow("Encerramento", outro, includeOutro, onOutro, { choose(false) }, { clear(false) })
                Text("A duração na galeria considera somente os vídeos selecionados. Os modelos entram no editor como clipes normais.", style = MaterialTheme.typography.bodySmall)
            }
        }, confirmButton = { TextButton(onClick = onContinue) { Text("Selecionar vídeos") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancelar") } })
}

@Composable
private fun BookendRow(label: String, uri: String, included: Boolean, onIncluded: (Boolean) -> Unit,
                       choose: () -> Unit, clear: () -> Unit) {
    val context = LocalContext.current
    val name = androidx.compose.runtime.remember(uri, context) {
        if (uri.isBlank()) "Nenhum vídeo" else runCatching { mediaName(context, Uri.parse(uri)) }.getOrDefault("Vídeo salvo")
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = included && uri.isNotBlank(), onCheckedChange = onIncluded, enabled = uri.isNotBlank())
            Column(Modifier.weight(1f)) { Text(label); Text(name, style = MaterialTheme.typography.bodySmall, maxLines = 2) }
        }
        Row {
            TextButton(onClick = choose) { Text(if (uri.isBlank()) "Escolher" else "Trocar") }
            if (uri.isNotBlank()) TextButton(onClick = clear) { Text("Remover modelo") }
        }
    }
}
