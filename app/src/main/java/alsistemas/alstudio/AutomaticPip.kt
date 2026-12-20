package alsistemas.alstudio

/** Applies only to explicitly linked static images. Manual and legacy layers are untouched. */
internal object AutomaticPip {
    fun add(project: VideoProject, uri: String, defaults: PipDefaults,
            canvasAspect: Float, contentAspect: Float): VideoProject {
        val preset = defaults.normalized()
        if (!preset.automatic || project.durationMs <= 0L || project.overlays.isNotEmpty()) return project
        val (x,y) = preset.position(contentAspect, canvasAspect)
        return project.copy(overlays = listOf(Overlay(uri, true, project.durationMs,
            startAtMs = 0L, x = x, y = y, scale = preset.scale, opacity = preset.opacityPercent / 100f,
            muted = true, followProjectDuration = true)))
    }

    fun follow(project: VideoProject): VideoProject {
        if (project.durationMs <= 0L || project.overlays.none { it.followProjectDuration && it.isImage }) return project
        return project.copy(overlays = project.overlays.map {
            if (it.followProjectDuration && it.isImage)
                it.copy(startAtMs = 0L, durationMs = project.durationMs, sourceStartMs = 0L)
            else it
        })
    }
}
