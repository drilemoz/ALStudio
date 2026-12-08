package alsistemas.alstudio

import android.media.MediaPlayer
import java.io.File

/** Owns only temporary diagnostic audio; never changes a VideoProject. Main thread only. */
internal class PocketVoicePreview {
    private var file: File? = null
    private var player: MediaPlayer? = null
    private var closed = false

    fun setFile(value: File) {
        check(!closed) { "Teste encerrado." }
        clear()
        file = value
    }

    fun play() {
        check(!closed)
        val audio = checkNotNull(file) { "Gere um teste primeiro." }
        stop()
        val next = MediaPlayer()
        player = next
        try {
            next.setDataSource(audio.absolutePath)
            next.setOnCompletionListener { if (player === it) stop() }
            next.setOnErrorListener { mp, _, _ -> if (player === mp) stop(); true }
            next.setOnPreparedListener { if (player === it) it.start() }
            next.prepareAsync()
        } catch (e: Exception) { stop(); throw e }
    }

    fun stop() {
        val current = player
        player = null
        current?.release()
    }

    fun clear() {
        stop()
        file?.delete()
        file = null
    }

    fun close() { closed = true; clear() }
}
