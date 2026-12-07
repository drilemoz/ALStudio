package alsistemas.alstudio

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Importação explícita para projeto aberto, sem reutilizar o WAV removível da biblioteca. */
internal object StandaloneVoiceTimelineImport {
    fun callback(context: Context, active: VideoProject?, cursor: Long,
        latest: () -> VideoProject?, persist: (VideoProject) -> Boolean,
        onSuccess: () -> Unit): (suspend (File) -> Boolean)? {
        if (active?.clips?.isNotEmpty() != true) return null
        return { file ->
            val start = withContext(Dispatchers.IO) {
                if (StandaloneVoiceLibrary(context).info(file)?.startsAtZero == true) 0L else cursor
            }
            val ok = add(context, file, active, start, { latest() === active }, persist)
            if (ok) onSuccess()
            ok
        }
    }
    suspend fun add(context: Context, source: File, project: VideoProject, cursorMs: Long,
        stillCurrent: () -> Boolean, persist: (VideoProject) -> Boolean): Boolean {
        if (!source.isFile || project.clips.isEmpty() || project.durationMs <= 0L) return false
        val cursor = cursorMs.coerceIn(0L, project.durationMs)
        if (!stillCurrent()) return false
        val copy = ProjectMediaCopies.copy(context, Uri.fromFile(source), project.id,
            ProjectMediaCopies.Kind.AUDIO)
        val duration = withContext(Dispatchers.IO) { verifiedMediaDuration(context, copy) }
        val info = withContext(Dispatchers.IO) { StandaloneVoiceLibrary(context).info(source) }
        val transcript = info?.takeIf { it.durationMs == duration }?.narrationText.orEmpty()
        if (duration < 250L || duration > project.durationMs - cursor || !stillCurrent() ||
            project.audioTracks.any { it.uri == copy.toString() }) return false
        return persist(project.copy(audioTracks = project.audioTracks + AudioTrack(
            uri = copy.toString(), title = "Narração Gemini",
            startMs = cursor, durationMs = duration, volume = 1f, narration = true, narrationText = transcript,
            narrationSourceDurationMs = if (transcript.isNotBlank()) duration else 0L)))
    }
}
