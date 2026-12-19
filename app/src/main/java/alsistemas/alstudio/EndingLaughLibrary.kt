package alsistemas.alstudio

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

/** User-selected private audio copies, reusable even after the original file is moved. */
internal object EndingLaughLibrary {
    private const val LIBRARY_ID = "laugh_library_v1"
    private val mutex = Mutex()
    data class Entry(val uri: String, val title: String, val durationMs: Long)
    private fun prefs(context: Context) =
        context.getSharedPreferences("ending_laugh_library_v1", Context.MODE_PRIVATE)

    fun entries(context: Context): List<Entry> = prefs(context).all.values.mapNotNull { raw ->
        runCatching {
            val json = JSONObject(raw as String)
            Entry(json.getString("uri"), json.getString("title"), json.getLong("duration"))
        }.getOrNull()
    }.filter { it.durationMs >= AudioTrackTiming.MIN_TRIM_MS && it.uri.isNotBlank() }
        .sortedBy { it.title.lowercase() }

    private fun duration(context: Context, uri: Uri): Long {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, uri, null)
            val mimes = (0 until extractor.trackCount).map {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME).orEmpty()
            }
            require(mimes.any { it.startsWith("audio/") } && mimes.none { it.startsWith("video/") }) {
                "Selecione um arquivo de áudio, não um vídeo."
            }
        } finally { extractor.release() }
        return verifiedMediaDuration(context, uri).also {
            require(it >= AudioTrackTiming.MIN_TRIM_MS) { "Áudio curto demais ou sem duração verificável." }
        }
    }

    suspend fun importAudio(context: Context, source: Uri): Entry = withContext(Dispatchers.IO) {
        mutex.withLock {
            duration(context, source)
            val title = runCatching { mediaName(context, source) }.getOrDefault("Risada")
                .take(120).ifBlank { "Risada" }
            // The existing protected-copy mechanism never removes the original or
            // automatically deletes copies when a project is removed.
            val safe = ProjectMediaCopies.copy(context, source, LIBRARY_ID, ProjectMediaCopies.Kind.AUDIO)
            val entry = Entry(safe.toString(), title, duration(context, safe))
            val stored = JSONObject().put("uri", entry.uri).put("title", entry.title)
                .put("duration", entry.durationMs)
            check(prefs(context).edit().putString(entry.uri, stored.toString()).commit()) {
                "Não foi possível salvar a risada na biblioteca."
            }
            entry
        }
    }

    suspend fun checkDuration(context: Context, entry: Entry): Long = withContext(Dispatchers.IO) {
        duration(context, Uri.parse(entry.uri))
    }
}
