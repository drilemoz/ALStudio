package alsistemas.alstudio

internal object ClipTitlePolicy {
    fun clean(value: String): String? = value.trim().takeIf {
        it.isNotEmpty() && it.length <= 120 && it.none { c -> c.isISOControl() }
    }
    fun rename(project: VideoProject, id: String, value: String): VideoProject? {
        val name = clean(value) ?: return null
        if (project.clips.none { it.id == id }) return null
        return project.copy(clips = project.clips.map { if (it.id == id) it.copy(title = name) else it })
    }
}

