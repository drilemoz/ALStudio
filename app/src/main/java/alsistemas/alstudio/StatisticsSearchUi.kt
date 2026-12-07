package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable internal fun StatsSearchDialog(profiles: List<StatsProfile>, onDismiss: () -> Unit, onManual: (StatsPlatform) -> Unit) {
    val context = LocalContext.current
    val client = remember(context) { StatisticsSearchClient(context) }
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf(profiles.first()) }
    var mode by remember { mutableStateOf(StatsCollectionMode.URL) }
    var model by remember { mutableStateOf(StatsSearchPolicy.DEFAULT_MODEL) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<StatsSearchResult?>(null) }
    var job by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    DisposableEffect(client) { onDispose { job?.cancel(); client.cancel() } }
    fun open(url: String) { if (StatsSearchPolicy.safeUrl(url)) runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }
    AlertDialog(onDismissRequest = { if (!busy) onDismiss() }, title = { Text("Coleta pública Gemini") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Selecione um perfil e o método de coleta. Será enviada uma solicitação com a chave Gemini ativa. Nenhuma consulta adicional será feita automaticamente.")
            if (profiles.size > 1) profiles.forEach { p ->
                Row { RadioButton(selected = profile == p, onClick = { profile = p; result = null; status = "" }, enabled = !busy); Text(p.platform.label + " · " + p.name, Modifier.padding(top = 12.dp)) }
            }
            Text(profile.url, style = MaterialTheme.typography.bodySmall)
            Text("Método de coleta")
            StatsCollectionMode.entries.forEach { m ->
                Row { RadioButton(selected = mode == m, onClick = { mode = m; result = null; status = "" }, enabled = !busy); Text(m.label, Modifier.padding(top = 12.dp)) }
            }
            Text(if (mode == StatsCollectionMode.URL) "URL Context: consulta o link cadastrado. Pode usar cache, falhar em páginas protegidas e consumir tokens do conteúdo lido." else "Google Search: pesquisa pública. Pode haver cobrança de tokens e de buscas; uma solicitação pode gerar várias buscas.", style = MaterialTheme.typography.bodySmall)
            Text("Modelo de coleta")
            StatsSearchPolicy.models.forEach { m ->
                Row { RadioButton(selected = model == m, onClick = { model = m; result = null; status = "" }, enabled = !busy); Text(m, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodySmall) }
            }
            TextButton(onClick = { open("https://ai.google.dev/gemini-api/docs/pricing") }) { Text("Consultar preços e cotas") }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
            result?.let { r ->
                HorizontalDivider()
                Text("Coleta provisória • ${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(r.at))}")
                Text("Confira a identidade, a data e os números nas fontes. Nenhuma métrica será salva automaticamente.")
                Text(r.text)
                Text(if (r.mode == StatsCollectionMode.URL) "Leitura do link confirmada pela API" else "Fontes retornadas pelo Google Search")
                r.sources.forEach { s -> TextButton(onClick = { open(s.url) }) { Text(s.title) } }
                r.suggestions?.let { html ->
                    key(html) {
                        AndroidView(factory = { ctx -> WebView(ctx).apply {
                            settings.javaScriptEnabled = false
                            settings.allowFileAccess = false; settings.allowContentAccess = false
                            settings.blockNetworkLoads = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                    open(request.url.toString()); return true
                                }
                            }
                            loadDataWithBaseURL("https://www.google.com/", html, "text/html", "UTF-8", null)
                        } }, modifier = Modifier.fillMaxWidth().height(115.dp), onRelease = { it.destroy() })
                    }
                }
                Text("Consumo: ${r.tokens?.let { "$it tokens" } ?: "não informado"}. O valor cobrado não é calculado pelo app.", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { onManual(profile.platform) }, modifier = Modifier.fillMaxWidth()) { Text("Registrar números conferidos manualmente") }
            }
        }
    }, confirmButton = { TextButton(enabled = !busy, onClick = {
        busy = true; result = null; status = "Pesquisando…"
        job = scope.launch {
            try { result = client.search(profile, model, mode) { ms -> status = "Aguardando limite local: ${ms / 1000 + 1}s" }; status = "Pesquisa concluída." }
            catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { status = e.message?.takeIf { it.startsWith("Gemini") || it.startsWith("Configure") || it.startsWith("Modelo") || it.startsWith("Chave") || it.startsWith("Limite") || it.startsWith("Falha do serviço") || it.startsWith("Resposta") || it.startsWith("URL sem leitura") } ?: "Não foi possível concluir a pesquisa." }
            catch (_: Exception) { status = "Falha de rede ou resposta sem evidência suficiente. Confira a conexão e o modelo." }
            finally { busy = false }
        }
    }) { Text("Pesquisar") } }, dismissButton = { TextButton(onClick = { job?.cancel(); client.cancel(); onDismiss() }) { Text(if (busy) "Cancelar" else "Fechar") } })
}
