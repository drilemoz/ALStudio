#!/usr/bin/env python3
"""Source-level checks for local, non-destructive blur routing."""
from pathlib import Path
d=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(n):return (d/n).read_text()
store=read('ProjectStore.kt')
assert 'val localizedBlur: LocalizedBlur? = null' in store
assert 'LocalizedBlur.read(j.optJSONObject("localizedBlur"))' in store
assert '.put("localizedBlur", localizedBlur?.safe()?.json())' in store
editor=read('EditorScreen.kt')
assert 'LocalizedBlurDialog(clip,blurSourceMs' in editor and 'commitWithUndo(p.copy(clips=p.clips.map' in editor
assert 'if(!it.isImage && (all || it.id==clip.id)) it.copy(localizedBlur=region)' in editor
dialog=read('LocalizedBlurDialog.kt')
assert 'detectDragGestures(' in dialog and 'LocalizedBlurPreview.render(input,safe)' in dialog
assert 'save(safe)' in dialog and 'save(null)' in dialog
effect=read('LocalizedBlurEffect.kt')
assert 'float topY = 1.0-vUv.y;' in effect and 'gl_FragColor = original;' in effect
assert 'return Size(inputWidth,inputHeight)' in effect and 'sum/81.0' in effect
export=read('ExportEngine.kt')
assert 'effects.add(0, LocalizedBlurEffect(it))' in export
assert 'heldFrames, ::imageLayout' in export
snap=read('FrameSnapshotProject.kt')
assert 'it.copy(localizedBlur = null)' in snap and '&& clip.localizedBlur == null' in snap
print('OK: região fixa, edição reversível, fonte intacta, efeito antes de camadas e captura limpa preservada')
