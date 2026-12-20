package alsistemas.alstudio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class EndingDefaults(
    val video: String = "",
    val title: String = "",
    val laugh: EndingLaughLibrary.Entry? = null,
    val length: Long = EndingLaughPolicy.DEFAULT_MS,
    val gain: Float = .55f
) {
    fun applyLaugh(project: VideoProject, tailCount: Int, selected: Boolean): VideoProject? {
        if (!selected) return project
        val entry = laugh ?: return null
        val main = project.copy(clips = project.clips.dropLast(tailCount))
        val mixed = EndingLaughPolicy.attach(main, entry.uri, entry.title, entry.durationMs, length, gain)
            ?: return null
        return project.copy(audioTracks = mixed.audioTracks)
    }
}

internal class EndingDefaultsStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("ending_defaults_v1", Context.MODE_PRIVATE)
    fun load(): EndingDefaults {
        val uri = prefs.getString("laugh", "")
        return EndingDefaults(prefs.getString("video", "").orEmpty(), prefs.getString("title", "").orEmpty(),
            EndingLaughLibrary.entries(context).firstOrNull { it.uri == uri },
            prefs.getLong("length", 3000L), prefs.getFloat("gain", .55f))
    }
    fun save(value: EndingDefaults) {
        prefs.edit().putString("video", value.video).putString("title", value.title)
            .putString("laugh", value.laugh?.uri).putLong("length", value.length)
            .putFloat("gain", value.gain).apply()
    }
    suspend fun video(source: Uri): Clip = withContext(Dispatchers.IO) {
        val reader = MediaMetadataRetriever()
        try {
            reader.setDataSource(context, source)
            require(reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == "yes")
        } finally { reader.release() }
        MediaImportController(context).videoClips(listOf(source), false, "ending_video_v1").clips.single()
    }
}
