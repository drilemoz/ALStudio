from pathlib import Path
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main/java/alsistemas/alstudio'
read=lambda name:(src/name).read_text()
ui=read('PipPrecisionControls.kt')
assert 'PipPrecisionControls(pip, sourceAspect, canvasAspect, onChange)' in read('PipScreen.kt')
assert 'listOf(0, 1, 2, 4, 6, 10)' in ui
assert 'OverlayEditorLogic.nearestPreset' in ui and 'OverlayEditorLogic.nudge' in ui
assert 'onChange(pip.copy(x = point.first, y = point.second, freePosition = free))' in ui
assert 'Maior tamanho sem corte' in read('PipScreen.kt')
assert 'current.outputDestination.aspectRatio ?: current.clips.firstOrNull()' in read('MainActivity.kt')
assert 'canvasAspect=p.outputDestination.aspectRatio ?: activeFrame' in read('EditorScreen.kt')
assert 'layer.x,layer.y,w,h,layer.freePosition' in read('TimelineDirectEdit.kt')
assert 'OverlayEditorLogic.position(a.x, a.width, a.freePosition)' in read('OverlayPlacement.kt')
assert 'OverlayEditorLogic.position(pip.x, wf, pip.freePosition)' in read('ExportEngine.kt')
assert 'OverlayEditorLogic.position(pip.x, wf, pip.freePosition)' in read('TimedImagePipOverlay.kt')
assert (root/'app/src/test/java/alsistemas/alstudio/PipPrecisionTest.kt').exists()
print('OK: integração de precisão com editor, persistência existente e validação de colisões')
