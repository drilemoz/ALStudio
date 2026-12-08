package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable internal fun YouTubeMetricsDialog(profile: StatsProfile, onDismiss: () -> Unit,
    onSettings: () -> Unit, onSave: suspend (YouTubeMetrics) -> Unit) {
    val context = LocalContext.current
    val credentials = remember(context) { YouTubeCredentialStore(context) }
    val client = remember(context) { YouTubeApiClient(context) }
    val scope = rememberCoroutineScope()
    val filter = YouTubeApiRules.channel(profile.youtubeChannelId ?: profile.url)
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<YouTubeMetrics?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var hasKey by remember { mutableStateOf(false) }
    LaunchedEffect(credentials) {
        try { hasKey = withContext(Dispatchers.IO) { credentials.hasKey() } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível acessar a chave salva." }
    }
    fun action(block: suspend () -> Unit) {
        if (busy) return
        busy = true; error = null
        scope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: IllegalArgumentException) { error = e.message ?: "Não foi possível vincular o canal." }
            catch (e: IllegalStateException) { error = e.message ?: "Falha na coleta." }
            catch (_: Exception) { error = "Não foi possível concluir a operação." }
            finally { busy = false }
        }
    }
    StatsCompactDialog("Atualizar YouTube", onDismiss, busy, help = {
        Text("Consulta pública pela YouTube Data API v3, sem Gemini. Histórico temporário de até 30 dias; o horário é o da consulta, não da atualização dos servidores. Inscritos públicos podem ser arredondados ou indisponíveis. A primeira coleta confirma o canal.")
    }, footer = {
        TextButton(onClick = onDismiss, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Fechar") }
        Button(onClick = { val m = result ?: return@Button; action { onSave(m) } }, enabled = !busy && result != null, modifier = Modifier.weight(1f)) { Text("Confirmar e salvar") }
    }) {
            Text(profile.name, fontWeight = FontWeight.Bold)
            Text(profile.youtubeChannelId ?: profile.url, style = MaterialTheme.typography.bodySmall)
            Text("Inscritos • visualizações • vídeos públicos", style = MaterialTheme.typography.bodySmall)
            if (filter == null) Text("Link não suportado pela Data API. Use um endereço /@canal, /channel/UC… ou /user/ válido.", color = MaterialTheme.colorScheme.error)
            if (!hasKey) OutlinedButton(onClick = onSettings, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Configurar chave YouTube") }
            Button(onClick = {
                val selected = filter ?: return@Button
                result = null
                action { result = withContext(Dispatchers.IO) { client.collect(credentials.read() ?: error("Cadastre uma chave YouTube."), selected) } }
            }, enabled = !busy && hasKey && filter != null, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Processando…" else "Consultar API oficial") }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            result?.let { m ->
                HorizontalDivider()
                Text(m.title, fontWeight = FontWeight.Bold)
                Text("ID: ${m.channelId}", style = MaterialTheme.typography.bodySmall)
                Text("Inscritos: ${statsNumber(m.subscribers)} (contagem pública arredondada)\nVisualizações: ${statsNumber(m.views)}\nVídeos públicos: ${statsNumber(m.videos)}")
                Text("Consulta: ${statsDate(m.recordedAt)} • — significa indisponível.", style = MaterialTheme.typography.bodySmall)
                Text(if (profile.youtubeChannelId == null) "Ao salvar, você confirma a identidade do canal e vincula seu ID estável à marca. Os registros manuais anteriores permanecem separados." else "A coleta será adicionada ao histórico oficial deste canal.")
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
