from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
policy=(p/'VideoExportFormatPolicy.kt').read_text(); shader=(p/'BlurBackgroundEffect.kt').read_text(); engine=(p/'ExportEngine.kt').read_text(); export=(p/'ExportScreen.kt').read_text(); editor=(p/'EditorScreen.kt').read_text()
for mode,i in [('NAVY',1),('GRAPHITE',2),('WARM',3)]:
    assert f'{mode} -> {i}' in policy
assert 'else -> 0' in policy and '?: FIT' in policy
assert 'gl.setFloatUniform("uStyle", backgroundStyle.toFloat())' in shader
assert 'p/fit + 0.5' in shader and 'else if (uStyle > 0.5)' in shader
assert 'frameMode.backgroundStyle != 0' in engine and 'blurCanvas != null && !hasImageFrame' in engine
assert 'onOutputChange(destination.name, mode.name)' in export
assert 'VerticalFrameMode.entries.forEach' in editor and 'p.copy(outputFrameModeId = mode.name)' in editor
print('OK: cores, preservação do enquadramento e integração estrutural')
