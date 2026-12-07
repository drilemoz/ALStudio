from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
e=(p/'ExportEngine.kt').read_text(); q=(p/'VideoExportQuality.kt').read_text(); m=(p/'MainActivity.kt').read_text()
assert e.count('publishToGallery = onRenderedFrame == null && onPreviewReady == null') == 3
assert 'val copies = if (publishToGallery) 2L else 1L' in q
assert 'publishToGallery: Boolean = true' in q
assert 'publicationFreeBytes(target.length())' in e
for key in ('include_intro','include_outro'):
    assert f'getBoolean("{key}", true)' in m
    assert f'putBoolean("{key}", it)' in m
assert 'includeIntro = true; includeOutro = true; showBookends = true' not in m
assert 'pendingNewProjectName by rememberSaveable' in m
print('OK: reserva diferenciada, preferências de modelos e recriação do diálogo')
