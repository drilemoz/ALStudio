package alsistemas.alstudio

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import java.io.File

/** Inspeção de contêiner/streams, NÃO escuta nem inspeciona pixels de mídia. */
internal object ExportMp4Inspector {
    data class Streams(val video: Boolean, val audio: Boolean, val durationMs: Long,
        val videoDurationMs: Long = 0L, val videoMime: String? = null)

    private fun inspect(context: Context, uri: Uri): Streams {
        val extractor = MediaExtractor()
        val retriever = MediaMetadataRetriever()
        try {
            extractor.setDataSource(context, uri, null)
            var video = false
            var audio = false
            var videoDurationMs = 0L
            var videoMime: String? = null
            repeat(extractor.trackCount) { index ->
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    extractor.selectTrack(index)
                    val hasSamples = try {
                        extractor.seekTo(0L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                        extractor.sampleTrackIndex == index
                    }
                        finally { extractor.unselectTrack(index) }
                    if (hasSamples && mime.startsWith("video/")) {
                        video = true
                        videoMime = mime
                        if (format.containsKey(MediaFormat.KEY_DURATION))
                            videoDurationMs = maxOf(videoDurationMs, format.getLong(MediaFormat.KEY_DURATION) / 1000L)
                    } else if (hasSamples) audio = true
                }
            }
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            return Streams(video, audio, duration, videoDurationMs, videoMime)
        } finally {
            extractor.release()
            retriever.release()
        }
    }

    /** Consulta trilhas sem supor que todo MP4 com imagem também possua som. */
    fun sourceHasAudio(context: Context, uri: Uri): Boolean {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(context, uri, null)
            (0 until extractor.trackCount).any { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            }
        } finally { extractor.release() }
    }

    fun inspectFile(context: Context, file: File): Streams = inspect(context, Uri.fromFile(file))
    fun inspectSaved(context: Context, uri: Uri): Streams = inspect(context, uri)

    fun requirePlayable(streams: Streams, expectedAudio: Boolean, expectedMs: Long = 0L) {
        check(streams.video) { "MP4 sem faixa de vídeo. O arquivo não foi publicado." }
        check(streams.durationMs > 0L) { "MP4 sem duração verificável. O arquivo não foi publicado." }
        if (expectedMs > 0L) ExportIntegrity.checkLength(expectedMs, streams.durationMs, streams.videoDurationMs)
        if (expectedAudio) check(streams.audio) {
            "MP4 sem faixa de áudio, apesar do áudio previsto no projeto. O arquivo não foi publicado."
        }
    }
}
