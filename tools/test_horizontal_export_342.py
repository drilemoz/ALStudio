from pathlib import Path
r=Path(__file__).resolve().parents[1]
p=r/'app/src/main/java/alsistemas/alstudio'
policy=(p/'VideoExportFormatPolicy.kt').read_text()
engine=(p/'ExportEngine.kt').read_text()
ui=(p/'ExportScreen.kt').read_text()
assert 'ExportDestination.HORIZONTAL -> vertical to shortSide' in policy
assert 'HORIZONTAL.name -> HORIZONTAL' in policy
assert 'destination.hasFixedFrame && frameMode' in engine
assert 'destination.aspectRatio ?: exportPreviewAspect' in ui
assert 'destination==item' in ui and 'destination != item' in ui
assert 'HORIZONTAL_FIT' in (p/'PreviewOutputMode.kt').read_text()
assert 'HORIZONTAL_FILL' in (p/'PreviewOutputMode.kt').read_text()
assert 'destination.hasFixedFrame' in (p/'ExportSampleDialog.kt').read_text()
print('OK: horizontal, seleção distinta, enquadramento e prévias')
