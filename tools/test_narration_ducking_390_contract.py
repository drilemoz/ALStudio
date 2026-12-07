from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
model = read('ProjectStore')
assert 'val narration: Boolean = false' in model and 'j.optBoolean("narration", false)' in model
assert '.put("narrationDuckingPercent", narrationDuckingPercent)' in model
assert 'narration = true' in read('ChapterSceneImport') and 'narration = true' in read('StandaloneVoiceTimelineImport')
assert read('GeminiNarrationUi').count('narration = true') == 3
mix = read('ProjectNarrationMix')
assert 'ClipAudioBindings.resolved(project)' in mix and 'ExportAudioPolicy.audible(it.volume)' in mix
assert 'windows { it.narration }' in mix and 'if (legacyDub)' in mix
for name in ['EditorScreen', 'AudioScreen', 'ExportEngine']:
    assert 'ProjectNarrationMix(' in read(name) and 'narrationMix' in read(name)
assert 'mix.gain(base, legacyDub, ms)' in read('ExportEngine')
assert 'clipStart + frames * 1000L' in read('ExportEngine')
assert 'NarrationTrackControl(track)' in read('AudioScreen')
assert 'listOf(10, 25, 40, 100)' in read('NarrationDuckingControls')
print('OK: persistência, novas inserções, seleção manual, prévias e exportação')
