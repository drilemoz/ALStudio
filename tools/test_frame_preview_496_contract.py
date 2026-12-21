from pathlib import Path
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main/java/alsistemas/alstudio'
read=lambda name:(src/name).read_text()
ui=read('FrameTreatmentDialog.kt')
editor=read('EditorScreen.kt')
session=read('FramePreviewSession.kt')
renderer=read('FrameSnapshotRenderer.kt')
saver=read('VideoFrameSaver.kt')
assert 'usePlatformDefaultWidth = false' in ui and 'systemBarsPadding()' in ui
assert 'Image(remember(image)' in ui and 'ContentScale.Fit' in ui
assert 'Text("Antes")' in ui and 'Text("Depois")' in ui
assert 'FrameFilter.entries.chunked(2)' in ui and 'RadioButton(' not in ui
assert 'Slider(value = strength' in ui and 'strength - 5f' in ui and 'strength + 5f' in ui
assert 'enabled = !loading && !waitingForFilter' in ui
assert 'Dispatchers.Default' in ui and 'jobContext.ensureActive()' in ui
assert 'checkCancelled()' in read('FrameEnhancement.kt')
assert 'FramePreviewPolicy.sampleSize(width, height)' in session
assert 'MAX_PREVIEW_EDGE = 960' in read('FramePreviewPolicy.kt')
assert 'app.cacheDir' in session and 'bitmap.compress(Bitmap.CompressFormat.PNG, 100' in session
cache=session.split('fun cacheFrame(',1)[1].split('fun save(',1)[0]
assert 'MediaStore' not in cache and 'VideoFrameSaver.save' not in cache
assert 'bitmap.recycle()' in cache and 'if (!committed || closed) file.delete()' in cache
assert 'alstudio-frame-draft-' in read('ExportOrphanCleanup.kt')
assert 'frameCaptureProject = p' in editor and 'framePreviewSession = FramePreviewSession(context)' in editor
assert 'FrameSnapshotRenderer.preview(context.applicationContext, job, session)' in editor
assert 'val job = preview?.job ?: run' in editor
assert 'session.save(name, treatment) { task.ensureActive() }' in editor and 'FrameSnapshotRenderer.save(context.applicationContext, job, name, treatment)' in editor
assert 'session.close()' in editor and 'onDispose { framePreviewSession?.close() }' in editor
assert 'VideoFrameSaver.readSourceFrame' in renderer and 'VideoFrameSaver.readRenderedFrame(file, job.targetInVideoMs)' in renderer
assert 'return saveTreated(context, bitmap, name, treatment, checkCancelled)' in saver
assert 'FrameEnhancement.apply(bitmap, treatment, checkCancelled)' in saver
assert 'VisibleFrameCapture.copy' not in editor
assert (root/'app/src/androidTest/java/alsistemas/alstudio/FramePreviewSessionAndroidTest.kt').exists()
print('OK: captura congelada, cache privado, prévia real, comparação, ajuste, resolução completa e cancelamento')
