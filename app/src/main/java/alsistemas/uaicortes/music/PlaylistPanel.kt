package alsistemas.uaicortes.music

import alsistemas.uaicortes.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.documentfile.provider.DocumentFile
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

internal fun LazyListScope.playlistContent(lists: List<SavedPlaylist>, opened: String?, blocked: Boolean,
    open: (String?) -> Unit, create: () -> Unit, rename: (SavedPlaylist) -> Unit, delete: (SavedPlaylist) -> Unit,
    play: (List<SavedTrack>,String) -> Unit, remove: (SavedPlaylist,SavedTrack) -> Unit, editable: Boolean = true) {
    val list = lists.firstOrNull { it.id == opened }
    if(list == null) {
        item { Button(onClick=create,enabled=editable,modifier=Modifier.fillMaxWidth()) { Text("+ Nova playlist") } }
        items(lists,key={it.id}) { p ->
            Card(onClick={open(p.id)}) { Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Icon(painterResource(if(p.id==PlaylistRules.FAVORITES) R.drawable.ic_favorite else R.drawable.ic_library),contentDescription=null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(30.dp))
                Column(Modifier.weight(1f)) { Text(p.name,style=MaterialTheme.typography.titleMedium); Text("${p.tracks.size} músicas",style=MaterialTheme.typography.bodySmall) }
                Icon(painterResource(R.drawable.ic_chevron),contentDescription="Abrir lista")
            } }
        }
    } else {
        item {
            TextButton(onClick={open(null)}) { Text("‹ Todas as playlists") }
            Text(list.name,style=MaterialTheme.typography.headlineSmall)
            Text("${list.tracks.size} músicas",style=MaterialTheme.typography.bodySmall)
            Button(onClick={play(list.tracks,list.tracks.first().id)},enabled=list.tracks.isNotEmpty()&&!blocked,modifier=Modifier.fillMaxWidth()) { Text("Reproduzir lista") }
            if(list.id!=PlaylistRules.FAVORITES) Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick={rename(list)},enabled=editable,modifier=Modifier.weight(1f)) { Text("Renomear") }
                OutlinedButton(onClick={delete(list)},enabled=editable,modifier=Modifier.weight(1f)) { Text("Excluir lista") }
            }
            if(list.tracks.isEmpty()) Text("Adicione músicas pelo menu da Biblioteca ou pelo Player.")
            else Text("Movimentações pelo Uai Cortes atualizam as referências. Arquivos inacessíveis permanecem na lista.",style=MaterialTheme.typography.labelSmall)
        }
        items(list.tracks,key={it.id}) { track ->
            val context = LocalContext.current
            val available by produceState<Boolean?>(null, track.id, editable) {
                value = null
                if (editable) value = withContext(Dispatchers.IO) {
                    runCatching { persistedTrackPermission(context)(track.id) && DocumentFile.fromSingleUri(context, Uri.parse(track.id))?.isFile == true }.getOrDefault(false)
                }
            }
            OutlinedCard { Row(Modifier.fillMaxWidth().padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
                IconButton(onClick={play(list.tracks,track.id)},enabled=!blocked && available != false) { Icon(painterResource(R.drawable.ic_play),contentDescription="Reproduzir ${track.title}") }
                Column(Modifier.weight(1f)) { Text(track.title.ifBlank { "Música" },maxLines=1,overflow=TextOverflow.Ellipsis); Text(track.artist,style=MaterialTheme.typography.labelSmall,maxLines=1,overflow=TextOverflow.Ellipsis); if (available == false) Text("Arquivo indisponível",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.error) }
                IconButton(onClick={remove(list,track)},enabled=editable) { Icon(painterResource(R.drawable.ic_close),contentDescription="Remover da lista") }
            } }
        }
    }
}

@Composable internal fun PlaylistNameDialog(title: String, initial: String = "", onDismiss: () -> Unit, save: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    var error by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss,title={Text(title)},text={Column {
        OutlinedTextField(name,{name=it;error=""},label={Text("Nome")},singleLine=true,isError=error.isNotBlank())
        if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
    }},confirmButton={Button(onClick={try { save(name) } catch(e:Exception) { error=e.message ?: "Não foi possível salvar." }},enabled=name.isNotBlank()) { Text("Salvar") }},dismissButton={TextButton(onClick=onDismiss){Text("Cancelar")}})
}

@Composable internal fun PlaylistPicker(lists: List<SavedPlaylist>, count: Int, dismiss: () -> Unit, add: (SavedPlaylist) -> Unit, create: () -> Unit) {
    AlertDialog(onDismissRequest=dismiss,title={Text("Adicionar $count músicas")},text={
        Column { androidx.compose.foundation.lazy.LazyColumn(Modifier.heightIn(max=280.dp)) {
            items(lists,key={it.id}) { p -> TextButton(onClick={add(p)},modifier=Modifier.fillMaxWidth()) { Text("${p.name} · ${p.tracks.size}") } }
        } }
    },confirmButton={TextButton(onClick=create){Text("Nova playlist")}},dismissButton={TextButton(onClick=dismiss){Text("Cancelar")}})
}
