from pathlib import Path
r=Path(__file__).resolve().parents[1]
src=r/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(src/(n+'.kt')).read_text()
mark,ui,preview,export,renderer,policy,style=map(read,('TextWatermark','TextWatermarkScreen','SubtitleScreen','VideoEffects','WatermarkFrameRenderer','WatermarkFramePolicy','WatermarkStylePanel'))
assert 'Cena fictícia criada com IA' in mark and 'p.textWatermark ?: TextWatermark.aiNotice()' in ui
assert 'draft = TextWatermark.aiNotice(draft.clipId)' in ui
assert 'val sizeSp: Int = 10' in mark and 'val opacity: Float = 0.85f' in mark
assert 'MIN_SIZE = 8' in policy and 'WatermarkFramePolicy.MIN_SIZE' in style
assert 'SIDE = .04f' in policy and 'BOTTOM = .15f' in policy
assert 'WatermarkFramePolicy.SIDE' in ui and 'WatermarkFramePolicy.BOTTOM' in ui
assert 'WatermarkFrameRenderer()' in preview and 'WatermarkFramePolicy.place(' in preview
assert 'watermarkRenderer.render(active, videoWidth, videoHeight)' in export
assert 'WatermarkFramePolicy.place(active.x, active.y, bitmap.width' in export
assert 'exportTexture(bitmap)' in export and 'setOverlayFrameAnchor(bitmap.width.toFloat() / texture.width - 1f' in export
assert 'Layout.getDesiredWidth' in renderer and 'availableH' in renderer and 'availableW' in renderer
assert 'SubtitleCaptionInk.outlineRadius' in renderer
assert (r/'app/src/test/java/alsistemas/alstudio/WatermarkFramePolicyTest.kt').exists()
assert (r/'app/src/androidTest/java/alsistemas/alstudio/WatermarkSafeFrameAndroidTest.kt').exists()
print('OK: aviso opcional, tamanho reduzido, área segura e bitmap compartilhado')
