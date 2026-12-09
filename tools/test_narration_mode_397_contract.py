from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n+'.kt')).read_text()
main, ui, home, route, state, studio, nav = map(read, ('MainActivity','NarrationModeScreen','HomeScreens','NarrationRoute','EditorWorkspaceState','StandaloneTextToVoiceScreen','EditorNavigation'))
assert '"Vídeo narrado"' in read('HomeCreateProjectDialog') and 'onNarration = { panel = ""; onNarrationMode() }' in home and 'navTo("narration_projects")' in main
assert 'NarrationProjectPicker(projects' in main and 'openProject(it.id, true)' in main
assert 'projectSession.beginNew(ClipAudioBindings.pruneDeleted(updated))' in main
assert 'workspace.narrationMode = mediaOrigin == "narration_projects"' in main
assert 'if ((screen == "editor" || screen == "narration_mode") && destination == "home")' in main
assert 'projectSession.hasPendingChanges' in main and 'pendingExitEditor = true' in main
assert 'NarrationModeScreen(project' in route and 'onOpenMode = { workspace.narrationMode = true' in route
for component in ['VisualNarrationDialog(', 'TravelDiaryDialog(', 'FinalNarrationCaptionsDialog(']:
    assert component in ui
for target in ['editor','subtitles','narration','audio','export']:
    assert f'onNavigate("{target}")' in ui
assert 'onPosition((it.toDouble() * duration)' in ui
assert 'draft.entryPanel.value == NarrationEntryPanel.PROFILES' in studio
assert 'draft.entryPanel.value == NarrationEntryPanel.CHAPTERS' in studio
assert 'LaunchedEffect(draft) { draft.entryPanel.value = NarrationEntryPanel.SCRIPT }' in studio
assert 'values.size !in 9..10' in state and 'values.getOrNull(9) == "narration_mode"' in state
assert 'narrationMode = false' in state
assert 'GeminiTtsClient(' not in ui and 'project.copy(' not in ui
assert '"narration_mode"' in nav
print('OK: modo dedicado, projeto compartilhado, salvamento, atalhos e retorno')
