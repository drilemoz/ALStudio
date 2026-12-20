package alsistemas.alstudio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID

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
    private val file = File(app.cacheDir, "alstudio-frame-draft-${UUID.randomUUID()}.png")
    @Volatile private var closed = false

    fun close() {
        closed = true
        file.delete()
    }

    /** Chamado apenas fora da thread principal e consome o bitmap original. */
    fun cacheFrame(bitmap: Bitmap, job: FrameSnapshotJob): FramePreviewData {
        val width = bitmap.width
        val height = bitmap.height
        try {
            try {
                check(!closed) { "Captura cancelada." }
                file.outputStream().buffered().use { output ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                        throw FrameCaptureFailure(FrameFailureKind.ENCODE)
                }
            } finally { bitmap.recycle() }
            check(!closed) { "Captura cancelada." }
            val options = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inSampleSize = FramePreviewPolicy.sampleSize(width, height)
            }
            val preview = BitmapFactory.decodeFile(file.absolutePath, options)
                ?: throw FrameCaptureFailure(FrameFailureKind.DECODE)
            if (closed) {
                preview.recycle()
                error("Captura cancelada.")
            }
            return FramePreviewData(preview, width, height, job)
        } catch (e: OutOfMemoryError) {
            file.delete()
            throw FrameCaptureFailure(FrameFailureKind.MEMORY, e)
        } catch (e: Exception) {
            file.delete()
            if (e is FrameCaptureFailure) throw e
            throw FrameCaptureFailure(FrameFailureKind.STORAGE, e)
        } finally {
            // Cancelamento pode acontecer antes, durante ou logo após a escrita.
            if (closed) file.delete()
        }
    }

    fun save(name: String, treatment: FrameTreatment): Uri {
        check(!closed && file.isFile && file.length() > 0L) { "A prévia não está mais disponível." }
        return VideoFrameSaver.savePrepared(app, file, name, treatment)
    }
}
