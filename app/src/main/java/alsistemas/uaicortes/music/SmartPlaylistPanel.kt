package alsistemas.uaicortes.music

import alsistemas.uaicortes.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

internal fun LazyListScope.smartPlaylistContent(rules: List<SmartPlaylist>, opened: String?, matches: Map<String,List<SavedTrack>>,
    blocked: Boolean, stale: Boolean, sourceAvailable: Boolean, favoritesAvailable: Boolean, profilesAvailable: Boolean,
    scanning: Boolean, canScan: Boolean, progress: Int, total: Int, onScan: () -> Unit, onCancel: () -> Unit,
    onBack: () -> Unit, onOpen: (String?) -> Unit, onCreate: () -> Unit, onEdit: (SmartPlaylist) -> Unit,
    onDelete: (SmartPlaylist) -> Unit, onPlay: (List<SavedTrack>,String) -> Unit, editable: Boolean) {
    val rule=rules.firstOrNull { it.id==opened }
    item {
        TextButton(onClick={if(rule==null) onBack() else onOpen(null)}) { Text(if(rule==null) "‹ Playlists" else "‹ Listas inteligentes") }
        Text("Listas dinâmicas da biblioteca selecionada. Regras salvas, músicas recalculadas pelo índice.",style=MaterialTheme.typography.bodySmall)
        if(!sourceAvailable) Text("Selecione uma biblioteca para calcular as listas.",color=MaterialTheme.colorScheme.error)
        if(stale) Text("Índice desatualizado ou ocupado. Atualize a biblioteca antes de reproduzir.",color=MaterialTheme.colorScheme.error)
    }
    if(rule==null) {
        item { Button(onClick=onCreate,enabled=editable,modifier=Modifier.fillMaxWidth()) { Text("+ Nova lista inteligente") } }
        if(rules.isEmpty()) item { Text("Crie uma lista por artista, gênero, década, formato, favoritas, novidades ou perfil técnico.") }
        items(rules,key={"smart-rule-${it.id}"}) { r ->
            Card(onClick={onOpen(r.id)},modifier=Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(R.drawable.ic_playlist),contentDescription=null,tint=MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text(r.name,style=MaterialTheme.typography.titleMedium)
                        Text(listOf(r.kind.label,r.value).filter { it.isNotBlank() }.joinToString(" · "),style=MaterialTheme.typography.bodySmall)
                        Text(when { !sourceAvailable -> "Sem biblioteca"; r.kind.technical && !profilesAvailable -> "Análise técnica necessária"; r.kind==SmartKind.FAVORITES && !favoritesAvailable -> "Favoritos indisponíveis"; else -> "${matches[r.id].orEmpty().size} músicas" },style=MaterialTheme.typography.labelMedium)
                    }
                    Icon(painterResource(R.drawable.ic_chevron),contentDescription="Abrir")
                }
            }
        }
    } else {
        val all=matches[rule.id].orEmpty()
        val tracks=all.take(PlaylistRules.MAX_TRACKS)
        val unavailable=!sourceAvailable || (rule.kind.technical && !profilesAvailable) || (rule.kind==SmartKind.FAVORITES && !favoritesAvailable)
        item {
            Text(rule.name,style=MaterialTheme.typography.headlineSmall)
            Text(listOf(rule.kind.label,rule.value).filter { it.isNotBlank() }.joinToString(" · "))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick={onEdit(rule)},enabled=editable,modifier=Modifier.weight(1f)) { Text("Editar") }
                OutlinedButton(onClick={onDelete(rule)},enabled=editable,modifier=Modifier.weight(1f)) { Text("Excluir lista") }
            }
            if(rule.kind==SmartKind.RECENT) Text("Novos caminhos observados após o primeiro índice. Renomeações e arquivos movidos podem aparecer como novidades. A data original de inclusão não é conhecida.",style=MaterialTheme.typography.bodySmall)
            if(rule.kind.technical) {
                Text("Perfil informado pelo arquivo, não qualidade sonora medida. Dados desconhecidos não entram na lista. A análise é compartilhada com Estatísticas e dura apenas nesta sessão.",style=MaterialTheme.typography.bodySmall)
                if(scanning) {
                    Text("$progress de $total arquivos")
                    LinearProgressIndicator(progress={ (progress.toFloat()/total.coerceAtLeast(1)).coerceIn(0f,1f) },modifier=Modifier.fillMaxWidth())
                    OutlinedButton(onClick=onCancel,modifier=Modifier.fillMaxWidth()) { Text("Cancelar análise") }
                } else OutlinedButton(onClick=onScan,enabled=canScan,modifier=Modifier.fillMaxWidth()) { Text(if(profilesAvailable) "Atualizar análise técnica" else "Analisar dados técnicos") }
            }
            if(!unavailable) {
                Text("${all.size} músicas encontradas")
                if(all.size>tracks.size) Text("Exibindo e reproduzindo as primeiras ${tracks.size} músicas (limite da fila).",style=MaterialTheme.typography.bodySmall)
                Button(onClick={onPlay(tracks,tracks.first().id)},enabled=!blocked&&!stale&&tracks.isNotEmpty(),modifier=Modifier.fillMaxWidth()) { Text("Reproduzir lista") }
                if(tracks.isEmpty()) Text("Nenhuma música corresponde à regra no índice atual.")
            } else Text("Dados necessários ainda indisponíveis.",style=MaterialTheme.typography.bodySmall)
        }
        if(!unavailable) items(tracks,key={"smart-track-${it.id}"}) { track ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(6.dp),verticalAlignment=Alignment.CenterVertically) {
                    IconButton(onClick={onPlay(tracks,track.id)},enabled=!blocked&&!stale) { Icon(painterResource(R.drawable.ic_play),contentDescription="Reproduzir ${track.title}") }
                    Column(Modifier.weight(1f)) { Text(track.title,maxLines=1,overflow=TextOverflow.Ellipsis); Text(track.artist,style=MaterialTheme.typography.labelSmall,maxLines=1,overflow=TextOverflow.Ellipsis) }
                }
            }
        }
    }
}

@Composable internal fun SmartRuleDialog(initial: SmartPlaylist, dismiss: () -> Unit, save: (SmartPlaylist) -> Unit) {
    var name by remember(initial) { mutableStateOf(initial.name) }
    var kind by remember(initial) { mutableStateOf(initial.kind) }
    var value by remember(initial) { mutableStateOf(initial.value) }
    var menu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=dismiss,title={Text(if(initial.name.isBlank()) "Nova lista inteligente" else "Editar lista inteligente")},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name,{name=it;error=""},label={Text("Nome da lista")},singleLine=true,modifier=Modifier.fillMaxWidth())
            Box {
                OutlinedButton(onClick={menu=true},modifier=Modifier.fillMaxWidth()) { Text(kind.label) }
                DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
                    SmartKind.entries.forEach { option -> DropdownMenuItem(text={Text(option.label)},onClick={kind=option;value="";menu=false;error=""}) }
                }
            }
            if(kind.hint.isNotBlank()) OutlinedTextField(value,{value=it;error=""},label={Text(kind.hint)},singleLine=true,modifier=Modifier.fillMaxWidth())
            Text("A lista será atualizada quando o índice ou os dados correspondentes mudarem. Uma condição por lista.",style=MaterialTheme.typography.bodySmall)
            if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
        }
    },confirmButton={Button(onClick={try { save(SmartPlaylistRules.validate(initial.copy(name=name,kind=kind,value=value))) } catch(e:Exception) { error=e.message ?: "Falha ao salvar." }},enabled=name.isNotBlank()) { Text("Salvar") }},dismissButton={TextButton(onClick=dismiss){Text("Cancelar")}})
}
