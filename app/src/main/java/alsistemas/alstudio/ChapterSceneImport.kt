package alsistemas.alstudio

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal class ChapterSceneImport(private val context: Context, private val project: VideoProject,
    val cursor: Long, private val latest: () -> VideoProject?, private val persist: (VideoProject) -> Boolean,
    private val onSuccess: () -> Unit) {
    data class Preview(val files: List<File>, val durations: List<Long>, val plan: ChapterScenePlacement.Plan, val sourceProject: VideoProject, val sourceCursor: Long, val texts: List<String>)
    private fun occupied() = ClipAudioBindings.resolved(project).mapNotNull { track ->
        val start = track.startMs.coerceAtLeast(0L)
        val end = start + track.durationMs.coerceIn(0L, Long.MAX_VALUE - start)
        if (end > start) ChapterScenePlacement.Range(start, end) else null
    }
    suspend fun preview(chapters: List<NarrationChapters.Chapter>, preferScenes: Boolean): Preview? =
        withContext(Dispatchers.IO) {
            if (!NarrationChapters.valid(chapters)) return@withContext null
            val library = StandaloneVoiceLibrary(context)
            val files = chapters.map { library.resolve(it.audioName) ?: return@withContext null }
            if (files.distinct().size != files.size) return@withContext null
            val durations = files.map { verifiedMediaDuration(context, Uri.fromFile(it)) }
            val plan = ChapterScenePlacement.plan(project.clips.map { it.durationMs }, durations, cursor,
                occupied(), preferScenes) ?: return@withContext null
            Preview(files, durations, plan, project, cursor, chapters.map { it.text })
        }

    suspend fun apply(preview: Preview): Boolean {
        if (latest() !== project || preview.sourceProject !== project || preview.sourceCursor != cursor) return false
        val library = StandaloneVoiceLibrary(context)
        val copies = mutableListOf<AudioTrack>()
        for ((i, file) in preview.files.withIndex()) {
            if (latest() !== project || library.resolve(file.name) != file) return false
            val copy = ProjectMediaCopies.copy(context, Uri.fromFile(file), project.id, ProjectMediaCopies.Kind.AUDIO)
            val duration = withContext(Dispatchers.IO) { verifiedMediaDuration(context, copy) }
            if (duration != preview.durations[i] || project.audioTracks.any { it.uri == copy.toString() } ||
                copies.any { it.uri == copy.toString() }) return false
            copies += AudioTrack(uri = copy.toString(), title = "Narração Gemini · Capítulo ${i + 1}",
                startMs = preview.plan.placements[i].start, durationMs = duration, volume = 1f, narration = true,
                narrationText = preview.texts[i], narrationSourceDurationMs = duration)
        }
        if (latest() !== project) return false
        val ok = persist(project.copy(audioTracks = project.audioTracks + copies))
        if (ok) onSuccess()
        return ok
    }
}
