package alsistemas.alstudio

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import java.util.concurrent.Executors

/** One event per accepted import, independent of the editor and its player. */
internal object AutoLastFrame {
    private const val KEY = "enabled"
    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("automatic_last_frame", Context.MODE_PRIVATE)
    fun enabled(context: Context) = prefs(context).getBoolean(KEY, true)
    fun setEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY,value).apply()
    }

    // The thread owns no Activity. Serial execution bounds decoder and bitmap memory.
    private val worker = Executors.newSingleThreadExecutor()
    private val recent = linkedSetOf<Pair<String,String>>()

    fun enqueue(context: Context, project: VideoProject, selected: List<Clip>) {
        val app = context.applicationContext
        if (!enabled(app)) return
        val ids = selected.mapTo(hashSetOf()) { it.id }
        val title = project.title
        val projectId = project.id
        val accepted = project.clips.withIndex().filter { (_, clip) ->
            clip.id in ids && !clip.isImage && clip.startMs >= 0 && clip.endMs > clip.startMs
        }
        worker.execute {
            for ((index, clip) in accepted) {
                if (!enabled(app)) break
                val key = projectId to clip.id
                if (key in recent) continue
                try {
                    save(app, title, index + 1, clip)
                    recent.add(key)
                    if (recent.size > 512) recent.remove(recent.first())
                    DiagnosticRecorder.action("frame_capture","automatic_saved")
                } catch (error: Exception) {
                    DiagnosticRecorder.action("frame_capture",
                        (error as? FrameCaptureFailure)?.kind?.diagnostic ?: "automatic_failed")
                } catch (_: OutOfMemoryError) {
                    DiagnosticRecorder.action("frame_capture","automatic_memory")
                }
            }
        }
    }

    internal fun save(context: Context, title: String, number: Int, clip: Clip): Uri {
        require(!clip.isImage && clip.endMs > clip.startMs && clip.startMs >= 0L)
        val base = ProjectNaming.exportName(title).removeSuffix(".mp4").take(38)
        val name = "${base}_Take_${number.toString().padStart(3,'0')}_${System.currentTimeMillis()}_${clip.id.filter { it.isLetterOrDigit() }.take(8)}.png"
        val indexed = if (Build.VERSION.SDK_INT >= 28 && clip.endMs == clip.sourceDurationMs)
            lastIndexed(context,clip) else null
        if (indexed != null) return VideoFrameSaver.saveBitmap(context,indexed,name)
        return VideoFrameSaver.save(context,FrameCaptureTarget(clip.uri,clip.endMs-1L),name)
    }

    @androidx.annotation.RequiresApi(28)
    private fun lastIndexed(context: Context, clip: Clip): Bitmap? {
        val reader = MediaMetadataRetriever()
        return try {
            reader.setDataSource(context,Uri.parse(clip.uri))
            val count = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)
                ?.toIntOrNull()?.takeIf { it > 0 } ?: return null
            reader.getFrameAtIndex(count-1)
        } catch (_: Exception) { null }
        finally { runCatching { reader.release() } }
    }
}
