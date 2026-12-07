package alsistemas.alstudio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private fun statsNumber(value: Long?): String = value?.let { NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(it) } ?: "—"
private fun statsDate(time: Long): String = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale("pt", "BR")).format(Date(time))

@Composable internal fun StatisticsScreen(onTab: (String) -> Unit, openGemini: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { StatisticsStore(context) }
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf(emptyList<StatsSnapshot>()) }
    var ready by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var tutorial by rememberSaveable { mutableStateOf(false) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    var chartName by rememberSaveable { mutableStateOf(StatsPlatform.YOUTUBE.name) }
    var busy by remember { mutableStateOf(false) }
    var chartMenu by remember { mutableStateOf(false) }
    LaunchedEffect(store) {
        try { rows = withContext(Dispatchers.IO) { store.load() }; ready = true }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível ler os registros. Nenhum dado será sobrescrito." }
    }
    val latest = rows.groupBy { it.platform }.mapValues { (_, list) -> list.maxByOrNull { it.recordedAt }!! }
    val audiences = latest.values.mapNotNull { it.audience }
    val views = latest.values.mapNotNull { it.views }
    // Soma apenas números informados, com cobertura explícita. Não equivale a público único.
    fun total(values: List<Long>): String = if (values.isEmpty()) "—" else
        NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(values.fold(java.math.BigInteger.ZERO) { acc, n -> acc + java.math.BigInteger.valueOf(n) })
    val chartPlatform = StatsPlatform.valueOf(chartName)
    val points = rows.filter { it.platform == chartPlatform && it.views != null }.sortedBy { it.recordedAt }.takeLast(14)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Estatísticas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { tutorial = true }) { Icon(Icons.Default.HelpOutline, "Tutorial de APIs") }
                IconButton(onClick = openGemini) { Icon(Icons.Default.Settings, "Configurar Gemini") }
            }
            Text("Central de monitoramento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Dados manuais • coleta online em preparação", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = ALStudioShapes.card) {
                Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Atualizar todos os canais")
            }
            Text("A atualização por API será liberada após o cadastro e a integração dos canais. Toque numa plataforma para registrar dados manualmente.", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatsMetricCard("Seguidores e inscritos", total(audiences), "${audiences.size}/5 plataformas", Modifier.weight(1f))
                StatsMetricCard("Visualizações", total(views), "${views.size}/5 plataformas", Modifier.weight(1f))
            }
            Text("Somas dos últimos registros cumulativos disponíveis; datas podem diferir e públicos podem se sobrepor.", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Evolução das visualizações", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Box {
                    TextButton(onClick = { chartMenu = true }) { Text(chartPlatform.label); Icon(Icons.Default.ExpandMore, "Trocar plataforma") }
                    DropdownMenu(expanded = chartMenu, onDismissRequest = { chartMenu = false }) {
                        StatsPlatform.entries.forEach { platform -> DropdownMenuItem(text = { Text(platform.label) }, onClick = { chartName = platform.name; chartMenu = false }) }
                    }
                }
            }
            if (points.size < 2) {
                OutlinedCard(Modifier.fillMaxWidth()) { Box(Modifier.fillMaxWidth().heightIn(min = 115.dp).padding(14.dp), contentAlignment = Alignment.Center) {
                    Text("${chartPlatform.label}: registre pelo menos dois totais de visualizações para exibir o gráfico.", style = MaterialTheme.typography.bodySmall)
                } }
            } else {
                StatsLineChart(points)
                Text("${statsDate(points.first().recordedAt)} → ${statsDate(points.last().recordedAt)} • ${points.size} registros", style = MaterialTheme.typography.bodySmall)
            }
            Text("Minhas plataformas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            StatsPlatform.entries.forEach { platform ->
                val snapshot = latest[platform]
                Surface(onClick = { selectedName = platform.name }, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(43.dp).background(Color(platform.color), ALStudioShapes.card), contentAlignment = Alignment.Center) {
                            Text(platform.symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(platform.label, fontWeight = FontWeight.SemiBold)
                            Text("${statsNumber(snapshot?.audience)} ${platform.audienceLabel}", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${statsNumber(snapshot?.views)} views", style = MaterialTheme.typography.bodyMedium)
                            Text(if (snapshot == null) "Registrar dados" else "Ver detalhes", style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.Default.ChevronRight, null)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Blue)
                        Text("Análise Gemini", fontWeight = FontWeight.Bold)
                    }
                    Text("Identifique vídeos em crescimento, tendências e oportunidades após a coleta validada.", style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Gerar relatório inteligente") }
                    Text("Integração de análise ainda não disponível.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { tutorial = true }, modifier = Modifier.fillMaxWidth()) { Text("Como obter as APIs") }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        MainNav("statistics", onTab)
    }
    if (tutorial) StatisticsApiGuide(onDismiss = { tutorial = false }, openGemini = { tutorial = false; openGemini() })
    selectedName?.let { name ->
        val platform = StatsPlatform.valueOf(name)
        StatsEntryDialog(platform, latest[platform], ready && !busy, busy, error,
            onDismiss = { if (!busy) selectedName = null }, onSave = { audience, count ->
                if (ready && !busy) {
                    busy = true
                    scope.launch {
                        try {
                            rows = withContext(Dispatchers.IO) { store.append(StatsSnapshot(platform, System.currentTimeMillis(), audience, count)) }
                            chartName = platform.name; selectedName = null; error = null
                        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                        catch (_: Exception) { error = "Não foi possível salvar o registro. Tente novamente." }
                        finally { busy = false }
                    }
                }
            })
    }
}

@Composable private fun StatsMetricCard(label: String, value: String, coverage: String, modifier: Modifier) {
    OutlinedCard(modifier) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(coverage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable private fun StatsLineChart(points: List<StatsSnapshot>) {
    val min = points.minOf { it.views!! }; val max = points.maxOf { it.views!! }
    val start = points.first().recordedAt; val end = points.last().recordedAt
    val grid = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(115.dp).padding(8.dp)) {
        repeat(4) { i -> val y = size.height * i / 3f; drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx()) }
        val positions = points.mapIndexed { index, p ->
            val x = if (end == start) index.toFloat() / (points.size - 1) else ((p.recordedAt - start).toDouble() / (end - start)).toFloat()
            val y = if (max == min) .5f else 1f - ((p.views!! - min).toDouble() / (max - min)).toFloat()
            Offset(x * size.width, y * size.height)
        }
        positions.zipWithNext().forEach { (a, b) -> drawLine(Blue, a, b, strokeWidth = 3.dp.toPx()) }
        positions.forEach { drawCircle(Blue, 3.dp.toPx(), it) }
    }
    Text("Mín.: ${statsNumber(min)} • Máx.: ${statsNumber(max)}", style = MaterialTheme.typography.labelSmall)
}

@Composable private fun StatsEntryDialog(platform: StatsPlatform, last: StatsSnapshot?, enabled: Boolean, busy: Boolean,
    error: String?, onDismiss: () -> Unit, onSave: (Long?, Long?) -> Unit) {
    var audience by rememberSaveable(platform.name) { mutableStateOf("") }
    var views by rememberSaveable(platform.name) { mutableStateOf("") }
    val a = audience.toLongOrNull(); val v = views.toLongOrNull()
    val valid = (audience.isEmpty() || a != null) && (views.isEmpty() || v != null) && (a != null || v != null)
    AlertDialog(onDismissRequest = onDismiss, title = { Text(platform.label) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            last?.let { Text("Último registro manual: ${statsDate(it.recordedAt)}\n${statsNumber(it.audience)} ${platform.audienceLabel} • ${statsNumber(it.views)} views") }
            Text("Informe apenas totais cumulativos do canal, sem abreviações nem períodos de 7/28 dias. Deixe vazio quando não souber. O horário salvo será o do registro.")
            OutlinedTextField(audience, { if (it.length <= 19 && it.all { c -> c in '0'..'9' }) audience = it }, label = { Text(if (platform == StatsPlatform.YOUTUBE) "Inscritos" else "Seguidores") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !busy)
            OutlinedTextField(views, { if (it.length <= 19 && it.all { c -> c in '0'..'9' }) views = it }, label = { Text("Visualizações totais") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !busy)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(onClick = { onSave(a, v) }, enabled = enabled && valid) { Text(if (busy) "Salvando…" else "Salvar registro") } }, dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } })
}
