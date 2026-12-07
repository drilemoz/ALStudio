from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (src / n).read_text()
store = read('PrivateOverlayLibrary.kt')
rename = store[store.index('suspend fun rename'):store.index('suspend fun delete')]
assert 'putString(file.name, clean).commit()' in rename and 'renameTo' not in rename
remove = store[store.index('suspend fun delete'):store.index('suspend fun save')]
assert remove.index('mutex.withLock') < remove.index('references.scan(active)') < remove.index('check(usage[id].isNullOrEmpty())') < remove.index('check(file.delete())') < remove.index('remove(id)')
assert 'requireEntry(context, id)' in remove
refs = read('OverlayLibraryReferences.kt')
assert 'store.readForLibraryProtection()' in refs and 'recovery.readForLibraryProtection()' in refs
assert 'backups.forEachLibraryProtection' in refs and 'active.distinct()' in refs
assert 'parts.size == 2' in refs and 'parts[0] == "overlay_library"' in refs
assert 'check(!result.usedBackup)' in read('ProjectStore.kt')
ui = read('PrivateOverlayLibraryDialog.kt')
assert 'Excluir mídia privada?' in ui and 'usage != null && used.isEmpty()' in ui
assert 'files.sumOf { it.length() }' in ui and 'file.length()' in ui
assert 'Ver projetos e backups' in ui and 'Nome de exibição' in ui
assert 'projectSession.draftBaseline' in read('MainActivity.kt')
print('OK: renomeação sem mudar URI, índice de referências, confirmação e bloqueio de exclusão')
