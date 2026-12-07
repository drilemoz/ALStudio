from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
m=(p/'ProjectStore.kt').read_text(); e=(p/'EditorScreen.kt').read_text(); x=(p/'ExportScreen.kt').read_text(); a=(p/'MainActivity.kt').read_text(); policy=(p/'PreviewOutputMode.kt').read_text()
for field in ('outputDestinationId','outputFrameModeId'):
    assert f'val {field}: String? = null' in m
    assert f'.put("{field}", {field})' in m
    assert f'j.optString("{field}")' in m
    assert f'p.copy({field} =' in e
assert 'p.outputDestination.aspectRatio' in e and 'configureExportPreviewFrame(it, cropPreview)' in e
assert 'val destination = p.outputDestination' in x and 'val frameMode = p.outputFrameMode' in x
assert 'onOutputChange = { destination, frameMode ->' in a
assert 'write(it.copy(outputDestinationId = destination, outputFrameModeId = frameMode))' in a
assert 'if (compilation) ExportDestination.HORIZONTAL.name' in policy
assert 'if (compilation) VerticalFrameMode.BLUR.name' in policy
print('OK: formato compartilhado, persistência opcional e prévia')
