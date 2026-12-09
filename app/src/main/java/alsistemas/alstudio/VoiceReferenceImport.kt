package alsistemas.alstudio

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

/** Local, bounded audio-track decode of an explicitly selected audio or video document. No video frame decoding or network synthesis. */
internal object VoiceReferenceImport {
    private const val MAX_INPUT = 32L * 1024 * 1024
    private const val MAX_VIDEO_INPUT = 128L * 1024 * 1024
    suspend fun convert(context: Context, uri: Uri, destination: File, fromVideo: Boolean = false): Int = withContext(Dispatchers.IO) {
        require(uri.scheme == "content") { "Escolha um arquivo de mídia pelo Android." }
        val deadline = SystemClock.elapsedRealtime() + 45_000L
        fun guard() { ensureActive(); check(SystemClock.elapsedRealtime() < deadline) { "Tempo limite de conversão excedido." } }
        val maxInput = if (fromVideo) MAX_VIDEO_INPUT else MAX_INPUT
        val source = File.createTempFile("voice-input-", ".tmp", destination.parentFile)
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            val input = context.contentResolver.openInputStream(uri) ?: error("Não foi possível abrir o áudio.")
            input.use { stream -> source.outputStream().use { output ->
                val buffer = ByteArray(32 * 1024)
                var total = 0L
                while (true) {
                    guard()
                    val n = stream.read(buffer)
                    if (n < 0) break
                    total += n
                    require(total <= maxInput) { if (fromVideo) "Vídeo acima de 128 MiB." else "Arquivo acima de 32 MiB." }
                    output.write(buffer, 0, n)
                }
            } }
            guard()
            extractor.setDataSource(source.path)
            val formats = (0 until extractor.trackCount).map { extractor.getTrackFormat(it) }
            val hasVideo = formats.any { it.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true }
            require(hasVideo == fromVideo) { if (fromVideo) "O arquivo não contém uma faixa de vídeo." else "Selecione um arquivo de áudio, não um vídeo." }
            val track = formats.indexOfFirst { it.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true }
            require(track >= 0) { "Nenhuma faixa de áudio encontrada." }
            // Only the first audio track is selected. Video frames are never decoded.
            extractor.selectTrack(track)
            val format = formats[track]
            val mime = requireNotNull(format.getString(MediaFormat.KEY_MIME))
            if (fromVideo && format.containsKey(MediaFormat.KEY_DURATION)) {
                require(format.getLong(MediaFormat.KEY_DURATION) <= 30_100_000L) { "Recorte a faixa de áudio do vídeo para até 30 segundos antes de importar." }
            }
            var pcm: VoiceReferencePcm? = null
            var rate = 0
            var channels = 0
            var encoding = 16
            fun configure(output: MediaFormat) {
                val newRate = output.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                val newChannels = output.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                val newEncoding = when (if (output.containsKey(MediaFormat.KEY_PCM_ENCODING)) output.getInteger(MediaFormat.KEY_PCM_ENCODING) else AudioFormat.ENCODING_PCM_16BIT) {
                    AudioFormat.ENCODING_PCM_8BIT -> 8
                    AudioFormat.ENCODING_PCM_16BIT -> 16
                    AudioFormat.ENCODING_PCM_FLOAT -> 32
                    else -> error("Formato PCM não suportado.")
                }
                if (pcm == null) pcm = VoiceReferencePcm(newRate)
                else require(rate == newRate && channels == newChannels && encoding == newEncoding) { "Formato de áudio mudou durante a conversão." }
                rate = newRate; channels = newChannels; encoding = newEncoding
            }
            fun append(buffer: ByteBuffer) { guard(); requireNotNull(pcm).append(buffer, channels, encoding) }
            if (mime == "audio/raw") {
                configure(format)
                val buffer = ByteBuffer.allocateDirect(256 * 1024)
                while (true) {
                    guard(); buffer.clear()
                    val size = extractor.readSampleData(buffer, 0)
                    if (size < 0) break
                    buffer.position(0); buffer.limit(size); append(buffer)
                    if (!extractor.advance()) break
                }
            } else {
                val decoder = MediaCodec.createDecoderByType(mime); codec = decoder
                decoder.configure(format, null, null, 0); decoder.start()
                val info = MediaCodec.BufferInfo()
                var inputEnded = false; var outputEnded = false
                while (!outputEnded) {
                    guard()
                    if (!inputEnded) {
                        val index = decoder.dequeueInputBuffer(5000)
                        if (index >= 0) {
                            val buffer = requireNotNull(decoder.getInputBuffer(index)); buffer.clear()
                            val size = extractor.readSampleData(buffer, 0)
                            if (size < 0) {
                                decoder.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); inputEnded = true
                            } else {
                                decoder.queueInputBuffer(index, 0, size, extractor.sampleTime.coerceAtLeast(0L), 0); extractor.advance()
                            }
                        }
                    }
                    val index = decoder.dequeueOutputBuffer(info, 5000)
                    if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) configure(decoder.outputFormat)
                    else if (index >= 0) {
                        try {
                            if (info.size > 0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                                if (pcm == null) configure(decoder.outputFormat)
                                val buffer = requireNotNull(decoder.getOutputBuffer(index))
                                buffer.position(info.offset); buffer.limit(info.offset + info.size); append(buffer.slice())
                            }
                            outputEnded = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                        } finally { decoder.releaseOutputBuffer(index, false) }
                    }
                }
            }
            requireNotNull(pcm) { "Áudio vazio." }.writeWav(destination, ::guard)
        } finally {
            runCatching { codec?.stop() }; runCatching { codec?.release() }; extractor.release(); source.delete()
        }
    }
}
