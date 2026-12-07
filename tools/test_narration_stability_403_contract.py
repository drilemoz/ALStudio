from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n+'.kt')).read_text()
ui, controls, editor, policy, dialog = map(read, ('NarrationModeScreen','NarrationModeControls','EditorScreen','NarrationPreflight','NarrationPreflightDialog'))
assert 'NarrationPreflight.inspect' in ui and 'preflight.activeCount > 0' in ui
assert 'showReset = true' in ui and 'onGuideChange(guide.resetReview())' in ui
assert 'Reiniciar checklist' in controls and 'Cancelar' in ui
assert 'showPreflight = true' in ui and 'NarrationPreflightDialog(preflight' in ui
assert 'narrationPreview || it.isImage' in editor and 'if (!narrationPreview) quickAudioId?.let' in editor
assert 'audio.volume > 0f && NarrationPreviewPolicy.near' in editor
assert 'Não verifica arquivos' in dialog and 'Gemini' not in policy + dialog
print('OK: diagnóstico local, reinício confirmado e prévia dedicada sem trabalho de edição')
