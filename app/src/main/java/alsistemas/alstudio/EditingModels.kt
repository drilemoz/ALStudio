package alsistemas.alstudio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Stores settings only, never the source project's clips or subtitles. */
internal class EditingModels(context: Context) {
    private val prefs = context.getSharedPreferences("editing_models", Context.MODE_PRIVATE)
    fun read(): List<VideoProject> = readSnapshots(prefs.getString("models", null)).map(VideoProject::read)
    fun write(models: List<VideoProject>) {
        require(models.size <= 30)
        check(prefs.edit().putString("models", JSONArray().apply { models.forEach { put(it.json()) } }.toString()).commit())
    }
    companion object {
        fun readSnapshots(raw: String?): List<JSONObject> {
            val array = JSONArray(raw ?: "[]")
            require(array.length() <= 30)
            return (0 until array.length()).map { array.getJSONObject(it) }
        }
        fun capture(project: VideoProject, name: String): VideoProject = VideoProject(
            title = name.trim().take(60), overlays = project.overlays,
            textWatermark = project.textWatermark?.takeIf { it.clipId == null },
            transition = project.transition, outputDestinationId = project.outputDestinationId,
            outputFrameModeId = project.outputFrameModeId)
        fun apply(model: VideoProject, target: VideoProject): VideoProject {
            require(target.durationMs > 0)
            val layers = model.overlays.mapNotNull { layer ->
                val remaining = target.durationMs - layer.startAtMs
                if (remaining <= 0) null else layer.copy(id = UUID.randomUUID().toString(),
                    durationMs = if (layer.isImage && layer.startAtMs == 0L) remaining else minOf(remaining, layer.durationMs),
                    overlapWith = emptyList())
            }
            return target.copy(overlays = layers, textWatermark = model.textWatermark,
                transition = model.transition, outputDestinationId = model.outputDestinationId,
                outputFrameModeId = model.outputFrameModeId)
        }
    }
}
