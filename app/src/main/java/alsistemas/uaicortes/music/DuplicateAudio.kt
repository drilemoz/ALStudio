package alsistemas.uaicortes.music

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat

/** Inspect the audio stream only. Never decode, rewrite or estimate quality from file size. */
internal fun readDuplicateAudio(context: Context, song: Song): AudioProfile? {
    val extractor = MediaExtractor()
    try {
        extractor.setDataSource(context, song.uri, null)
        val audio = (0 until extractor.trackCount).map { extractor.getTrackFormat(it) }
            .filter { it.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true }
            .singleOrNull() ?: return null
        fun positive(key: String): Int? = runCatching { audio.getInteger(key) }.getOrNull()?.takeIf { it > 0 }
        val mime = audio.getString(MediaFormat.KEY_MIME) ?: return null
        return AudioProfile(mime, positive(MediaFormat.KEY_BIT_RATE), positive(MediaFormat.KEY_SAMPLE_RATE), positive(MediaFormat.KEY_CHANNEL_COUNT))
    } finally { extractor.release() }
}
