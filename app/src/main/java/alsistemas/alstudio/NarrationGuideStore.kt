package alsistemas.alstudio

import android.content.Context

/** Pequeno checkpoint privado por projeto, independente do rascunho de mídia. */
internal class NarrationGuideStore(context: Context) {
    private val prefs = context.getSharedPreferences("narration_guide_progress_v1", Context.MODE_PRIVATE)
    fun load(id: String): NarrationGuideSession? = prefs.getString(id, null)?.let { NarrationGuideCodec.decode(id, it) }
    fun save(session: NarrationGuideSession): Boolean = runCatching {
        require(session.projectId.isNotBlank())
        prefs.edit().putString(session.projectId, NarrationGuideCodec.encode(session)).commit()
    }.getOrDefault(false)
}
