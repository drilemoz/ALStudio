from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
store = (src / 'PrivateOverlayLibrary.kt').read_text()
ui = (src / 'PrivateOverlayLibraryDialog.kt').read_text()
logic = (src / 'OverlayLibraryOrganization.kt').read_text()
assert 'overlay_library_organization' in store
for key in ('favorite:', 'category:', 'recent:'):
    assert f'"{key}$id"' in store
    assert f'.remove("{key}$id")' in store
assert store.index('check(file.delete())') < store.index('.remove("favorite:$id")')
assert ui.index('PrivateOverlayLibrary.recordSelection(context, file.name)') < ui.index('onUse(uri)')
assert 'OverlayLibraryOrganization.select(entries' in ui and 'refreshMetadata()' in ui
assert 'Normalizer.Form.NFD' in logic and 'OverlayLibraryFilter.RECENT' in logic
assert 'fun cleanCategory' in logic and 'requireEntry(context, id)' in store
print('OK: metadados privados, seleção recente, limpeza e integração de filtros')
