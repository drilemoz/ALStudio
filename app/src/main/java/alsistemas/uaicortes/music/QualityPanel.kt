package alsistemas.uaicortes.music

import alsistemas.uaicortes.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import android.net.Uri
import android.provider.DocumentsContract

internal fun libraryQuality(songs: List<Song>, root: Uri?, pattern: OrganizationRules.Compiled?): QualityReport {
    val rootId = root?.takeIf { it.authority == UndoRules.LOCAL }?.let { runCatching { DocumentsContract.getTreeDocumentId(it) }.getOrNull() }
    return QualityRules.report(songs.map { song ->
        val values = OrganizationRules.Values(song.title, song.artist, song.album, song.year, song.track, song.genre, song.original)
        val proposedName = pattern?.let { runCatching { it.filename(values) }.getOrNull() }
        val expectedFolders = pattern?.let { runCatching { it.folderPath(values) }.getOrNull() }
        val actualFolders = if (rootId != null && song.uri.authority == UndoRules.LOCAL) runCatching {
            QualityRules.relativeFolders(rootId, DocumentsContract.getDocumentId(song.uri))
        }.getOrNull() else null
        QualityInput(song.uri.toString(), song.titleMissing || song.title.isBlank(), song.artistMissing || song.artist.isBlank(),
            song.album, song.year, song.genre, song.track, song.hasCover,
            proposedName?.let { it == song.original },
            if (actualFolders != null && expectedFolders != null) actualFolders == expectedFolders else null,
            song.title, song.artist, song.duration)
    })
}

internal fun LazyListScope.qualityContent(report: QualityReport, dirty: Boolean, loading: Boolean, patternAvailable: Boolean,
    duplicateCount: Int?, canScanDuplicates: Boolean, onFilter: (String) -> Unit, onReview: () -> Unit, onDuplicates: () -> Unit,
    canEdit: Boolean, canIdentify: Boolean, onTags: () -> Unit, onCovers: () -> Unit, onIdentify: () -> Unit, normalizationCount: Int, onNormalize: () -> Unit, onAlbumCovers: () -> Unit) {
    item {
        val colors = MaterialTheme.colorScheme
        Card(colors=CardDefaults.cardColors(containerColor=colors.primaryContainer,contentColor=colors.onPrimaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Text("Completude das informações",style=MaterialTheme.typography.titleMedium)
                Text(report.percent?.let { "$it%" } ?: "—",style=MaterialTheme.typography.headlineLarge)
                report.percent?.let { value -> LinearProgressIndicator(progress={value/100f},modifier=Modifier.fillMaxWidth(),color=colors.primary,trackColor=colors.surface) }
                Text("${report.total} músicas · ${report.priorityCount} com pendências prioritárias",style=MaterialTheme.typography.bodyMedium)
                Text("${report.reviewCount} com essenciais ausentes · ${report.unverifiedCovers} capas não verificadas",style=MaterialTheme.typography.bodySmall)
                Text("Título, artista, álbum e capas verificadas. Não mede a qualidade sonora nem confirma se as tags estão corretas.",style=MaterialTheme.typography.bodySmall)
                if(dirty) Text("Índice desatualizado. Atualize a biblioteca manualmente para revisar os números.",style=MaterialTheme.typography.bodySmall,color=colors.error)
                if(loading) Text("Biblioteca em atualização…",style=MaterialTheme.typography.bodySmall)
                else if(report.total==0) Text("Nenhuma música no índice. Selecione ou atualize uma biblioteca em Início.",style=MaterialTheme.typography.bodySmall)
                Button(onClick={onFilter(QualityIssue.PRIORITY)},enabled=report.priorityCount>0&&!loading,modifier=Modifier.fillMaxWidth()) { Text("Ver pendências prioritárias (${report.priorityCount})") }
                TextButton(onClick=onReview,enabled=report.reviewCount>0&&!loading,modifier=Modifier.fillMaxWidth()) { Text("Selecionar essenciais ausentes (${report.reviewCount})") }
            }
        }
    }
    item {
        Card {
            Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Text("Central de correções",style=MaterialTheme.typography.titleMedium)
                Text("Confira a seleção antes de gravar. Nenhuma alteração é automática.",style=MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick=onTags,enabled=canEdit&&!dirty&&!loading&&report.tagReviewCount>0,modifier=Modifier.fillMaxWidth()) { Text("Selecionar tags para revisar (${report.tagReviewCount})") }
                OutlinedButton(onClick=onCovers,enabled=canEdit&&!dirty&&!loading&&report.count(QualityIssue.COVER)>0,modifier=Modifier.fillMaxWidth()) { Text("Selecionar músicas sem capa (${report.count(QualityIssue.COVER)})") }
                OutlinedButton(onClick=onIdentify,enabled=canIdentify&&!dirty&&!loading&&report.reviewCount>0,modifier=Modifier.fillMaxWidth()) { Text("Identificar essenciais online") }
                OutlinedButton(onClick=onNormalize,modifier=Modifier.fillMaxWidth()) { Text("Padronizar artistas e álbuns ($normalizationCount)") }
                OutlinedButton(onClick=onAlbumCovers,modifier=Modifier.fillMaxWidth()) { Text("Central inteligente de capas") }
                if(dirty) Text("Atualize o índice para habilitar os atalhos.",style=MaterialTheme.typography.bodySmall)
            }
        }
    }
    item { Text("Informações essenciais",style=MaterialTheme.typography.titleMedium) }
    QualityIssue.essentials.forEach { issue -> item { QualityRow(issue.label,report.count(issue),!loading) { onFilter(issue.label) } } }
    if(report.count(QualityIssue.COVER_UNKNOWN)>0) item { QualityRow(QualityIssue.COVER_UNKNOWN.label,report.count(QualityIssue.COVER_UNKNOWN),!loading) { onFilter(QualityIssue.COVER_UNKNOWN.label) } }
    item { Text("Informações complementares",style=MaterialTheme.typography.titleMedium); Text("Não reduzem o indicador principal.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
    QualityIssue.optional.forEach { issue -> item { QualityRow(issue.label,report.count(issue),!loading) { onFilter(issue.label) } } }
    item { Text("Consistência das tags",style=MaterialTheme.typography.titleMedium); Text("Indícios para revisão, não erros confirmados. Não reduzem a completude.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
    QualityIssue.consistency.forEach { issue -> item { QualityRow(issue.label,report.count(issue),!loading) { onFilter(issue.label) } } }
    item { Text("Duplicatas",style=MaterialTheme.typography.titleMedium); Text("Mesmo título e artista normalizados, duração com diferença de até 2 segundos. Não confirma igualdade do áudio.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
    item { QualityRow(QualityIssue.POSSIBLE_DUPLICATE.label,report.count(QualityIssue.POSSIBLE_DUPLICATE),!loading) { onFilter(QualityIssue.POSSIBLE_DUPLICATE.label) } }
    item { Text("Organização dos arquivos",style=MaterialTheme.typography.titleMedium); Text(if(patternAvailable) "Comparação com o padrão escolhido em Organizar. Divergências são apenas sugestões." else "Configure um padrão válido em Organizar.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
    QualityIssue.organization.forEach { issue -> item { QualityRow(issue.label,report.count(issue),!loading&&patternAvailable) { onFilter(issue.label) } } }
    if(patternAvailable && report.count(QualityIssue.FOLDER_UNKNOWN)>0) item { QualityRow(QualityIssue.FOLDER_UNKNOWN.label,report.count(QualityIssue.FOLDER_UNKNOWN),!loading) { onFilter(QualityIssue.FOLDER_UNKNOWN.label) } }
    item {
        OutlinedCard(onClick=onDuplicates,enabled=canScanDuplicates,modifier=Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_copies),contentDescription=null,tint=MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text("Verificar duplicatas",style=MaterialTheme.typography.titleSmall)
                    Text(duplicateCount?.let { "$it arquivos na última análise · verificar novamente" } ?: "Análise manual dos arquivos",style=MaterialTheme.typography.bodySmall)
                }
                Icon(painterResource(R.drawable.ic_chevron),contentDescription=null)
            }
        }
    }
}

@Composable private fun QualityRow(label: String, count: Int, enabled: Boolean, onClick: () -> Unit) {
    OutlinedCard(onClick=onClick,enabled=enabled&&count>0,modifier=Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(label,Modifier.weight(1f),style=MaterialTheme.typography.bodyMedium)
            Text(count.toString(),style=MaterialTheme.typography.titleMedium,color=if(count>0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            if(count>0) Icon(painterResource(R.drawable.ic_chevron),contentDescription=null,modifier=Modifier.size(18.dp))
        }
    }
}
