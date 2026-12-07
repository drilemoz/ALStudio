from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
ui, model, center, chapter, standalone, library, gemini = map(read, ('FinalNarrationCaptionsDialog','ProjectStore','SubtitleNarrationCenterScreen','ChapterSceneImport','StandaloneVoiceTimelineImport','StandaloneVoiceLibrary','GeminiNarrationUi'))
assert 'FinalNarrationCaptionsDialog(project, onSave' in center
assert 'narrationText = preview.texts[i]' in chapter
assert 'narrationText = transcript' in standalone
assert 'narrationText = generatedTranscript' in gemini and 'narrationText = result.segment.text' in gemini
assert 'generatedTranscript = input' in gemini
assert '.put("narrationText"' in model and 'j.optString("narrationText"' in model
assert 'setProperty("narrationText"' in library and 'p.getProperty("narrationText"' in library
assert 'inspected.getOrPut(t.uri) { verifiedMediaDuration(context, Uri.parse(t.uri)) } != t.durationMs' in ui
assert 'it.narrationSourceDurationMs == it.durationMs' in ui
assert '!conflict' in ui and 'project.subtitles + cues' in ui
assert 'SubtitleDocumentWriter.save(context, cues, SubtitleFileExport.Format.SRT' in ui
assert 'GeminiTtsClient' not in ui and 'GeminiVideoCaptionClient' not in ui
print('OK: vínculo de roteiro, duração, prévia, preservação e SRT independente')
