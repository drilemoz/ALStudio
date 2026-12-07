from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n+'.kt')).read_text()
ui, route, state = map(read, ('NarrationModeScreen','NarrationRoute','EditorWorkspaceState'))
assert 'workspace.narrationGuide.forProject(project.id)' in route
assert 'onGuideChange = { workspace.narrationGuide = it }' in route
assert 'narrationGuide = NarrationGuideSession()' in state
assert 'narrationGuide' not in state.split('internal fun snapshotTokens()')[1]
assert 'guide.copy(guided = !guide.guided)' in ui
assert 'go(guide.step.next())' in ui and 'go(guide.step.previous())' in ui
assert 'enabled = blocker == null && !protectingMedia' in ui
assert '(!guide.guided || blocker == null)' in ui
assert 'ClipAudioBindings.resolved(project).any' in ui
assert 'it.narration && it.volume > 0f && it.durationMs > 0L' in ui
for step in ['MEDIA','CONTEXT','SCRIPT','VOICE','MIX','CAPTIONS','EXPORT']:
    assert f'visible(NarrationGuideStep.{step})' in ui
assert 'Posição na sequência, não porcentagem de conclusão' in ui
assert 'GeminiTtsClient(' not in ui and 'project.copy(' not in ui
print('OK: integração do guia, ferramentas livres, bloqueios, estado transitório')
