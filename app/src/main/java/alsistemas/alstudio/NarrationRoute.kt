package alsistemas.alstudio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext

/** Agrupa as novas rotas sem aumentar a responsabilidade da Activity. */
@Composable
internal fun NarrationRoute(route: String, project: VideoProject, workspace: EditorWorkspaceState,
    narrationDraft: GeminiNarrationDraft, script: StandaloneVoiceDraft, back: () -> Unit,
    navigate: (String) -> Unit, save: (VideoProject) -> Boolean, latest: () -> VideoProject?, protectingMedia: Boolean = false) {
    val context = LocalContext.current
    val settings = { workspace.previous = route; workspace.screen = "gemini_settings" }
    fun importText(text: String, start: Long, feedback: String) {
        script.entryPanel.value = NarrationEntryPanel.SCRIPT
        script.activeChapter.value = null
        script.text.value = text
        script.generated.value = null
        script.tone.value = null
        script.frozenWindows.value = emptyList()
        script.mode.value = VoiceStudioMode.CONTINUOUS
        script.feedback.value = feedback
        script.apiUsage.value = ""
        workspace.positionMs = start.coerceIn(0L, project.durationMs)
        navigate("narration_script")
    }
    when (route) {
        "narration_preview" -> NarrationPreviewScreen(project, workspace.positionMs, back) { workspace.positionMs = it }
        "narration_mode" -> {
            val store = remember(context) { NarrationGuideStore(context) }
            val recovered = remember(project.id) { runCatching { store.load(project.id) } }
            var progressIssue by remember(project.id) { mutableStateOf(
                if (recovered.isFailure) "Progresso local ilegível. Uma nova confirmação substituirá apenas o checklist." else null) }
            val guide = if (workspace.narrationGuide.projectId == project.id) workspace.narrationGuide
                else recovered.getOrNull() ?: NarrationGuideSession(project.id)
            NarrationModeScreen(project, workspace.positionMs, script,
            storedGuide = guide, progressIssue = progressIssue,
            onGuideChange = {
                workspace.narrationGuide = it
                progressIssue = if (store.save(it)) null else "Não foi possível salvar o progresso. Ele permanece apenas nesta sessão; tente novamente."
            },
            onBack = back, onNavigate = navigate, onSave = save,
            onPosition = { workspace.positionMs = it }, protectingMedia = protectingMedia,
            onImportVisual = { text, start -> importText(text, start, "Roteiro visual aplicado. Legendas e arquivos preservados.") },
            onImportDiary = { text, start -> importText(text, start, "Anotações copiadas. Use IA do roteiro → Revisão documental.") })
        }
        "narration" -> SubtitleNarrationCenterScreen(project,
            cursorMs = workspace.positionMs, selectedId = workspace.selectedSubtitleId, draft = narrationDraft,
            scriptHasDraft = script.text.value.isNotBlank() || script.generated.value != null,
            onBack = back, onOpenVoices = { navigate("narration_voices") },
            onOpenScript = { navigate("narration_script") },
            onImportScript = { text, start ->
                importText(text, start, "Roteiro copiado das legendas, sem alterar o original.")
            }, onOpenGeminiSettings = settings, onSave = save, visualOptions = script.documentary.value,
            onImportVisual = { text, start -> importText(text, start, "Roteiro visual aplicado. Legendas e arquivos preservados.") },
            onImportDiary = { text, start -> importText(text, start, "Anotações copiadas. Use IA do roteiro → Revisão documental para transformá-las em narração.") },
            onOpenMode = { workspace.narrationMode = true; navigate("narration_mode") })
        "narration_voices" -> if (VoiceIaSubtitleGate.hasCues(project)) VoiceIaScreen(project,
            back = back, onSave = save, initialCueId = workspace.selectedSubtitleId,
            openGeminiSettings = settings)
        else VoiceIaSubtitleGateScreen(back) { workspace.screen = "subtitles" }
        "narration_script" -> {
            val chapterSource = remember(project.subtitles, project.durationMs) {
                SubtitleNarrationCenterPolicy.batches(project.subtitles.map {
                    NarrationSubtitleLine(it.id, it.text, it.startMs, it.endMs)
                }, project.durationMs).joinToString("\n\n") { it.text }
            }
            StandaloneTextToVoiceScreen(onBack = back,
                onOpenGeminiSettings = settings, draft = script, projectClipWindows = project.clips.map { it.durationMs },
                onAddToEditor = StandaloneVoiceTimelineImport.callback(context, project,
                    workspace.positionMs, latest, save) { workspace.screen = "audio" },
                chapterScope = "project:${project.id}", chapterSubtitleSource = chapterSource,
                chapterImporter = ChapterSceneImport(context, project, workspace.positionMs, latest, save) {
                    workspace.screen = "audio"
                })
        }
    }
}
