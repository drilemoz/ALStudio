package alsistemas.alstudio

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.CancellationException

/** Captura a mídia original ou o vídeo composto, sem screenshot nem redimensionamento. */
internal object VideoFrameSaver {
    private interface Source {
        fun <T> read(path: FrameDecodePolicy.Source, block: (MediaMetadataRetriever) -> T): T
        fun readCodec(timeMs: Long, checkCancelled: () -> Unit): Bitmap
    }

    private fun <T> retriever(block: (MediaMetadataRetriever) -> T): T {
        val value = MediaMetadataRetriever()
        return try { block(value) }
        finally { runCatching { value.release() } }
    }

    private fun fileSource(file: File): Source = object : Source {
        override fun readCodec(timeMs: Long, checkCancelled: () -> Unit) = CodecFrameDecoder.read(file, timeMs, checkCancelled)
        override fun <T> read(path: FrameDecodePolicy.Source, block: (MediaMetadataRetriever) -> T): T =
            if (path == FrameDecodePolicy.Source.PRIMARY) retriever {
                it.setDataSource(file.absolutePath)
                block(it)
            } else FileInputStream(file).use { input ->
                retriever {
                    it.setDataSource(input.fd)
                    block(it)
                }
            }
    }

    private fun uriSource(context: Context, uri: Uri): Source = object : Source {
        override fun readCodec(timeMs: Long, checkCancelled: () -> Unit) = CodecFrameDecoder.read(context, uri, timeMs, checkCancelled)
        override fun <T> read(path: FrameDecodePolicy.Source, block: (MediaMetadataRetriever) -> T): T {
            if (path == FrameDecodePolicy.Source.PRIMARY) return retriever {
                it.setDataSource(context, uri)
                block(it)
            }
            return context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { asset ->
                retriever {
                    val length = asset.declaredLength
                    if (length >= 0L) it.setDataSource(asset.fileDescriptor, asset.startOffset, length)
                    else {
                        check(asset.startOffset == 0L) { "Descritor sem comprimento e com deslocamento." }
                        it.setDataSource(asset.fileDescriptor)
                    }
                    block(it)
                }
            } ?: error("Descritor indisponível")
        }
    }

    private inline fun <T> stage(kind: FrameFailureKind, block: () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: FrameCaptureFailure) {
        throw e
    } catch (e: OutOfMemoryError) {
        throw FrameCaptureFailure(FrameFailureKind.MEMORY, e)
    } catch (e: Exception) {
        throw FrameCaptureFailure(kind, e)
    }

    private fun decode(source: Source, requestedMs: Long, keyframe: Boolean = false,
        checkCancelled: () -> Unit = {}): Bitmap {
        var opened = false
        var last: Exception? = null
        for (attempt in FrameDecodePolicy.attempts(Build.VERSION.SDK_INT)) {
            checkCancelled()
            val bitmap = try {
                source.read(attempt.source) { retriever ->
                    opened = true
                    val duration = runCatching {
                        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                    }.getOrNull()
                    val timeUs = FrameDecodePolicy.timeUs(requestedMs, duration)
                    val option = if (keyframe) MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                        else MediaMetadataRetriever.OPTION_CLOSEST
                    val frame = frameAt(retriever, timeUs, option, attempt.preferArgb)
                    if (frame == null) DiagnosticRecorder.action("frame_capture", "empty_${attempt.code}")
                    frame
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                throw FrameCaptureFailure(FrameFailureKind.MEMORY, e)
            } catch (e: Exception) {
                last = e
                // Diagnóstico usa identificadores e categorias, nunca URI ou texto livre.
                DiagnosticRecorder.exception("frame_${attempt.code}", e)
                null
            }
            if (bitmap != null) {
                try { checkCancelled() } catch (t: Throwable) { bitmap.recycle(); throw t }
                DiagnosticRecorder.action("frame_capture",
                    "${if (keyframe) "keyframe" else "closest"}_${attempt.code}")
                return bitmap
            }
            checkCancelled()
            if (!keyframe && attempt.source == FrameDecodePolicy.Source.PRIMARY) {
                try {
                    return source.readCodec(requestedMs, checkCancelled)
                } catch (e: CancellationException) { throw e }
                catch (e: OutOfMemoryError) { throw FrameCaptureFailure(FrameFailureKind.MEMORY, e) }
                catch (e: Exception) {
                    if (e is FrameCaptureFailure && e.kind == FrameFailureKind.MEMORY) throw e
                    last = e
                    DiagnosticRecorder.exception("frame_codec_fallback", e)
                }
            }
        }
        throw FrameCaptureFailure(if (opened) FrameFailureKind.DECODE else FrameFailureKind.SOURCE, last)
    }

    private fun frameAt(retriever: MediaMetadataRetriever, timeUs: Long, option: Int, preferArgb: Boolean): Bitmap? =
        if (preferArgb && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val params = MediaMetadataRetriever.BitmapParams()
            params.setPreferredConfig(Bitmap.Config.ARGB_8888)
            retriever.getFrameAtTime(timeUs, option, params)
        } else retriever.getFrameAtTime(timeUs, option)

    fun save(context: Context, target: FrameCaptureTarget, displayName: String, treatment: FrameTreatment = FrameTreatment(), checkCancelled: () -> Unit = {}): Uri {
        require(displayName.endsWith(".png", ignoreCase = true)) { "Nome PNG inválido" }
        val bitmap = decode(uriSource(context, Uri.parse(target.uri)), target.sourceTimeMs, checkCancelled = checkCancelled)
        return saveTreated(context, bitmap, displayName, treatment, checkCancelled)
    }

    /** Só chamada após confirmação: o quadro-chave pode corresponder a outro instante. */
    fun saveNearestKeyframe(context: Context, target: FrameCaptureTarget, displayName: String, treatment: FrameTreatment, checkCancelled: () -> Unit = {}): Uri {
        val name = displayName.substringBeforeLast(".") + "_quadro_chave.png"
        val bitmap = decode(uriSource(context, Uri.parse(target.uri)), target.sourceTimeMs, keyframe = true, checkCancelled = checkCancelled)
        return saveTreated(context, bitmap, name, treatment, checkCancelled)
    }

    /** Lado menor da mídia real para o compositor. A captura direta não é redimensionada. */
    fun sourceShortSide(context: Context, uri: String): Int {
        val source = uriSource(context, Uri.parse(uri))
        for (path in FrameDecodePolicy.Source.entries) {
            val side = runCatching {
                source.read(path) { retriever ->
                    val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
                    val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
                    if (w != null && h != null && w > 0 && h > 0) minOf(w, h).coerceIn(360, 1080)
                    else null
                }
            }.getOrNull()
            if (side != null) return side
        }
        // A leitura do quadro ainda pode funcionar mesmo se a metadata falhar.
        return 720
    }

    fun saveRenderedFrame(context: Context, file: File, frameMs: Long, name: String, treatment: FrameTreatment = FrameTreatment(), checkCancelled: () -> Unit = {}): Uri {
        val bitmap = decode(fileSource(file), frameMs, checkCancelled = checkCancelled)
        return saveTreated(context, bitmap, name, treatment, checkCancelled)
    }

    /** Leitura interna para preparar a captura privada, sem escrever na galeria. */
    fun readSourceFrame(context: Context, target: FrameCaptureTarget, checkCancelled: () -> Unit = {}): Bitmap =
        decode(uriSource(context, Uri.parse(target.uri)), target.sourceTimeMs, checkCancelled = checkCancelled)

    fun readRenderedFrame(file: File, frameMs: Long, checkCancelled: () -> Unit = {}): Bitmap =
        decode(fileSource(file), frameMs, checkCancelled = checkCancelled)

    /** Reaproveita a captura completa exibida na prévia, sem renderizar novamente o vídeo. */
    fun savePrepared(context: Context, file: File, name: String, treatment: FrameTreatment,
        checkCancelled: () -> Unit = {}): Uri {
        checkCancelled()
        if (treatment.filter == FrameFilter.ORIGINAL || treatment.strength <= 0)
            return publishPng(context, name, checkCancelled) { output ->
                file.inputStream().use { input ->
                    val bytes = ByteArray(32 * 1024)
                    while (true) {
                        checkCancelled()
                        val count = input.read(bytes)
                        if (count < 0) break
                        output.write(bytes, 0, count)
                    }
                }
            }
        val bitmap = stage(FrameFailureKind.DECODE) {
            BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }) ?: error("Captura temporária indisponível.")
        }
        return saveTreated(context, bitmap, name, treatment, checkCancelled)
    }

    private fun saveTreated(context: Context, bitmap: Bitmap, name: String, treatment: FrameTreatment,
        checkCancelled: () -> Unit = {}): Uri {
        if (treatment.filter == FrameFilter.ORIGINAL || treatment.strength <= 0)
            return saveBitmap(context, bitmap, name, checkCancelled)
        val treated = try {
            stage(FrameFailureKind.FILTER) { FrameEnhancement.apply(bitmap, treatment, checkCancelled) }
        } finally { bitmap.recycle() }
        return saveBitmap(context, treated, name, checkCancelled)
    }

    private fun encode(bitmap: Bitmap, output: java.io.OutputStream) = stage(FrameFailureKind.ENCODE) {
        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) { "Codificação PNG falhou." }
    }

    /** Publica apenas PNG completo e sempre libera o bitmap. */
    fun saveBitmap(context: Context, bitmap: Bitmap, displayName: String, checkCancelled: () -> Unit = {}): Uri {
        try { return publishPng(context, displayName, checkCancelled) { encode(bitmap, it) } }
        finally { bitmap.recycle() }
    }

    private fun publishPng(context: Context, displayName: String, checkCancelled: () -> Unit,
        write: (java.io.OutputStream) -> Unit): Uri {
            checkCancelled()
            require(displayName.endsWith(".png", ignoreCase = true)) { "Nome PNG inválido" }
            return stage(FrameFailureKind.STORAGE) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val resolver = context.contentResolver
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, MediaOutputFolders.imagePath)
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Não foi possível criar a imagem na galeria")
                    try {
                        resolver.openOutputStream(uri, "w")?.use { write(it) }
                            ?: error("Não foi possível gravar a imagem")
                        checkCancelled()
                        check(resolver.update(uri, ContentValues().apply {
                            put(MediaStore.Images.Media.IS_PENDING, 0)
                        }, null, null) > 0) { "Falha ao finalizar a imagem na galeria" }
                        return@stage uri
                    } catch (e: Throwable) {
                        runCatching { resolver.delete(uri, null, null) }
                        throw e
                    }
                }
                // Android 8/9: pasta privada, sem permissões perigosas.
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                    ?: error("Armazenamento externo indisponível"), MediaOutputFolders.IMAGE_DIR)
                check(dir.exists() || dir.mkdirs()) { "Não foi possível criar a pasta de imagens" }
                val file = File(dir, displayName)
                val partial = File.createTempFile("alstudio-frame-", ".tmp", dir)
                try {
                    partial.outputStream().use { write(it) }
                    checkCancelled()
                    check(!file.exists() && partial.renameTo(file)) { "Não foi possível finalizar o PNG." }
                } finally { partial.delete() }
                MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("image/png"), null)
                Uri.fromFile(file)
            }
    }
}
