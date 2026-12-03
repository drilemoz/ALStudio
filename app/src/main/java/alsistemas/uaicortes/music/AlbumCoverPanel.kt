package alsistemas.uaicortes.music

import android.content.Context
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

internal fun coverTracks(songs: List<Song>) = songs.map { CoverTrack(it.uri.toString(), it.artist, it.album, it.year, it.artistMissing, it.supportsTagEditing(), it.hasCover) }
internal fun readAlbumCover(context: Context, song: Song): ByteArray? {
    val retriever = MediaMetadataRetriever()
    try { retriever.setDataSource(context, song.uri); return retriever.embeddedPicture }
    finally { retriever.release() }
}
internal suspend fun auditAlbumCovers(context: Context, songs: List<Song>, onProgress: (Int) -> Unit): List<CoverAlbum> {
    val tracks = coverTracks(songs)
    val eligible = tracks.filter { AlbumCoverRules.key(it) != null }.associateBy { it.id }
    val readings = mutableMapOf<String, CoverReading>()
    val indexed = songs.filter { it.uri.toString() in eligible }.distinctBy { it.uri }
    indexed.forEachIndexed { index, song ->
        currentCoroutineContext().ensureActive()
        val reading = withContext(Dispatchers.IO) {
            try {
                val data = readAlbumCover(context, song)
                if (data == null) CoverReading(if (song.hasCover == false) CoverState.MISSING else CoverState.UNVERIFIED)
                else {
                    CoverFormat.mime(data)
                    val bitmap = requireNotNull(coverThumbnail(data)); bitmap.recycle()
                    CoverReading(CoverState.IMAGE, AlbumCoverRules.hash(data))
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { CoverReading(CoverState.UNVERIFIED) }
        }
        readings[song.uri.toString()] = reading
        onProgress(index + 1)
    }
    return withContext(Dispatchers.Default) { AlbumCoverRules.report(tracks, readings) }
}
internal fun LazyListScope.albumCoverContent(albums: List<CoverAlbum>?, excluded: Int, enabled: Boolean, scanning: Boolean,
    onScan: () -> Unit, onCancel: () -> Unit, onBack: () -> Unit, onOpen: (CoverAlbum) -> Unit) {
    item {
        TextButton(onClick = onBack) { Text("Voltar à qualidade") }
        Card { Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Central de capas", style = MaterialTheme.typography.titleLarge)
            Text("Analisa as imagens incorporadas das músicas indexadas, agrupadas por artista, álbum e ano exatos. Não verifica automaticamente na abertura.", style = MaterialTheme.typography.bodySmall)
            Text("$excluded músicas sem identificação de álbum suficiente ficam fora desta análise. Use o filtro Sem capa para revisão individual.", style = MaterialTheme.typography.bodySmall)
            if (albums != null) {
                Text("${albums.size} álbuns · ${albums.sumOf { it.missing }} músicas sem capa")
                Text("${albums.count { it.inconsistent }} álbuns com imagens diferentes · ${albums.count { it.shared }} com imagem idêntica em outro álbum")
                Text("${albums.sumOf { it.unverified }} imagens não verificadas. Imagens iguais em bytes não comprovam que a capa está errada.", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onScan, enabled = enabled && !scanning, modifier = Modifier.fillMaxWidth()) { Text(if (albums == null) "Analisar capas" else "Analisar novamente") }
            if (scanning) OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancelar análise") }
            if (!enabled && !scanning) Text("Aguarde a fila ou atualize o índice para analisar.", style = MaterialTheme.typography.bodySmall)
        } }
    }
    val pending = albums.orEmpty().filter { it.missing > 0 || it.unverified > 0 || it.inconsistent || it.shared }
    if (albums != null && pending.isEmpty()) item { Text("Nenhuma pendência encontrada nos álbuns analisados.") }
    items(pending, key = { "album-cover:${it.key.artist.length}:${it.key.artist}:${it.key.album.length}:${it.key.album}:${it.key.year}" }) { album ->
        OutlinedCard(onClick = { onOpen(album) }, enabled = !scanning, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(album.key.album, style = MaterialTheme.typography.titleMedium)
                Text("${album.key.artist} · ${album.key.year.ifBlank { "Ano ausente" }}", style = MaterialTheme.typography.bodySmall)
                Text("${album.members.size} músicas · ${album.missing} sem capa · ${album.variants.size} imagens diferentes")
                if (album.shared) Text("Imagem idêntica em outro álbum — conferir", color = MaterialTheme.colorScheme.primary)
                if (album.unverified > 0) Text("${album.unverified} não verificadas", style = MaterialTheme.typography.bodySmall)
                if (album.variants.isEmpty()) Text("Sem imagem local reutilizável", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
@Composable internal fun AlbumCoverReview(album: CoverAlbum, songs: List<Song>, cache: CoverCache, enabled: Boolean,
    onClose: () -> Unit, onApply: (CoverAlbum, CoverVariant, List<CoverMember>) -> Unit) {
    val variants = remember(album) { album.variants }
    val byId = remember(songs) { songs.associateBy { it.uri.toString() } }
    var chosen by remember(album) { mutableStateOf<String?>(null) }
    var replace by remember(album) { mutableStateOf(false) }
    var preview by remember(album) { mutableStateOf(false) }
    val variant = variants.firstOrNull { it.hash == chosen }
    val targets = remember(album, chosen, replace) { chosen?.let { album.targets(it, replace) }.orEmpty() }
    AlertDialog(onDismissRequest = onClose, title = { Text(if (preview) "Conferir gravação" else album.key.album) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${album.key.artist} · ${album.key.year.ifBlank { "Ano ausente" }}", style = MaterialTheme.typography.bodySmall)
            if (!preview) {
                Text("Escolha uma imagem da coleção. A mais frequente não é necessariamente a correta.", style = MaterialTheme.typography.bodySmall)
                LazyColumn(Modifier.heightIn(max = 230.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(variants, key = { it.hash }) { candidate ->
                        OutlinedCard(onClick = { chosen = candidate.hash }) {
                            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RadioButton(selected = chosen == candidate.hash, onClick = { chosen = candidate.hash })
                                byId[candidate.members.first().track.id]?.let { SongCover(it, cache, Modifier.size(64.dp)) }
                                Column(Modifier.weight(1f)) { Text("${candidate.members.size} músicas"); Text(candidate.hash.take(12), style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                }
                if (variants.isEmpty()) Text("Nenhuma capa JPEG/PNG reutilizável. Importe uma imagem pela biblioteca.")
                if (album.inconsistent) Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = replace, onCheckedChange = { replace = it }); Text("Também substituir capas diferentes")
                }
                Text("${targets.size} músicas elegíveis · não verificadas e formatos incompatíveis ficam intactos.", style = MaterialTheme.typography.bodySmall)
            } else {
                Text("A imagem escolhida substituirá as capas das ${targets.size} músicas abaixo. O backup original será preservado.", style = MaterialTheme.typography.bodySmall)
                LazyColumn(Modifier.heightIn(max = 280.dp)) {
                    items(targets, key = { it.track.id }) { member ->
                        Text(byId[member.track.id]?.original ?: member.track.id, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
            if (!enabled) Text("A gravação está indisponível; atualize o índice ou finalize a fila.", color = MaterialTheme.colorScheme.error)
        }
    }, confirmButton = {
        Button(enabled = enabled && variant != null && targets.isNotEmpty(), onClick = {
            if (!preview) preview = true else onApply(album, requireNotNull(variant), targets)
        }) { Text(if (preview) "Aplicar (${targets.size})" else "Conferir") }
    }, dismissButton = { TextButton(onClick = { if (preview) preview = false else onClose() }) { Text(if (preview) "Voltar" else "Cancelar") } })
}
