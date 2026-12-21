from pathlib import Path
s = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
editor = (s/'EditorScreen.kt').read_text()
renderer = (s/'FrameSnapshotRenderer.kt').read_text()
saver = (s/'VideoFrameSaver.kt').read_text()
assert 'frameFilterOpen = true' in editor and 'FrameTreatmentDialog(' in editor
assert 'job, name, treatment' in editor
assert 'job.targetInVideoMs, fileName, treatment' in renderer
assert 'job.sourceFrame, fileName, treatment' in renderer
assert saver.count('return saveTreated(') == 4  # inclui captura preparada no cache privado
assert 'FrameEnhancement.apply(bitmap, treatment, checkCancelled)' in saver
assert 'bitmap.recycle()' in saver and 'CompressFormat.PNG' in saver
assert 'VideoFrameSaver.save(context.applicationContext, source, pngName)' in editor
print('OK: tratamento opcional nos dois caminhos, fallback original e PNG')
