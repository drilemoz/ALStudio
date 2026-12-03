package alsistemas.uaicortes.music

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

private val statsLocale = Locale.forLanguageTag("pt-BR")
private fun storageLabel(bytes: Long): String {
    val unit = when { bytes >= 1_000_000_000_000L -> 1_000_000_000_000L to "TB"; bytes >= 1_000_000_000L -> 1_000_000_000L to "GB"; bytes >= 1_000_000L -> 1_000_000L to "MB"; bytes >= 1000L -> 1000L to "kB"; else -> 1L to "B" }
    return String.format(statsLocale,"%.2f %s",bytes.toDouble()/unit.first,unit.second)
}
private fun durationLabel(ms: Long): String = "${ms/3600000}h ${ms/60000%60}min"

@Composable
private fun StatisticMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier,shape=MaterialTheme.shapes.medium,color=MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Text(label,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
        }
    }
}
@Composable
private fun StatisticsChart(title: String, data: List<StatisticsBucket>, total: Int, limit: Int = 12) {
    if(data.isEmpty()) return
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            data.take(limit).forEach { bucket ->
                val fraction=if(total > 0) (bucket.count.toFloat()/total).coerceIn(0f,1f) else 0f
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text(bucket.label,Modifier.weight(1f),style=MaterialTheme.typography.bodyMedium)
                    Text("${bucket.count} · ${String.format(statsLocale,"%.1f%%",fraction*100)}",style=MaterialTheme.typography.labelMedium)
                }
                LinearProgressIndicator(progress={ fraction },modifier=Modifier.fillMaxWidth().height(6.dp))
            }
            if(data.size>limit) Text("Exibindo $limit de ${data.size} categorias · percentuais sobre toda a biblioteca.",style=MaterialTheme.typography.bodySmall)
        }
    }
}
internal fun LazyListScope.statisticsContent(stats: LibraryStatistics, technical: TechnicalStatistics?, stale: Boolean,
    scanning: Boolean, canScan: Boolean, progress: Int, onScan: () -> Unit, onCancel: () -> Unit, onBack: () -> Unit) {
    item { TextButton(onClick=onBack) { Text("Voltar ao início") } }
    if(stale) item { Text("O índice pode estar desatualizado. Atualize a biblioteca antes da análise técnica.",color=MaterialTheme.colorScheme.error) }
    if(stats.total==0) { item { Text("Nenhuma música no índice. Selecione ou atualize a biblioteca.") }; return }
    item {
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("Visão geral",style=MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { StatisticMetric("Músicas",stats.total.toString(),Modifier.weight(1f)); StatisticMetric("Armazenamento conhecido",storageLabel(stats.bytes),Modifier.weight(1f)) }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { StatisticMetric("Artistas identificados",stats.artistCount.toString(),Modifier.weight(1f)); StatisticMetric("Álbuns identificados",stats.albumCount.toString(),Modifier.weight(1f)) }
            StatisticMetric("Duração conhecida",durationLabel(stats.durationMs),Modifier.fillMaxWidth())
            Text("${stats.unknownSize} sem tamanho · ${stats.unknownDuration} sem duração · ${stats.unknownArtist} sem artista · ${stats.unknownAlbum} sem identificação completa do álbum.",style=MaterialTheme.typography.bodySmall)
            Text("Dados da lista indexada. Álbuns agrupados por artista, título e ano; grafias diferentes são contadas separadamente.",style=MaterialTheme.typography.bodySmall)
        }
    }
    item { StatisticsChart("Formatos (extensão)",stats.formats,stats.total) }
    item { StatisticsChart("Décadas (ano da tag)",stats.decades,stats.total,30) }
    item { StatisticsChart("Artistas mais presentes",stats.artists,stats.total,10) }
    item { StatisticsChart("Álbuns mais presentes",stats.albums,stats.total,10) }
    item {
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("Perfil técnico",style=MaterialTheme.typography.titleMedium)
                Text("Consulta opcional dos fluxos de áudio, sem decodificação ou alteração. Bitrate e formato não comprovam qualidade sonora.",style=MaterialTheme.typography.bodySmall)
                if(scanning) {
                    Text("$progress de ${stats.total} arquivos")
                    LinearProgressIndicator(progress={ (progress.toFloat()/stats.total).coerceIn(0f,1f) },modifier=Modifier.fillMaxWidth())
                    OutlinedButton(onClick=onCancel,modifier=Modifier.fillMaxWidth()) { Text("Cancelar análise") }
                } else Button(onClick=onScan,enabled=canScan,modifier=Modifier.fillMaxWidth()) { Text(if(technical==null) "Analisar dados técnicos" else "Analisar novamente") }
                if(technical!=null) Text("${technical.readable} de ${technical.total} fluxos identificados. Campos indisponíveis aparecem como desconhecidos.",style=MaterialTheme.typography.bodySmall)
            }
        }
    }
    technical?.let { report ->
        item { StatisticsChart("Codecs",report.codecs,report.total) }
        item { StatisticsChart("Tipos de compressão",report.compression,report.total) }
        item { StatisticsChart("Bitrate informado",report.bitrates,report.total) }
        item { StatisticsChart("Frequência de amostragem",report.sampleRates,report.total) }
        item { StatisticsChart("Canais",report.channels,report.total) }
    }
}
