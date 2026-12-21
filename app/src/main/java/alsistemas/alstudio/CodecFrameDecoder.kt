package alsistemas.alstudio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.SystemClock
import java.io.File
import kotlin.math.abs

/** Caminho independente do retriever: decodifica frames reais de vídeo SDR no intervalo pedido. */
internal object CodecFrameDecoder {
    private const val TIMEOUT_MS = 12_000L
    private const val MAX_PIXELS = 12_000_000L
    private const val MAX_DISTANCE_US = 250_000L

    fun read(context: Context, uri: Uri, timeMs: Long, checkCancelled: () -> Unit): Bitmap =
        read(timeMs, checkCancelled) { it.setDataSource(context, uri, null) }

    fun read(file: File, timeMs: Long, checkCancelled: () -> Unit): Bitmap =
        read(timeMs, checkCancelled) { it.setDataSource(file.absolutePath) }

    private fun MediaFormat.int(key: String, fallback: Int = 0): Int =
        if (containsKey(key)) runCatching { getInteger(key) }.getOrDefault(fallback) else fallback

    private fun read(timeMs: Long, checkCancelled: () -> Unit, open: (MediaExtractor) -> Unit): Bitmap {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var nearest: Bitmap? = null
        var nearestDistance = Long.MAX_VALUE
        try {
            checkCancelled()
            open(extractor)
            val track = (0 until extractor.trackCount).firstOrNull {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
            } ?: error("Faixa de vídeo ausente.")
            val format = extractor.getTrackFormat(track)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: error("Codec ausente.")
            val width = format.int(MediaFormat.KEY_WIDTH)
            val height = format.int(MediaFormat.KEY_HEIGHT)
            DiagnosticRecorder.action("frame_capture", "codec_${when (mime) {
                "video/avc" -> "avc"; "video/hevc" -> "hevc"; "video/x-vnd.on2.vp9" -> "vp9"
                "video/av01" -> "av1"; else -> "other"
            }}_${width.coerceIn(0, 16384)}x${height.coerceIn(0, 16384)}")
            if (width <= 0 || height <= 0 || width.toLong() * height > MAX_PIXELS)
                throw FrameCaptureFailure(FrameFailureKind.MEMORY)
            val rotation = format.int(MediaFormat.KEY_ROTATION)
            val transfer = format.int(MediaFormat.KEY_COLOR_TRANSFER)
            require(transfer != MediaFormat.COLOR_TRANSFER_ST2084 && transfer != MediaFormat.COLOR_TRANSFER_HLG) {
                "Quadro HDR exige o decodificador original."
            }
            val duration = if (format.containsKey(MediaFormat.KEY_DURATION))
                format.getLong(MediaFormat.KEY_DURATION) / 1000 else null
            val target = FrameDecodePolicy.timeUs(timeMs, duration)
            extractor.selectTrack(track)
            extractor.seekTo(target, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
            val decoder = MediaCodec.createDecoderByType(mime)
            codec = decoder
            decoder.configure(format, null, null, 0)
            decoder.start()
            val deadline = SystemClock.elapsedRealtime() + TIMEOUT_MS
            val info = MediaCodec.BufferInfo()
            var ended = false
            var inputEnded = false
            while (!ended && SystemClock.elapsedRealtime() < deadline) {
                checkCancelled()
                if (!inputEnded) {
                    val inputIndex = decoder.dequeueInputBuffer(5_000)
                    if (inputIndex >= 0) {
                        val input = decoder.getInputBuffer(inputIndex) ?: error("Buffer indisponível.")
                        input.clear()
                        val size = extractor.readSampleData(input, 0)
                        if (size < 0) {
                            decoder.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputEnded = true
                        } else {
                            decoder.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val index = decoder.dequeueOutputBuffer(info, 10_000)
                if (index < 0) continue
                try {
                    if (info.size > 0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                        val distance = abs(info.presentationTimeUs - target)
                        if (distance <= MAX_DISTANCE_US && distance < nearestDistance) {
                            val outFormat = decoder.getOutputFormat(index)
                            val outTransfer = outFormat.int(MediaFormat.KEY_COLOR_TRANSFER, transfer)
                            require(outTransfer != MediaFormat.COLOR_TRANSFER_ST2084 && outTransfer != MediaFormat.COLOR_TRANSFER_HLG)
                            val image = decoder.getOutputImage(index) ?: error("Imagem de saída indisponível.")
                            val bitmap = image.use { toBitmap(it, outFormat, format, rotation, checkCancelled) }
                            nearest?.recycle()
                            nearest = bitmap
                            nearestDistance = distance
                        }
                        // Frames são apresentados em ordem; o primeiro posterior encerra a busca.
                        if (info.presentationTimeUs >= target && nearest != null) ended = true
                        if (info.presentationTimeUs > target && nearest == null) ended = true
                    }
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) ended = true
                } finally { decoder.releaseOutputBuffer(index, false) }
            }
            checkCancelled()
            check(ended) { "Tempo limite do decodificador." }
            val result = nearest ?: error("Nenhum quadro próximo ao instante.")
            nearest = null
            DiagnosticRecorder.action("frame_capture", "codec_frame_ready_delta_${nearestDistance / 1000}ms")
            return result
        } finally {
            nearest?.recycle()
            codec?.let { runCatching { it.stop() }; runCatching { it.release() } }
            runCatching { extractor.release() }
        }
    }

    private fun channel(value: Double) = (value + .5).toInt().coerceIn(0, 255)

    private fun toBitmap(image: Image, output: MediaFormat, input: MediaFormat, rotation: Int,
        checkCancelled: () -> Unit): Bitmap {
        require(image.format == ImageFormat.YUV_420_888 && image.planes.size == 3)
        val crop = image.cropRect
        val w = crop.width()
        val h = crop.height()
        require(w > 0 && h > 0 && w.toLong() * h <= MAX_PIXELS)
        val planes = image.planes
        val buffers = planes.map { it.buffer.duplicate() }
        val offsets = buffers.map { it.position() }
        fun sample(plane: Int, x: Int, y: Int): Int {
            val p = planes[plane]
            return buffers[plane].get(offsets[plane] + y * p.rowStride + x * p.pixelStride).toInt() and 0xff
        }
        val full = output.int(MediaFormat.KEY_COLOR_RANGE, input.int(MediaFormat.KEY_COLOR_RANGE)) == MediaFormat.COLOR_RANGE_FULL
        val standard = output.int(MediaFormat.KEY_COLOR_STANDARD, input.int(MediaFormat.KEY_COLOR_STANDARD))
        require(standard != MediaFormat.COLOR_STANDARD_BT2020) { "Cor BT.2020 exige decodificador original." }
        val hd = standard == MediaFormat.COLOR_STANDARD_BT709 || (standard == 0 && maxOf(w,h) >= 1280)
        val kr = if (hd) 1.5748 else 1.402
        val kgU = if (hd) .187324 else .344136
        val kgV = if (hd) .468124 else .714136
        val kb = if (hd) 1.8556 else 1.772
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        try {
            val row = IntArray(w)
            for (y in 0 until h) {
                checkCancelled()
                val sy = crop.top + y
                for (x in 0 until w) {
                    val sx = crop.left + x
                    val yy = sample(0, sx, sy)
                    val u = sample(1, sx / 2, sy / 2) - 128
                    val v = sample(2, sx / 2, sy / 2) - 128
                    val luma = if (full) yy.toDouble() else (yy - 16) * (255.0 / 219)
                    val cb = if (full) u.toDouble() else u * (255.0 / 224)
                    val cr = if (full) v.toDouble() else v * (255.0 / 224)
                    row[x] = (0xff shl 24) or (channel(luma + kr * cr) shl 16) or
                        (channel(luma - kgU * cb - kgV * cr) shl 8) or channel(luma + kb * cb)
                }
                bitmap.setPixels(row, 0, w, 0, y, w, 1)
            }
            checkCancelled()
            if (rotation !in listOf(90, 180, 270)) return bitmap
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, w, h, Matrix().apply { postRotate(rotation.toFloat()) }, false)
            if (rotated !== bitmap) bitmap.recycle()
            return rotated
        } catch (t: Throwable) { bitmap.recycle(); throw t }
    }
}
