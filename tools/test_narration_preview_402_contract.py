from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n+'.kt')).read_text()
editor, mode, route, nav, preview = map(read, ('EditorScreen','NarrationModeScreen','NarrationRoute','EditorNavigation','NarrationPreviewScreen'))
assert 'onNavigate("narration_preview")' in mode and 'enabled = hasMedia && !protectingMedia' in mode
assert '"narration_preview" -> NarrationPreviewScreen' in route
assert nav.count('"narration_preview"') == 3
assert 'narrationPreview = true' in preview and 'onUpdate = { false }' in preview
assert 'if (narrationPreview) 1f else playbackVm.speed' in editor
assert 'if (!narrationPreview && imageFrameDraft == null)' in editor
assert 'if (narrationPreview) return' in editor
assert 'NarrationPreviewControls(' in editor and 'NarrationPreviewPolicy.near' in editor
assert 'LiveSubtitleLayers(' in editor and 'ProjectNarrationMix(p)' in editor and 'TrackAudioPreview(' in editor
assert 'onValueChangeFinished' in preview and 'NarrationPreviewPolicy.jump' in preview
assert 'GeminiTtsClient(' not in preview and 'project.copy(' not in preview
print('OK: prévia somente leitura, player compartilhado, busca, volume local e retorno')
