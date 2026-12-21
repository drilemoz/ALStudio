from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda name: (src / (name + '.kt')).read_text()
ui = read('FrameTreatmentDialog')
editor = read('EditorScreen')
policy = read('FrameSnapshotProject')
assert 'mutableStateOf(FrameCaptureMode.CLEAN)' in ui
assert 'LaunchedEffect(session, retry, captureMode)' in ui
assert 'preview = loadPreview(captureMode)' in ui
assert 'onSave(currentTreatment, preview, captureMode)' in ui
assert editor.count('prepare(frozenProject, frozenMs, shortSide, captureMode)') == 2
assert 'CLEAN -> project.copy(clips = project.clips.map { it.copy(localizedBlur = null) }, overlays = emptyList(), subtitles = emptyList(),' in policy
assert 'textWatermark = null, transitions = emptyList()' in policy
assert 'NO_PIP -> project.copy(overlays = emptyList())' in policy
assert 'COMPLETE -> project' in policy
assert 'MediaOutputFolders.imagePath' in read('VideoFrameSaver')
assert 'MediaOutputFolders.videoPath' in read('GalleryVideoSaver')
assert 'MediaOutputFolders.audioPath' in read('QuickVideoSplitEngine')
assert all(label in read('MediaOutputFolders') for label in ['ALStudio Imagens', 'ALStudio Vídeos', 'ALStudio Áudios'])
assert 'SavedFrameDialog(uri)' in editor and 'ImageViewerDialog(uri, savedFrame = true' in read('SavedFrameDialog')
assert 'Intent.ACTION_VIEW' not in read('SavedFrameDialog')
assert 'captureModesNeverChangeSavedProject' in (root / 'app/src/test/java/alsistemas/alstudio/FrameSnapshotProjectTest.kt').read_text()
print('OK: captura limpa por padrão, modos independentes, cache, destino e abertura de PNG')
