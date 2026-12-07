from pathlib import Path
s = (Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio/PrivateOverlayLibrary.kt').read_text()
assert s.index('mutex.withLock') < s.index('it.name.startsWith("import-")') < s.index('File.createTempFile')
assert 'it.name.endsWith(".partial")' in s
assert s.index('check(dir.usableSpace >= 32L * 1024 * 1024)') < s.index('File.createTempFile')
assert 'it.isFile && it.length() > 0 && it.name.matches' in s
assert 'openInputStream(source)!!' not in s
print('OK: limpeza restrita, reserva inicial e exclusão de entradas vazias')
