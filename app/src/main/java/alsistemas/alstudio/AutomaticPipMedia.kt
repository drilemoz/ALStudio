package alsistemas.alstudio

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal object AutomaticPipMedia {
    suspend fun forNewProject(context: Context, project: VideoProject): VideoProject {
        val defaults = PipDefaultsStore(context).load()
        if (!defaults.automatic) return project
        val result = withContext(Dispatchers.IO) { apply(context, project, defaults) }
        if (result == null) Toast.makeText(context,
            "Logo padrão indisponível; revise Configurações → PiP padrão.", Toast.LENGTH_LONG).show()
        return result ?: project
    }

    private fun apply(context: Context, project: VideoProject, defaults: PipDefaults): VideoProject? {
        return try {
            val file = PrivateOverlayLibrary.entries(context).firstOrNull { it.name == defaults.logoId } ?: return null
            val uri = PrivateOverlayLibrary.uri(context, file)
            if (!ProjectMediaAvailability.canOpen(context, uri.toString()) ||
                context.contentResolver.getType(uri)?.startsWith("image/") != true) return null
            val asset = decodePipPreviewImage(context.contentResolver, uri) ?: return null
            val aspect = try { asset.width.toFloat() / asset.height } finally { asset.recycle() }
            val canvas = project.outputDestination.aspectRatio ?: project.clips.firstOrNull()
                ?.let { mediaAspect(context, it.uri, it.isImage) } ?: 16f / 9f
            AutomaticPip.add(project, uri.toString(), defaults, canvas, aspect)
        } catch (_: Exception) { null }
    }
}
