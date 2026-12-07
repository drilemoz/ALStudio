package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun NarrationPreflightDialog(result: NarrationPreflight.Result, subtitleCount: Int, onClose: () -> Unit) {
    AlertDialog(onDismissRequest = onClose, title = { Text("Verificação da narração") }, text = {
        Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Duração do projeto: ${formatMs(result.totalMs)}")
            Text("Faixas narradas ativas: ${result.activeCount}")
            Text("Tempo coberto por faixas narradas: ${formatMs(result.coveredMs)} (${result.coveragePercent}%)")
            if (result.totalMs > 0L) LinearProgressIndicator(progress = { result.coveragePercent / 100f }, modifier = Modifier.fillMaxWidth())
            if (result.activeCount == 0) Text("Nenhuma faixa narrada ativa pelos metadados.", color = MaterialTheme.colorScheme.error)
            if (result.inactiveCount > 0) Text("${result.inactiveCount} faixa(s) sem volume, janela válida ou vínculo resolvido. Confira no painel de áudio.")
            if (result.clippedCount > 0) Text("${result.clippedCount} faixa(s) ultrapassam o fim do projeto. Confira os recortes antes de exportar.")
            Text(if (subtitleCount > 0) "Legendas no projeto: $subtitleCount (inclui as de origem)." else "Sem legendas no projeto. Esta etapa é opcional.")
            Text("A cobertura considera intervalos, inclusive silêncios internos. Não verifica arquivos, pronúncia, sincronismo ou o MP4 final. Confira a prévia e um trecho renderizado.", style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Fechar") } })
}
