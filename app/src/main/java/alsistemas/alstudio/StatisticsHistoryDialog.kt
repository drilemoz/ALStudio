package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

@Composable internal fun StatisticsHistoryDialog(brand: StatsBrand, rows: List<StatsSnapshot>,
    official: List<YouTubeMetrics>, initialPlatform: StatsPlatform, onDismiss: () -> Unit) {
    var platform by remember(brand.id) { mutableStateOf(initialPlatform) }
    var source by remember(brand.id) { mutableStateOf("manual") }
    var days by remember { mutableStateOf<Int?>(null) }
    var menu by remember { mutableStateOf(false) }
    val now = remember(rows, official, brand.id) { System.currentTimeMillis() }
    val manual = rows.filter { it.brandId == brand.id && it.platform == platform && it.source == source &&
        StatisticsHistoryRules.inWindow(it.recordedAt, now, days) }.sortedByDescending { it.recordedAt }
    val youtube = official.filter { it.channelId == brand.profiles[StatsPlatform.YOUTUBE]?.youtubeChannelId &&
        YouTubeHistoryRules.fresh(it.recordedAt, now) && StatisticsHistoryRules.inWindow(it.recordedAt, now, days) }
        .sortedByDescending { it.recordedAt }
    StatsCompactDialog("Histórico de estatísticas", onDismiss, help = {
        Text("Compare os dois registros válidos mais recentes de cada métrica na mesma plataforma, marca e origem. O período limita os registros exibidos; não estima dias sem coleta. Base zero não tem percentual; horários conflitantes não são comparados.")
        Text("Dados oficiais do YouTube são apresentados como retornados pela API, sem novos indicadores derivados. Relatórios privados, Facebook e TikTok permanecem temporários nas respectivas telas.")
    }) {
        Text(brand.name, fontWeight = FontWeight.SemiBold)
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) { Text(platform.label + " ▾") }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                StatsPlatform.entries.forEach { item -> DropdownMenuItem(text = { Text(item.label) }, onClick = {
                    platform = item; if (item != StatsPlatform.YOUTUBE && source == "api") source = "manual"; menu = false
                }) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(source == "manual", { source = "manual" }, { Text("Manual") }, modifier = Modifier.weight(1f))
            FilterChip(source == "capture", { source = "capture" }, { Text("Capturas") }, modifier = Modifier.weight(1f))
            if (platform == StatsPlatform.YOUTUBE) FilterChip(source == "api", { source = "api" }, { Text("API") }, modifier = Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(7, 28, null).forEach { period -> FilterChip(days == period, { days = period },
                { Text(period?.let { "$it dias" } ?: "Todos") }, modifier = Modifier.weight(1f)) }
        }
        Text(brand.profiles[platform]?.name ?: "Perfil não cadastrado", style = MaterialTheme.typography.bodySmall)
        if (source == "api") {
            Text("YouTube Data API • ${youtube.size} coletas • até 30 dias", style = MaterialTheme.typography.labelMedium)
            Text("Inscritos públicos arredondados; valores oficiais sem cálculos derivados.", style = MaterialTheme.typography.bodySmall)
            if (youtube.isEmpty()) Text("Nenhuma coleta oficial no período.")
            youtube.forEach { row -> HistoryRecord(row.recordedAt, row.subscribers, row.views, platform, "API oficial", row.videos) }
        } else {
            Text("${manual.size} registros • ${if (source == "capture") "Capturas revisadas" else "Informados manualmente"}", style = MaterialTheme.typography.labelMedium)
            HistoryComparison(platform.audienceLabel.replaceFirstChar { it.uppercase() }, StatisticsHistoryRules.compare(manual.map { StatsHistoryPoint(it.recordedAt, it.audience) }))
            HistoryComparison("Visualizações", StatisticsHistoryRules.compare(manual.map { StatsHistoryPoint(it.recordedAt, it.views) }))
            HorizontalDivider()
            Text("Coletas • mais recentes primeiro", fontWeight = FontWeight.SemiBold)
            if (manual.isEmpty()) Text("Nenhum registro desta origem no período.")
            manual.forEach { row -> HistoryRecord(row.recordedAt, row.audience, row.views, platform, if (source == "capture") "Captura revisada" else "Manual") }
        }
    }
}

@Composable private fun HistoryComparison(label: String, change: StatsHistoryChange?) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, fontWeight = FontWeight.SemiBold)
            if (change == null) Text("Dois registros comparáveis necessários.", style = MaterialTheme.typography.bodySmall)
            else {
                Text("${statsNumber(change.previous.value)} → ${statsNumber(change.current.value)}", style = MaterialTheme.typography.titleMedium)
                val sign = if (change.difference > 0) "+" else ""
                val percentage = change.percent?.let { (if (it.signum() > 0) "+" else "") + NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 }.format(it) + "%" } ?: "percentual indisponível (base zero)"
                Text("$sign${statsNumber(change.difference)} • $percentage", fontWeight = FontWeight.Medium)
                Text("${statsDate(change.previous.recordedAt)} → ${statsDate(change.current.recordedAt)}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable private fun HistoryRecord(time: Long, audience: Long?, views: Long?, platform: StatsPlatform, source: String, videos: Long? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(statsDate(time), fontWeight = FontWeight.Medium)
            Text(source, style = MaterialTheme.typography.labelSmall)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${statsNumber(audience)} ${platform.audienceLabel}", style = MaterialTheme.typography.bodySmall)
            Text("${statsNumber(views)} views", style = MaterialTheme.typography.bodySmall)
            if (source == "API oficial") Text("${statsNumber(videos)} vídeos", style = MaterialTheme.typography.labelSmall)
        }
    }
    HorizontalDivider()
}
