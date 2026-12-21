package alsistemas.alstudio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CancellationException

/** Prévia reduzida, mas o arquivo temporário possui os pixels da captura completa. */
internal data class FramePreviewData(
    val bitmap: Bitmap, val width: Int, val height: Int, val job: FrameSnapshotJob
)

/**
 * Mantém uma captura privada até a confirmação. Nunca publica mídia durante a prévia.
 * O Editor é o dono da sessão e fecha ao cancelar, concluir ou sair.
 */
internal class FramePreviewSession(context: Context) {
    private val app = context.applicationContext
    init { ExportOrphanCleanup.oncePerProcess(app.cacheDir) }
    private var prepared: File? = null
    private val lock = Any()
    @Volatile private var closed = false

    fun close() {
        synchronized(lock) {
            closed = true
            prepared?.delete()
            prepared = null
        }
    }

    fun ensureOpen() { if (closed) throw CancellationException("Captura cancelada.") }

    /** Chamado apenas fora da thread principal e consome o bitmap original. */
    fun cacheFrame(bitmap: Bitmap, job: FrameSnapshotJob, checkCancelled: () -> Unit = {}): FramePreviewData {
        val file = File(app.cacheDir, "alstudio-frame-draft-${UUID.randomUUID()}.png")
        var committed = false
        val width = bitmap.width
        val height = bitmap.height
        try {
            try {
                ensureOpen(); checkCancelled()
                file.outputStream().buffered().use { output ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                        throw FrameCaptureFailure(FrameFailureKind.ENCODE)
                }
            } finally { bitmap.recycle() }
            ensureOpen(); checkCancelled()
            val options = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inSampleSize = FramePreviewPolicy.sampleSize(width, height)
            }
            val preview = BitmapFactory.decodeFile(file.absolutePath, options)
                ?: throw FrameCaptureFailure(FrameFailureKind.DECODE)
            try {
                synchronized(lock) {
                    ensureOpen(); checkCancelled()
                    prepared?.delete()
                    prepared = file
                    committed = true
                }
            } catch (t: Throwable) { preview.recycle(); throw t }
            return FramePreviewData(preview, width, height, job)
        } catch (e: CancellationException) {
            file.delete(); throw e
        } catch (e: OutOfMemoryError) {
            file.delete()
            throw FrameCaptureFailure(FrameFailureKind.MEMORY, e)
        } catch (e: Exception) {
            file.delete()
            if (e is FrameCaptureFailure) throw e
            throw FrameCaptureFailure(FrameFailureKind.STORAGE, e)
        } finally {
            // Cancelamento pode acontecer antes, durante ou logo após a escrita.
            if (!committed || closed) file.delete()
        }
    }

    fun save(name: String, treatment: FrameTreatment, checkCancelled: () -> Unit = {}): Uri {
        val file = synchronized(lock) { ensureOpen(); prepared }
            ?: error("A prévia não está mais disponível.")
        check(file.isFile && file.length() > 0L) { "A prévia não está mais disponível." }
        return VideoFrameSaver.savePrepared(app, file, name, treatment) { ensureOpen(); checkCancelled() }
    }
}
