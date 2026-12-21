from pathlib import Path
d=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
engine=(d/'ExportEngine.kt').read_text()
inspector=(d/'ExportMp4Inspector.kt').read_text()
assert 'val originalAudioMissing = !temporary.audio' in engine
assert 'expectedAudio || temporary.audio, project.durationMs' in engine
assert 'ExportIntegrity.checkLength' in inspector and 'extractor.sampleTrackIndex == index' in inspector
assert engine.index('withContext(Dispatchers.IO) {\n                    validateSources(project)') < engine.index('begin(visuals)')
assert 'setVideoMimeType(MimeTypes.VIDEO_H264)' in engine and 'setAudioMimeType(MimeTypes.AUDIO_AAC)' in engine
assert 'setEnableFallback(true)' in engine
assert 'selected=maxStart' in (d/'ExportSampleDialog.kt').read_text()
print('OK: validação de amostras e duração, proteção do áudio original e atalhos de teste')

ui=(d/'ExportScreen.kt').read_text()
assert 'previewPlayer.clearMediaItems()' in ui and '!working && sampleStart == null' in ui
assert 'index.projectPosition(exportClipIndex,previewPlayer.currentPosition)' in ui
