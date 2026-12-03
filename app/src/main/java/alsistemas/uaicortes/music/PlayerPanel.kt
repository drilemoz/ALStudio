package alsistemas.uaicortes.music

import alsistemas.uaicortes.R

import androidx.annotation.OptIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
internal fun Song.mediaItem(): MediaItem = MediaItem.Builder().setMediaId(uri.toString()).setUri(uri)
    .setMediaMetadata(MediaMetadata.Builder().setTitle(title.ifBlank { original }).setArtist(artist)
        .setAlbumTitle(album).build()).build()

internal data class PlaybackView(
    val id: String = "", val title: String = "", val artist: String = "", val album: String = "",
    val count: Int = 0, val index: Int = 0, val playing: Boolean = false, val wantsPlay: Boolean = false,
    val buffering: Boolean = false, val ended: Boolean = false, val error: Boolean = false,
    val shuffle: Boolean = false, val repeat: Int = 0, val previous: Boolean = false, val next: Boolean = false,
    val seekable: Boolean = false
)

@OptIn(UnstableApi::class)
@Composable internal fun rememberPlayback(controller: MediaController?): State<PlaybackView> {
    val result = remember(controller) { mutableStateOf(PlaybackView()) }
    DisposableEffect(controller) {
        fun read() {
            val p = controller ?: return
            val metadata = p.mediaMetadata
            result.value = PlaybackView(p.currentMediaItem?.mediaId.orEmpty(), metadata.title?.toString().orEmpty(),
                metadata.artist?.toString().orEmpty(), metadata.albumTitle?.toString().orEmpty(), p.mediaItemCount,
                p.currentMediaItemIndex, p.isPlaying, p.playWhenReady, p.playbackState == Player.STATE_BUFFERING,
                p.playbackState == Player.STATE_ENDED, p.playerError != null, p.shuffleModeEnabled, p.repeatMode,
                p.hasPreviousMediaItem(), p.hasNextMediaItem(), p.isCurrentMediaItemSeekable)
        }
        val listener = object : Player.Listener { override fun onEvents(player: Player, events: Player.Events) { read() } }
        controller?.addListener(listener)
        read()
        onDispose { controller?.removeListener(listener) }
    }
    return result
}

@OptIn(UnstableApi::class)
internal fun togglePlayback(p: MediaController) {
    if (p.mediaItemCount == 0) return
    if (p.playWhenReady && p.playbackState != Player.STATE_ENDED && p.playerError == null) p.pause()
    else {
        if (p.playbackState == Player.STATE_ENDED) p.seekToDefaultPosition(p.currentMediaItemIndex)
        if (p.playbackState == Player.STATE_IDLE || p.playerError != null) p.prepare()
        p.play()
    }
}

@Composable private fun PlaybackIcon(icon: Int, description: String, enabled: Boolean = true, action: () -> Unit) {
    IconButton(onClick=action, enabled=enabled) { Icon(painterResource(icon), contentDescription=description, modifier=Modifier.size(24.dp)) }
}

@OptIn(UnstableApi::class)
@Composable internal fun MiniPlayer(view: PlaybackView, controller: MediaController?, song: Song?, cache: CoverCache,
    blocked: Boolean, open: () -> Unit) {
    if (view.count == 0 || controller == null) return
    Surface(color=MaterialTheme.colorScheme.primaryContainer, contentColor=MaterialTheme.colorScheme.onPrimaryContainer) {
        Row(Modifier.fillMaxWidth().padding(horizontal=8.dp, vertical=4.dp), verticalAlignment=Alignment.CenterVertically) {
            if (song != null) SongCover(song,cache,Modifier.size(42.dp)) else CoverTile(null,Modifier.size(42.dp))
            Column(Modifier.weight(1f).clickable(onClick=open).padding(horizontal=8.dp,vertical=4.dp)) {
                Text(view.title.ifBlank { "Reprodução" },maxLines=1,overflow=TextOverflow.Ellipsis,fontWeight=FontWeight.SemiBold)
                Text(if(view.error) "Falha ao reproduzir · toque para revisar" else view.artist.ifBlank { "${view.index+1}/${view.count} na fila" },maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.labelSmall)
            }
            val pause = view.wantsPlay && !view.ended && !view.error
            PlaybackIcon(if(pause) R.drawable.ic_pause else R.drawable.ic_play,if(pause) "Pausar" else "Reproduzir",!blocked) { togglePlayback(controller) }
            PlaybackIcon(R.drawable.ic_next,"Próxima música",!blocked && view.next) { controller.seekToNextMediaItem() }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable internal fun PlaybackPanel(controller: MediaController?, view: PlaybackView, song: Song?, cache: CoverCache,
    blocked: Boolean, onLibrary: () -> Unit) {
    if (controller == null || view.count == 0) {
        OutlinedCard { Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(if(controller == null) "Conectando ao player…" else "Nenhuma música na fila",style=MaterialTheme.typography.titleMedium)
            Text("Escolha uma música na biblioteca para começar.",style=MaterialTheme.typography.bodySmall)
            Button(onClick=onLibrary,modifier=Modifier.fillMaxWidth()) { Text("Abrir biblioteca") }
        } }; return
    }
    val p = controller
    var position by remember(p,view.id) { mutableLongStateOf(0L) }
    var duration by remember(p,view.id) { mutableLongStateOf(0L) }
    var dragging by remember(p,view.id) { mutableStateOf<Float?>(null) }
    LaunchedEffect(p,view.id) { while (true) {
        duration=p.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: 0
        position=if(duration>0) PlaybackRules.seek(p.currentPosition,duration) else p.currentPosition.coerceAtLeast(0)
        delay(400)
    } }
    val pause=view.wantsPlay && !view.ended && !view.error
    Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(14.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
            if(song!=null) SongCover(song,cache,Modifier.size(180.dp)) else CoverTile(null,Modifier.size(180.dp))
            Text(view.title.ifBlank { "Música" },style=MaterialTheme.typography.titleLarge,maxLines=2,overflow=TextOverflow.Ellipsis)
            Text(listOf(view.artist,view.album).filter { it.isNotBlank() }.joinToString(" · "),style=MaterialTheme.typography.bodyMedium,maxLines=2)
            if (view.buffering) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (view.error) Text("Não foi possível reproduzir. Tente novamente ou escolha outra música.",color=MaterialTheme.colorScheme.error)
            if (blocked) Text("Reprodução indisponível durante a operação de arquivos.",style=MaterialTheme.typography.bodySmall)
            Slider(value=dragging ?: if(duration>0) (position.toDouble()/duration).toFloat().coerceIn(0f,1f) else 0f,
                onValueChange={ dragging=it },onValueChangeFinished={ dragging?.let { p.seekTo(PlaybackRules.seek((it*duration.toDouble()).toLong(),duration)) }; dragging=null },
                enabled=!blocked && view.seekable && duration>0)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                Text(PlaybackRules.time(dragging?.let { (it*duration.toDouble()).toLong() } ?: position),style=MaterialTheme.typography.labelMedium)
                Text(if(duration>0) PlaybackRules.time(duration) else "--:--",style=MaterialTheme.typography.labelMedium)
            }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly) {
                IconToggleButton(checked=view.shuffle,onCheckedChange={p.shuffleModeEnabled=it},enabled=!blocked,
                    colors=IconButtonDefaults.iconToggleButtonColors(checkedContainerColor=MaterialTheme.colorScheme.primary.copy(alpha=0.15f))) {
                    Icon(painterResource(R.drawable.ic_shuffle),contentDescription=if(view.shuffle) "Desativar aleatório" else "Ativar aleatório",tint=if(view.shuffle && !blocked) MaterialTheme.colorScheme.primary else LocalContentColor.current,modifier=Modifier.size(24.dp))
                }
                PlaybackIcon(R.drawable.ic_previous,"Anterior",!blocked && (view.previous || view.seekable)) { p.seekToPrevious() }
                Button(onClick={togglePlayback(p)},enabled=!blocked,modifier=Modifier.size(60.dp),contentPadding=PaddingValues(0.dp),shape=RoundedCornerShape(30.dp)) {
                    Icon(painterResource(if(pause) R.drawable.ic_pause else R.drawable.ic_play),contentDescription=if(pause) "Pausar" else "Reproduzir",modifier=Modifier.size(30.dp))
                }
                PlaybackIcon(R.drawable.ic_next,"Próxima",!blocked && view.next) { p.seekToNextMediaItem() }
                val repeatLabel=when(view.repeat) {
                    Player.REPEAT_MODE_ALL -> "Repetir fila"
                    Player.REPEAT_MODE_ONE -> "Repetir faixa"
                    else -> "Sem repetir"
                }
                IconButton(onClick={p.repeatMode=PlaybackRules.nextRepeat(view.repeat)},enabled=!blocked,
                    modifier=Modifier.semantics { stateDescription=repeatLabel }) {
                    Icon(painterResource(when(view.repeat) {
                        Player.REPEAT_MODE_ALL -> R.drawable.ic_repeat
                        Player.REPEAT_MODE_ONE -> R.drawable.ic_repeat_one
                        else -> R.drawable.ic_repeat_off
                    }),contentDescription="Alterar repetição",tint=if(view.repeat!=Player.REPEAT_MODE_OFF && !blocked) MaterialTheme.colorScheme.primary else LocalContentColor.current,modifier=Modifier.size(24.dp))
                }
            }
        }
    }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Text("Fila · ${view.index+1}/${view.count}",style=MaterialTheme.typography.titleMedium,modifier=Modifier.weight(1f))
        TextButton(onClick={p.stop();p.clearMediaItems()}) { Text("Limpar fila") }
    }
    Text(if(view.shuffle) "Modo aleatório ativo; lista em ordem original." else "Toque em uma música para reproduzir.",style=MaterialTheme.typography.bodySmall)
    // Refresh queue only when its timeline changes, not on every position tick.
    var queue by remember(p) { mutableStateOf(List(p.mediaItemCount) { p.getMediaItemAt(it) }) }
    DisposableEffect(p) {
        val listener=object: Player.Listener {
            override fun onEvents(player: Player,events: Player.Events) {
                if(events.contains(Player.EVENT_TIMELINE_CHANGED)) queue=List(p.mediaItemCount){p.getMediaItemAt(it)}
            }
        }
        p.addListener(listener)
        onDispose { p.removeListener(listener) }
    }
    var page by remember(p) { mutableIntStateOf(view.index.coerceAtLeast(0)/50) }
    val lastPage=(queue.size-1).coerceAtLeast(0)/50
    val shownPage=page.coerceIn(0,lastPage)
    queue.drop(shownPage*50).take(50).forEachIndexed { offset,item ->
        val index=shownPage*50+offset
        key(index,item.mediaId) {
            Surface(color=if(index==view.index) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(10.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable(enabled=!blocked) { p.seekToDefaultPosition(index); if(p.playbackState==Player.STATE_IDLE)p.prepare();p.play() }.padding(vertical=9.dp)) {
                        Text("${index+1}. ${item.mediaMetadata.title ?: "Música"}",maxLines=1,overflow=TextOverflow.Ellipsis,fontWeight=if(index==view.index) FontWeight.Bold else FontWeight.Normal)
                        Text(item.mediaMetadata.artist?.toString().orEmpty(),style=MaterialTheme.typography.labelSmall,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    PlaybackIcon(R.drawable.ic_close,"Remover da fila",!blocked) { if(index < p.mediaItemCount) p.removeMediaItem(index) }
                }
            }
        }
    }
    if(lastPage>0) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
        TextButton(onClick={page=shownPage-1},enabled=shownPage>0){Text("Anterior")}
        Text("${shownPage+1}/${lastPage+1}",style=MaterialTheme.typography.labelMedium)
        TextButton(onClick={page=shownPage+1},enabled=shownPage<lastPage){Text("Próxima")}
    }
}
