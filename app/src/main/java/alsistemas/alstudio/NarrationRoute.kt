package alsistemas.alstudio

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** Agrupa as novas rotas sem aumentar a responsabilidade da Activity. */
@Composable
internal fun NarrationRoute(route: String, project: VideoProject, workspace: EditorWorkspaceState,
    narrationDraft: GeminiNarrationDraft, script: StandaloneVoiceDraft, back: () -> Unit,
    navigate: (String) -> Unit, save: (VideoProject) -> Boolean, latest: () -> VideoProject?) {
    val context = LocalContext.current
    val settings = { workspace.previous = route; workspace.screen = "gemini_settings" }
    when (route) {
        "narration" -> SubtitleNarrationCenterScreen(project,
            cursorMs = workspace.positionMs, selectedId = workspace.selectedSubtitleId, draft = narrationDraft,
            scriptHasDraft = script.text.value.isNotBlank() || script.generated.value != null,
            onBack = back, onOpenVoices = { navigate("narration_voices") },
            onOpenScript = { navigate("narration_script") },
            onImportScript = { text, start ->
                script.text.value = text
                script.generated.value = null
                script.tone.value = null
                script.frozenWindows.value = emptyList()
                script.mode.value = VoiceStudioMode.CONTINUOUS
                script.feedback.value = "Roteiro copiado das legendas, sem alterar o original."
                script.apiUsage.value = ""
                workspace.positionMs = start.coerceIn(0L, project.durationMs)
                navigate("narration_script")
            }, onOpenGeminiSettings = settings, onSave = save)
        "narration_voices" -> if (VoiceIaSubtitleGate.hasCues(project)) VoiceIaScreen(project,
            back = back, onSave = save, initialCueId = workspace.selectedSubtitleId,
            openGeminiSettings = settings)
        else VoiceIaSubtitleGateScreen(back) { workspace.screen = "subtitles" }
        "narration_script" -> StandaloneTextToVoiceScreen(onBack = back,
            onOpenGeminiSettings = settings, draft = script, projectClipWindows = project.clips.map { it.durationMs },
            onAddToEditor = StandaloneVoiceTimelineImport.callback(context, project,
                workspace.positionMs, latest, save) { workspace.screen = "audio" })
    }
}
