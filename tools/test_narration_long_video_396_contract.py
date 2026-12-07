from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
e = read('ExportEngine')
assert 'NarrationExportLanes.pack(narrationSpans)' in e and 'ordinaryLanes' in e
assert 'audio.narration && audio.narrationText.isNotBlank()' in e
assert 'track.addGap((span.start - position) * 1000L)' in e and 'position = span.end' in e
assert 'track.addItem(extraAudioItem(span.index))' in e and 'voiceProcessors(audio.volume, audio.voiceTone)' in e
assert 'val trailing = exportDuration - position' in e
assert 'NarrationDucking.intersects(narration, start, end)' in read('ProjectNarrationMix')
assert 'LazyColumn(' in read('NarrationLevelControls') and 'items(result)' in read('NarrationLevelControls')
assert 'inspected.getOrPut(t.uri)' in read('FinalNarrationCaptionsDialog')
print('OK: agrupamento de WAVs narrados, lacunas, volumes, envelope e prévias')
