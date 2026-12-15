package alsistemas.alstudio.music

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect

/** One local playback session, independent of the Activity and file-transfer service. */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private lateinit var storage: PlaybackStorage
    private var savedTracks: List<SavedTrack> = emptyList()
    private var checkpointListener: Player.Listener? = null
    private var suspended = false
    private var remoteHost: RemoteMusicHost? = null
    companion object {
        private var running: PlaybackService? = null
        internal fun enableRemote(): Boolean = running?.remoteHost?.let { it.start(); true } ?: false
        internal fun disableRemote() { running?.remoteHost?.stop() }
        internal fun modifiesFiles(mode: String) = mode in setOf("Mover", "Renomear", "Metadados", "Desfazer", "Restaurar tags")
        // Called on the main thread before the file worker starts.
        internal fun suspendForFiles() { running?.let { service -> service.session?.player?.let(service::suspendPlayer) } }
    }
    private fun suspendPlayer(player: Player) {
        if (suspended) return
        checkpoint(player, true, durable = true)
        suspended = true
        player.pause()
        player.stop()
        player.clearMediaItems()
    }
    private fun restorePlayer(player: Player) {
        storage.invalidateCache()
        val restored = storage.read()?.let { PlaylistRules.restore(it, persistedTrackPermission(this)) } ?: return
        if (restored.tracks.isNotEmpty()) {
            player.setMediaItems(restored.tracks.map { it.mediaItem() },restored.tracks.indexOfFirst { it.id == restored.selectedId },restored.position)
            player.shuffleModeEnabled = restored.shuffle
            player.repeatMode = restored.repeat
        }
        savedTracks = restored.tracks
    }

    private fun checkpoint(player: Player, refresh: Boolean = false, durable: Boolean = false) {
        if (suspended) return
        if (refresh) savedTracks = List(minOf(player.mediaItemCount,PlaylistRules.MAX_TRACKS)) { player.getMediaItemAt(it).savedTrack() }
        val position = if (player.playbackState == Player.STATE_ENDED) 0L else player.currentPosition.coerceAtLeast(0)
        storage.save(PlaybackCheckpoint(savedTracks,player.currentMediaItem?.mediaId.orEmpty(),position,player.shuffleModeEnabled,player.repeatMode), durable)
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
            setHandleAudioBecomingNoisy(true)
            setWakeMode(C.WAKE_MODE_LOCAL)
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    runCatching { Library(applicationContext).log("Reprodução: ${error.errorCodeName}") }
                }
            })
        }
        storage = PlaybackStorage(this)
        val operation = OperationStore.get(applicationContext).state.value
        suspended = operation.active && modifiesFiles(operation.mode)
        if (!suspended) restorePlayer(player)
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                val timeline = events.contains(Player.EVENT_TIMELINE_CHANGED)
                if (timeline || events.contains(Player.EVENT_POSITION_DISCONTINUITY) || events.contains(Player.EVENT_PLAY_WHEN_READY_CHANGED) ||
                    events.contains(Player.EVENT_REPEAT_MODE_CHANGED) || events.contains(Player.EVENT_SHUFFLE_MODE_ENABLED_CHANGED) || events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)) checkpoint(player,timeline)
            }
        }
        checkpointListener=listener
        player.addListener(listener)
        checkpoint(player,true)
        scope.launch { while (isActive) { delay(5000); checkpoint(player) } }
        val open = PendingIntent.getActivity(this, 210, Intent(this, MusicActivity::class.java)
            .putExtra("player", true).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        session = MediaSession.Builder(this, player).setSessionActivity(open)
            .setCallback(object : MediaSession.Callback {
                override fun onAddMediaItems(mediaSession: MediaSession, controller: MediaSession.ControllerInfo,
                    mediaItems: List<MediaItem>): ListenableFuture<List<MediaItem>> {
                    // System media controls can play/pause/seek, but external apps cannot inject sources.
                    if (controller.packageName != packageName || OperationStore.get(applicationContext).state.value.active)
                        return Futures.immediateFailedFuture(SecurityException("Fila indisponível"))
                    val resolved = mediaItems.map { item ->
                        val uri = Uri.parse(item.mediaId)
                        if (!PlaybackRules.isLocalId(item.mediaId) || uri.authority.isNullOrBlank())
                            return Futures.immediateFailedFuture(IllegalArgumentException("Origem não local"))
                        item.buildUpon().setUri(uri).build()
                    }
                    return Futures.immediateFuture(resolved)
                }
            }).build()
        remoteHost = RemoteMusicHost(applicationContext, scope) { command ->
            val blocked = suspended || OperationStore.get(applicationContext).state.value.active
            val hasTracks = player.mediaItemCount > 0
            val accepted = command == "status" || (!blocked && hasTracks && when (command) {
                "play" -> {
                    if (player.playbackState == Player.STATE_ENDED) player.seekToDefaultPosition(player.currentMediaItemIndex)
                    if (player.playbackState == Player.STATE_IDLE || player.playerError != null) player.prepare()
                    player.play(); true
                }
                "pause" -> { player.pause(); true }
                "previous" -> if (player.hasPreviousMediaItem()) { player.seekToPreviousMediaItem(); true } else false
                "next" -> if (player.hasNextMediaItem()) { player.seekToNextMediaItem(); true } else false
                else -> false
            })
            org.json.JSONObject().put("accepted", accepted).put("blocked", blocked)
                .put("title", player.mediaMetadata.title?.toString().orEmpty().take(300))
                .put("artist", player.mediaMetadata.artist?.toString().orEmpty().take(300))
                .put("playing", player.playWhenReady && player.playbackState != Player.STATE_ENDED && player.playerError == null)
                .put("count", player.mediaItemCount).put("previous", player.hasPreviousMediaItem())
                .put("next", player.hasNextMediaItem()).toString()
        }
        running = this
        scope.launch {
            OperationStore.get(applicationContext).state.collect { operation ->
                if (!operation.active && suspended) {
                    // Keep checkpoint writes disabled until the migrated queue is reloaded.
                    restorePlayer(player)
                    suspended = false
                    checkpoint(player, true)
                }
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        remoteHost?.stop(); remoteHost = null
        if (running === this) running = null
        scope.cancel()
        session?.let {
            checkpoint(it.player,true)
            checkpointListener?.let { listener -> it.player.removeListener(listener) }
            it.player.release(); it.release()
        }
        session = null
        super.onDestroy()
    }
}
