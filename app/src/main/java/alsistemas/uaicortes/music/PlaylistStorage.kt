package alsistemas.uaicortes.music

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal fun Song.savedTrack() = SavedTrack(uri.toString(),title.ifBlank { original },artist,album)
internal fun MediaItem.savedTrack() = SavedTrack(mediaId,mediaMetadata.title?.toString().orEmpty(),mediaMetadata.artist?.toString().orEmpty(),mediaMetadata.albumTitle?.toString().orEmpty())
internal fun SavedTrack.mediaItem(): MediaItem = MediaItem.Builder().setMediaId(id).setUri(Uri.parse(id)).setMediaMetadata(
    MediaMetadata.Builder().setTitle(title.ifBlank { "Música" }).setArtist(artist).setAlbumTitle(album).build()).build()

private fun SavedTrack.json() = JSONObject().put("id",id).put("title",title).put("artist",artist).put("album",album)
private fun List<SavedTrack>.jsonTracks() = JSONArray().also { a -> forEach { a.put(it.json()) } }
private fun JSONArray.readTracks(): List<SavedTrack> = (0 until minOf(length(),PlaylistRules.MAX_TRACKS)).mapNotNull { i ->
    optJSONObject(i)?.let { o -> SavedTrack(o.optString("id"),o.optString("title"),o.optString("artist"),o.optString("album")) }
}.filter { PlaybackRules.isLocalId(it.id) }.distinctBy { it.id }

/** Only restored references with a persisted SAF read grant; does not assert file existence. */
internal fun persistedTrackPermission(context: Context): (String) -> Boolean {
    val roots = context.contentResolver.persistedUriPermissions.filter { it.isReadPermission }.mapNotNull { grant ->
        runCatching { grant.uri.authority to DocumentsContract.getTreeDocumentId(grant.uri) }.getOrNull()
    }.toSet()
    return { id -> runCatching { val uri=Uri.parse(id); (uri.authority to DocumentsContract.getTreeDocumentId(uri)) in roots }.getOrDefault(false) }
}

internal class PlaylistStorage(context: Context) {
    private val prefs = context.getSharedPreferences("playlists",Context.MODE_PRIVATE)
    fun read(): List<SavedPlaylist> = synchronized(ReferenceStorage.lock) {
        val raw = prefs.getString("lists",null) ?: return@synchronized listOf(SavedPlaylist(PlaylistRules.FAVORITES,"Favoritos"))
        val a = JSONArray(raw)
        val lists = (0 until minOf(a.length(),PlaylistRules.MAX_LISTS+1)).mapNotNull { i -> a.optJSONObject(i)?.let { o ->
            SavedPlaylist(o.getString("id"),o.getString("name"),o.getJSONArray("tracks").readTracks())
        } }.distinctBy { it.id }
        val favorite = lists.firstOrNull { it.id == PlaylistRules.FAVORITES }?.copy(name="Favoritos") ?: SavedPlaylist(PlaylistRules.FAVORITES,"Favoritos")
        listOf(favorite) + lists.filterNot { it.id == PlaylistRules.FAVORITES }
    }
    fun write(lists: List<SavedPlaylist>, durable: Boolean = false, expected: List<SavedPlaylist>? = null) = synchronized(ReferenceStorage.lock) {
        if (expected != null) check(read() == expected) { "Listas atualizadas por outra operação; tente novamente." }
        val json = JSONArray().also { a -> lists.forEach { p -> a.put(JSONObject().put("id",p.id).put("name",p.name).put("tracks",p.tracks.jsonTracks())) } }
        val editor = prefs.edit().putString("lists",json.toString())
        if (durable) check(editor.commit()) { "Falha ao salvar playlists" } else editor.apply()
        changed.value = changed.value + 1
    }
    companion object {
        private val changed = MutableStateFlow(0L)
        val revision = changed.asStateFlow()
    }
}

/** Queue and small cursor stored separately; generation prevents a stale cursor being applied to a replacement queue. */
internal class PlaybackStorage(context: Context) {
    private val queue = context.getSharedPreferences("playback_queue",Context.MODE_PRIVATE)
    private val cursor = context.getSharedPreferences("playback_cursor",Context.MODE_PRIVATE)
    private var previous: List<SavedTrack>? = null
    private var token = ""
    private var last: PlaybackCheckpoint? = null
    fun read(strict: Boolean = false): PlaybackCheckpoint? = synchronized(ReferenceStorage.lock) { runCatching {
        val raw = queue.getString("tracks",null) ?: return@runCatching null
        val tracks = JSONArray(raw).readTracks()
        val generation=queue.getString("token",null)
        val current=if(generation!=null && generation==cursor.getString("token",null)) cursor else queue
        PlaybackCheckpoint(tracks,current.getString("selected","").orEmpty(),current.getLong("position",0),current.getBoolean("shuffle",false),current.getInt("repeat",0))
    }.getOrElse { if (strict) throw it else null } }
    fun invalidateCache() { previous = null; token = ""; last = null }
    fun save(value: PlaybackCheckpoint, durable: Boolean = false) = synchronized(ReferenceStorage.lock) {
        if(value == last && !durable) return@synchronized
        if(value.tracks != previous || durable) {
            token=UUID.randomUUID().toString()
            val queueEditor = queue.edit().putString("tracks",value.tracks.jsonTracks().toString()).putString("token",token)
                .putString("selected",value.selectedId).putLong("position",value.position).putBoolean("shuffle",value.shuffle).putInt("repeat",value.repeat)
            if (durable) check(queueEditor.commit()) { "Falha ao salvar fila" } else queueEditor.apply()
            previous=value.tracks
        }
        val cursorEditor = cursor.edit().putString("token",token).putString("selected",value.selectedId).putLong("position",value.position)
            .putBoolean("shuffle",value.shuffle).putInt("repeat",value.repeat)
        if (durable) check(cursorEditor.commit()) { "Falha ao salvar posição" } else cursorEditor.apply()
        last=value
    }
}
