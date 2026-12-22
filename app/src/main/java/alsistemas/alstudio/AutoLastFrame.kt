package alsistemas.alstudio

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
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

    private val dispatcher = worker.asCoroutineDispatcher()

    internal data class Result(val saved: Int, val failed: Int) {
        fun message(): String? = when {
            saved == 1 && failed == 0 -> "Último quadro capturado e salvo"
            saved > 1 && failed == 0 -> "$saved últimos quadros capturados e salvos"
            saved > 0 -> "$saved quadro(s) salvo(s); $failed não puderam ser capturados"
            failed > 0 -> "Não foi possível capturar o último quadro"
            else -> null
        }
    }

    private fun acceptedClips(project: VideoProject, selected: List<Clip>): List<IndexedValue<Clip>> {
        val ids = selected.mapTo(hashSetOf()) { it.id }
        return project.clips.withIndex().filter { (_, clip) ->
            clip.id in ids && !clip.isImage && clip.startMs >= 0 && clip.endMs > clip.startMs
        }
    }

    private fun capture(context: Context, project: VideoProject, selected: List<Clip>,
        checkCancelled: () -> Unit = {}): Result {
        var saved = 0
        var failed = 0
        for ((index, clip) in acceptedClips(project, selected)) {
            checkCancelled()
            if (!enabled(context)) break
            val key = project.id to clip.id
            if (key in recent) continue
            try {
                save(context, project.title, index + 1, clip, checkCancelled)
                recent.add(key)
                if (recent.size > 512) recent.remove(recent.first())
                saved++
                DiagnosticRecorder.action("frame_capture", "automatic_saved")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                failed++
                DiagnosticRecorder.action("frame_capture",
                    (error as? FrameCaptureFailure)?.kind?.diagnostic ?: "automatic_failed")
            } catch (_: OutOfMemoryError) {
                failed++
                DiagnosticRecorder.action("frame_capture", "automatic_memory")
            }
        }
        return Result(saved, failed)
    }

    /** A primeira importação termina a captura antes de criar o player do editor. */
    suspend fun captureBeforeEditor(context: Context, project: VideoProject, selected: List<Clip>,
        onProgress: (Boolean) -> Unit = {}): Result {
        if (!enabled(context) || acceptedClips(project, selected).isEmpty()) return Result(0, 0)
        onProgress(true)
        return try {
            withContext(dispatcher) {
                val jobContext = currentCoroutineContext()
                capture(context.applicationContext, project, selected) { jobContext.ensureActive() }
            }
        } finally { onProgress(false) }
    }

    fun notifyResult(context: Context, result: Result) {
        val message = result.message() ?: return
        val app = context.applicationContext
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(app, message, Toast.LENGTH_SHORT).show()
        }
    }

    fun enqueue(context: Context, project: VideoProject, selected: List<Clip>) {
        val app = context.applicationContext
        if (!enabled(app) || acceptedClips(project, selected).isEmpty()) return
        worker.execute {
            notifyResult(app, capture(app, project, selected))
        }
    }

    /** Explicit share action works even when automatic capture is disabled. */
    suspend fun captureShared(context: Context, uri: Uri, title: String, durationMs: Long): Uri =
        withContext(dispatcher) {
            val jobContext = currentCoroutineContext()
            save(context.applicationContext, title, 1,
                Clip(uri = uri.toString(), title = title, sourceDurationMs = durationMs)) { jobContext.ensureActive() }
        }

    internal fun save(context: Context, title: String, number: Int, clip: Clip, checkCancelled: () -> Unit = {}): Uri {
        require(!clip.isImage && clip.endMs > clip.startMs && clip.startMs >= 0L)
        checkCancelled()
        val base = ProjectNaming.exportName(title).removeSuffix(".mp4").take(38)
        val name = "${base}_Take_${number.toString().padStart(3,'0')}_${System.currentTimeMillis()}_${clip.id.filter { it.isLetterOrDigit() }.take(8)}.png"
        val indexed = if (Build.VERSION.SDK_INT >= 28 && clip.endMs == clip.sourceDurationMs)
            lastIndexed(context,clip) else null
        if (indexed != null) return VideoFrameSaver.saveBitmap(context,indexed,name,checkCancelled)
        return VideoFrameSaver.save(context,FrameCaptureTarget(clip.uri,clip.endMs-1L),name,checkCancelled=checkCancelled)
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
