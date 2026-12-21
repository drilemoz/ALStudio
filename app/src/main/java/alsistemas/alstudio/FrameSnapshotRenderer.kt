package alsistemas.alstudio

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

/** Renderiza uma janela curta via Media3; extrai o quadro já composto, sem screenshot.
 * O MP4 é temporário, e só o PNG confirmado é publicado na galeria do Android.
 */
internal object FrameSnapshotRenderer {
    suspend fun save(context: Context, job: FrameSnapshotJob, fileName: String, treatment: FrameTreatment = FrameTreatment()): Uri {
        if (job.directSourceFrame) {
            // Sem PiP, legenda nem marca d'água no instante: decodificar diretamente
            // o quadro original evita recodificação, muxer e perda de qualidade.
            return withContext(Dispatchers.IO) {
                val task = currentCoroutineContext()
                VideoFrameSaver.save(context.applicationContext, job.sourceFrame, fileName, treatment) { task.ensureActive() }
            }
        }
        return renderFrame(context, job,
            consume = { file, checkCancelled ->
                VideoFrameSaver.saveRenderedFrame(context.applicationContext, file, job.targetInVideoMs, fileName, treatment, checkCancelled)
            },
            discard = { saved -> runCatching { context.contentResolver.delete(saved, null, null) } })
    }

    /** Mesmo compositor da captura final; guarda a imagem em cache privado em vez de publicar. */
    suspend fun preview(context: Context, job: FrameSnapshotJob, session: FramePreviewSession): FramePreviewData {
        if (job.directSourceFrame) return withContext(Dispatchers.IO) {
            val task = currentCoroutineContext()
            session.cacheFrame(VideoFrameSaver.readSourceFrame(context.applicationContext, job.sourceFrame) {
                task.ensureActive(); session.ensureOpen()
            }, job) { task.ensureActive() }
        }
        return renderFrame(context, job,
            consume = { file, checkCancelled ->
                session.cacheFrame(VideoFrameSaver.readRenderedFrame(file, job.targetInVideoMs) {
                    checkCancelled(); session.ensureOpen()
                }, job, checkCancelled)
            },
            discard = { it.bitmap.recycle() })
    }

    private suspend fun <T> renderFrame(context: Context, job: FrameSnapshotJob,
        consume: (File, () -> Unit) -> T, discard: (T) -> Unit): T = withContext(Dispatchers.Main.immediate) {
        suspendCancellableCoroutine<T> { continuation ->
            val engine = ExportEngine(context.applicationContext)
            continuation.invokeOnCancellation {
                Handler(Looper.getMainLooper()).post { engine.cancel() }
            }
            try {
                engine.start(job.project, job.requestedShortSide,
                    fileName = "snapshot-frame.mp4",
                    preset = ExportBitratePreset.MAXIMUM,
                    onSaving = {},
                    onSuccess = { _, _ ->
                        if (continuation.isActive) continuation.resumeWithException(
                            IllegalStateException("A captura retornou um vídeo público inesperado."))
                    },
                    onError = { reason ->
                        if (continuation.isActive) continuation.resumeWithException(
                            IllegalStateException(reason))
                    },
                    onRenderedFrame = { file ->
                        // Executado em thread de IO pelo ExportEngine, nunca no Compose.
                        val result = try {
                            consume(file) {
                                if (!continuation.isActive) throw CancellationException("Captura cancelada")
                            }
                        } catch (e: FrameCaptureFailure) {
                            if (continuation.isActive) continuation.resumeWithException(e)
                            throw e // O motor ainda limpa o MP4 temporário.
                        } catch (e: Exception) {
                            if (continuation.isActive) continuation.resumeWithException(e)
                            throw e
                        }
                        if (continuation.isActive) continuation.resume(result)
                        else discard(result)
                    })
            } catch (e: Exception) {
                if (continuation.isActive) continuation.resumeWithException(e)
            }
        }
    }
}
