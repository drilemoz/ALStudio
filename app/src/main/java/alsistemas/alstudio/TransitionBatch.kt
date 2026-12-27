package alsistemas.alstudio

/** Operações de salvar escolhas da tela Transições sem mutar o projeto original.
 * A opção "todos" afeta todas as junções entre vídeos, nunca cada arquivo de origem.
 */
object TransitionBatch {
    /** Apply only to unconfigured, compatible junctions; existing effects stay intact. */
    fun unconfiguredBoundaries(project: VideoProject, kind: String, durationMs: Long): List<Int> {
        if (kind == TransitionEffects.CUT || !TransitionEffects.supported(kind)) return emptyList()
        val configured = project.transitions.map { it.fromId to it.toId }.toSet()
        return project.clips.zipWithNext().mapIndexedNotNull { index, (a, b) ->
            index.takeIf { (a.id to b.id) !in configured &&
                (!JunctionTransitionPlan.contains(kind) ||
                    JunctionTransitionPlan.boundary(a, b, a.durationMs, kind, durationMs) != null) }
        }
    }

    fun applyUnconfigured(project: VideoProject, kind: String, durationMs: Long,
                          keepMotion: Boolean = false): VideoProject {
        val indices = unconfiguredBoundaries(project, kind, durationMs)
        if (indices.isEmpty()) return project
        val ms = if (JunctionTransitionPlan.contains(kind)) JunctionTransitionPlan.duration(durationMs)
            else durationMs.coerceIn(250L, 1000L)
        return project.copy(transitions = project.transitions + indices.map { index ->
            ClipTransition(project.clips[index].id, project.clips[index + 1].id, kind, ms,
                keepMotion && JunctionTransitionPlan.contains(kind))
        })
    }

    fun apply(
        project: VideoProject, boundary: Int,
        kind: String, durationMs: Long, applyAll: Boolean, keepMotion: Boolean = false
    ): VideoProject {
        if (project.clips.size < 2 || !TransitionEffects.supported(kind)) return project
        if (!applyAll && boundary !in 0 until project.clips.lastIndex) return project
        val joins = project.clips.zipWithNext().map { (a,b) -> a.id to b.id }
        val selected = if (applyAll) joins else listOf(joins[boundary])
        val ids = selected.toSet()
        val remaining = project.transitions.filterNot { (it.fromId to it.toId) in ids }
        if (kind == TransitionEffects.CUT) return project.copy(transitions = remaining)
        val ms = if (JunctionTransitionPlan.contains(kind)) JunctionTransitionPlan.duration(durationMs)
            else durationMs.coerceIn(250L, 1000L)
        return project.copy(transitions = remaining + selected.map { (a,b) ->
            ClipTransition(a,b,kind,ms, keepMotion && JunctionTransitionPlan.contains(kind))
        })
    }
}
