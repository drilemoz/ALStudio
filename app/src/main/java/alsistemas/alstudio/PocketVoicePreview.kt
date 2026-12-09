package alsistemas.alstudio

import android.media.MediaPlayer
import java.io.File

/** Owns temporary diagnostic audio by default; a borrowed reference is never deleted. Main thread only. */
internal class PocketVoicePreview(private val ownsFile: Boolean = true) {
    private var file: File? = null
    private var player: MediaPlayer? = null
    private var closed = false

    fun setFile(value: File) {
        check(!closed) { "Teste encerrado." }
        clear()
        file = value
    }

    enum class Playback { PREPARING, PLAYING, FINISHED, ERROR }

    fun currentFile(): File? = file

    fun positionMs(): Int = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)

    fun play(onState: (Playback) -> Unit = {}) {
        check(!closed)
        val audio = checkNotNull(file) { "Gere um teste primeiro." }
        stop()
        val next = MediaPlayer()
        player = next
        try {
            next.setDataSource(audio.absolutePath)
            next.setOnCompletionListener { if (player === it) { stop(); onState(Playback.FINISHED) } }
            next.setOnErrorListener { mp, _, _ ->
                if (player === mp) { stop(); onState(Playback.ERROR) }
                true
            }
            next.setOnPreparedListener {
                if (player === it) {
                    try { it.start(); onState(Playback.PLAYING) }
                    catch (_: Exception) { stop(); onState(Playback.ERROR) }
                }
            }
            onState(Playback.PREPARING)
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
        if (ownsFile) file?.delete()
        file = null
    }

    fun close() { closed = true; clear() }
}
