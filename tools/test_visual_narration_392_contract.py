from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
ui, policy, extractor, client, center, route = map(read, ('VisualNarrationDialog','VisualNarrationPolicy','SubtitleLipSyncFrames','GeminiVideoCaptionClient','SubtitleNarrationCenterScreen','NarrationRoute'))
assert 'Narrar pelas imagens' in center and 'VisualNarrationDialog(project' in center
assert 'onImportVisual = { text, start -> importText' in route
assert 'Autorizar envio e gerar roteiro' in ui and 'onClick = ::generate' in ui
assert 'onClick = ::extract' in ui and 'Checkbox(checked = time in selected' in ui
assert 'frames.filter { it.sample.timelineMs in selected }' in ui
assert 'JSONObject.quote(notes)' in ui and 'Copiar legendas do intervalo' in ui
assert 'suggestion?.let { onImport(it, start) }' in ui and 'enabled = !busy && suggestion != null' in ui
assert 'job?.cancel(); client.cancel()' in ui and 'Dispatchers.IO' in extractor
assert 'extractNarration' in extractor and 'frame(source, sample.sourceMs)' in extractor
assert 'MAX_FRAMES = 8' in policy and 'MAX_JPEG = 60 * 1024' in policy and '!clip.isImage' in policy
assert 'VisualNarrationPolicy.validFrames(visualFrames) else visualFrames.isEmpty()' in client
assert 'frame.sample.timelineMs' in client and 'frame.sample.uri' not in client
assert '"image/jpeg"' in client and 'GeminiRecoveryRoute.VISUAL' in client
assert 'candidate?.optString("finishReason") != "STOP"' in client
assert 'GeminiInvalidResult' in ui and 'DocumentaryNarrationPolicy::valid' in ui
assert 'project.copy(' not in ui and 'GeminiTtsClient' not in ui
print('OK: seleção local, autorização, limites, transporte, revisão e aplicação visual')
