from pathlib import Path
root = Path(__file__).resolve().parents[1]
s = (root/'app/src/main/java/alsistemas/alstudio/MediaBrowser.kt').read_text()
for token in ('MediaStore.MediaColumns.SIZE', 'MediaStore.MediaColumns.WIDTH', 'MediaStore.MediaColumns.HEIGHT', 'Total selecionado:', 'Resolução indisponível', 'Tamanho indisponível', 'selected.indexOf(it.uri.toString())'):
    assert token in s, token
assert 'val sizeBytes: Long? = null' in s
assert 'selectedEntries.sumOf { it.sizeBytes ?: 0L }' in s
print('OK: metadados da galeria e ordem de importação')
