package alsistemas.alstudio

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

internal data class OverlayLibraryUsage(val projectId: String, val title: String, val source: String)

/** A single scan for the whole list; never opens or decodes media. */
internal class OverlayLibraryReferences(
    private val context: Context,
    private val store: ProjectStore,
    private val recovery: ProjectDraftRecoveryStore,
    private val backups: ProjectBackupStore
) {
    private fun mediaId(raw: String): String? {
        if (!raw.startsWith("content:") && !raw.startsWith("file:")) return null
        val uri = Uri.parse(raw)
        val parts = uri.pathSegments
        return when {
            uri.scheme == "content" && uri.authority == "${context.packageName}.diagnostics" &&
                parts.size == 2 && parts[0] == "overlay_library" -> parts[1]
            uri.scheme == "file" && uri.path?.substringBeforeLast('/') ==
                java.io.File(context.filesDir, "overlay_library_v1").absolutePath -> uri.lastPathSegment
            else -> null
        }
    }

    fun scan(active: List<VideoProject>): Map<String, List<OverlayLibraryUsage>> {
        val result = linkedMapOf<String, MutableSet<OverlayLibraryUsage>>()
        fun inspect(value: Any?, usage: OverlayLibraryUsage) {
            when (value) {
                is JSONObject -> value.keys().forEach { inspect(value.opt(it), usage) }
                is JSONArray -> for (i in 0 until value.length()) inspect(value.opt(i), usage)
                is String -> mediaId(value)?.let { result.getOrPut(it) { linkedSetOf() }.add(usage) }
            }
        }
        fun add(project: JSONObject, source: String) {
            inspect(project, OverlayLibraryUsage(project.getString("id"), project.optString("title", "Meu vídeo"), source))
        }
        PipDefaultsStore(context).load().logoId?.let { id ->
            result.getOrPut(id) { linkedSetOf() }.add(OverlayLibraryUsage("pip_defaults", "PiP padrão", "Configurações"))
        }
        store.readForLibraryProtection().forEach { (raw, source) ->
            val catalog = JSONArray(raw)
            for (i in 0 until catalog.length()) add(catalog.getJSONObject(i), source)
        }
        EditingModels.readSnapshots(context.getSharedPreferences("editing_models", Context.MODE_PRIVATE).getString("models", null)).forEach { add(it, "Modelo de edição") }
        active.distinct().forEach { add(it.json(), "Em edição") }
        recovery.readForLibraryProtection()?.let { add(it, "Rascunho recuperável") }
        backups.forEachLibraryProtection { add(it, "Backup local") }
        return result.mapValues { it.value.toList() }
    }
}
