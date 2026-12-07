from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n+'.kt')).read_text()
ui, route, state = map(read, ('NarrationModeScreen','NarrationRoute','EditorWorkspaceState'))
assert 'workspace.narrationGuide.projectId == project.id' in route
assert 'workspace.narrationGuide = it' in route
assert 'narrationGuide = NarrationGuideSession()' in state
assert 'narrationGuide' not in state.split('internal fun snapshotTokens()')[1]
assert 'guide.copy(guided = !guide.guided)' in ui
assert 'guide.advance(false' in ui and 'go(guide.step.previous())' in ui
assert 'enabled = blocker == null && !protectingMedia' in ui
assert '(!guide.guided || blocker == null)' in ui
assert 'ClipAudioBindings.resolved(project).filter { it.narration }' in ui
assert 'preflight.activeCount > 0' in ui and 'NarrationPreflight.inspect' in ui
policy = read('NarrationPreflight')
assert 'track.volume <= 0f' in policy and 'track.durationMs <= 0L' in policy
assert 'track.startMs >= total' in policy and 'track.startMs < 0L' in policy and '!track.hasUri' in policy
for step in ['MEDIA','CONTEXT','SCRIPT','VOICE','MIX','CAPTIONS','EXPORT']:
    assert f'visible(NarrationGuideStep.{step})' in ui
assert 'guide.step.ordinal + 1' in ui and 'guide.reviewed.size + guide.skipped.size' in ui
assert 'GeminiTtsClient(' not in ui and 'project.copy(' not in ui
print('OK: integração do guia, ferramentas livres, bloqueios, estado de navegação')
