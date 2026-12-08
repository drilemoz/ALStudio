package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable internal fun ChannelReportDialog(account: String, platform: StatsPlatform, rows: List<StatsSnapshot>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val client = remember(context) { GeminiVideoCaptionClient(context) }
    var job by remember { mutableStateOf<Job?>(null) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }
    var days by remember { mutableIntStateOf(28) }
    var exact by remember(rows) { mutableStateOf(false) }
    var goal by remember { mutableStateOf("") }
    var strategy by remember { mutableStateOf(ChannelStrategy.GROWTH) }
    var model by remember { mutableStateOf(StatsSearchPolicy.DEFAULT_MODEL) }
    var confirm by remember { mutableStateOf(false) }
    val now = remember { System.currentTimeMillis() }
    val manual = remember(rows, days, account, platform) { ChannelReportRules.points(rows, account, platform, now, days) }
    val audience = manual.map { StatsHistoryPoint(it.recordedAt, it.audience) }
    val views = manual.map { StatsHistoryPoint(it.recordedAt, it.views) }
    DisposableEffect(client) { onDispose { job?.cancel(); client.cancel() } }
    StatsCompactDialog("Relatórios inteligentes", onDismiss = { job?.cancel(); client.cancel(); onDismiss() }, busy = busy,
        help = {
            Text("Relatório local: somente registros manuais de origem independente, exatos e cumulativos. Capturas e dados oficiais de API não participam. O Gemini recebe apenas uma instrução genérica do objetivo escolhido, nunca as métricas, dados do canal ou comentários. A chave Gemini ativa autentica a requisição, sem entrar no texto enviado.")
            Text("Os cálculos comparam os dois últimos pontos válidos de cada métrica, não representam todo o período. Metas ficam apenas nesta janela. Estratégias de IA são sugestões, não diagnóstico de desempenho.")
        }, footer = { if (busy) TextButton(onClick = { job?.cancel(); client.cancel(); status = "Cancelado. Confira o consumo antes de repetir." }) { Text("Cancelar") } }) {
        Text("${platform.label} • relatório local", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(7, 28, 90).forEach { period -> FilterChip(days == period, { days = period; exact = false }, { Text("$period dias") }) }
        }
        Text("${manual.size} registros manuais no intervalo. A origem e precisão dos números antigos não são verificadas pelo app.", style = MaterialTheme.typography.bodySmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = exact, onCheckedChange = { exact = it })
            Text("Confirmo que estes registros são exatos, cumulativos e obtidos independentemente das APIs e capturas.", style = MaterialTheme.typography.bodySmall)
        }
        if (exact) {
            HistoryComparison(platform.audienceLabel.replaceFirstChar { it.uppercase() }, StatisticsHistoryRules.compare(audience))
            HistoryComparison("Visualizações", StatisticsHistoryRules.compare(views))
            OutlinedTextField(goal, { goal = it.filter(Char::isDigit).take(19) }, label = { Text("Meta de ${platform.audienceLabel}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            val current = ChannelReportRules.latest(audience)
            val target = goal.toLongOrNull()?.takeIf { it > 0 }
            val remaining = ChannelReportRules.remaining(current?.value, target)
            if (goal.isNotBlank()) Text(when {
                target == null -> "Meta inválida."
                remaining == null -> "Sem valor atual comparável."
                remaining == 0L -> "Meta atingida no registro de ${statsDate(checkNotNull(current).recordedAt)}."
                else -> "Faltam ${statsNumber(remaining)} ${platform.audienceLabel} (registro de ${statsDate(checkNotNull(current).recordedAt)})."
            })
        } else Text("Cálculos desativados até confirmar a origem e a precisão. Dados arredondados, estimados ou indisponíveis não devem ser tratados como exatos.")
        HorizontalDivider()
        Text("Estratégia opcional • Gemini", fontWeight = FontWeight.SemiBold)
        Text("Sugestões gerais, sem análise das métricas do canal. Uma solicitação pode consumir cota ou gerar cobrança. Nenhuma pesquisa externa será acionada.", style = MaterialTheme.typography.bodySmall)
        ChannelStrategy.entries.forEach { item -> Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = strategy == item, onClick = { strategy = item; result = null; status = "" }, enabled = !busy)
            Text(item.label)
        } }
        StatsSearchPolicy.models.forEach { item -> Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = model == item, onClick = { model = item; result = null; status = "" }, enabled = !busy)
            Text(item, style = MaterialTheme.typography.bodySmall)
        } }
        Button(onClick = { confirm = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Revisar solicitação Gemini") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
        result?.let { Text("Sugestão da IA • confira antes de aplicar", fontWeight = FontWeight.SemiBold); SelectionContainer { Text(it) } }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Enviar ao Gemini?") }, text = {
        Text("Modelo: $model\n\n${strategy.prompt()}\n\nSomente este texto será enviado. Pode consumir cota. Não há tentativa automática.")
    }, confirmButton = { TextButton(onClick = {
        confirm = false; busy = true; result = null; status = "Preparando…"
        val selectedModel = model; val selectedStrategy = strategy
        job = scope.launch {
            try {
                val key = withContext(Dispatchers.IO) { GeminiCredentialStore(context).read() }
                    ?: error("Chave indisponível")
                GeminiLocalPacing(context).beforeRequest(selectedModel) { ms -> status = "Aguardando limite local: ${ms / 1000 + 1}s" }
                status = "Consultando Gemini…"
                result = client.generateChannelStrategy(key, selectedModel, selectedStrategy)
                status = "Sugestões recebidas. Consulte o monitor de uso Gemini."
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { status = "Não foi possível concluir. Confira a chave, modelo, conexão e cotas; verifique o consumo antes de tentar novamente." }
            finally { busy = false }
        }
    }) { Text("Enviar uma vez") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Voltar") } })
}

