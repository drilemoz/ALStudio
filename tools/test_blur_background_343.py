from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
assert 'BLUR("Fundo desfocado")' in (p/'VideoExportFormatPolicy.kt').read_text()
assert 'BlurBackgroundEffect(blurCanvas.first, blurCanvas.second)' in (p/'ExportEngine.kt').read_text()
assert 'onOutputChange(destination.name, VerticalFrameMode.BLUR.name)' in (p/'ExportScreen.kt').read_text()
s=(p/'BlurBackgroundEffect.kt').read_text()
assert 'return Size(width, height)' in s and 'p/fit + 0.5' in s and 'p*crop + 0.5' in s
assert 'super.release()' in s
print('OK: integração estrutural do fundo desfocado')
