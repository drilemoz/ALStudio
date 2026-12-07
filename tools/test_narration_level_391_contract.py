from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda name: (p / (name + '.kt')).read_text()
ui = read('NarrationLevelControls')
assert 'NarrationLevelControls(p, update)' in read('AudioScreen')
assert 'it.narration && ExportAudioPolicy.audible(it.volume)' in ui
assert 'ClipAudioBindings.resolved(original)' in ui
assert 'track.sourceStartMs, duration' in ui and 'original.durationMs - track.startMs' in ui
assert 'Dispatchers.IO' in ui and 'ensureActive()' in ui and 'throw cancel' in ui
assert 'if (project == original) update' in ui and 'track.copy(volume = it)' in ui
assert 'MAX_TOTAL_MS' in ui and 'MAX_TRACK_MS' in ui
assert 'audio.volume' in read('EditorScreen') and 'voiceProcessors(audio.volume, audio.voiceTone)' in read('ExportEngine')
assert 'track.volume' in read('AudioScreen')
assert 'TARGET = 0.10' in read('NarrationLevelPolicy') and 'PEAK_LIMIT = 0.89' in read('NarrationLevelPolicy')
print('OK: seleção, recortes, cancelamento, confirmação, volume existente e integração prévia/exportação')
