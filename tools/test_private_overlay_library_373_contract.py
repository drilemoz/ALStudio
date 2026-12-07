#!/usr/bin/env python3
"""Structural integration only; Android media import and rendering require a device."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda name: (src / name).read_text()
store = read('PrivateOverlayLibrary.kt')
assert 'context.filesDir' in store and 'contentResolver.insert' not in store
assert 'MessageDigest.getInstance("SHA-256")' in store and 'nameWithoutExtension == hash' in store
assert 'Color.alpha(row[x]) > 5' in store and 'drawColor(Color.WHITE)' in store
assert 'finally { temp.delete() }' in store and 'mutex.withLock' in store
assert 'name="overlay_library"' in (root/'app/src/main/res/xml/diagnostic_file_paths.xml').read_text()
assert 'privateImage || privateCopy || libraryCopy' in read('ProjectMediaCopies.kt')
assert 'loadOverlay(uri)' in read('MainActivity.kt') and 'chooseLibrary = ' in read('MainActivity.kt')
assert 'Escolher tamanho' in read('PipScreen.kt') and 'resize(percent / 100f, pip.fitMode)' in read('PipScreen.kt')
assert 'Unir à próxima' in read('AutoSubtitlePanel.kt')
assert 'if (complete) cue.wordTimings + next.wordTimings else emptyList()' in read('AutoSubtitleScreen.kt')
print('OK: biblioteca privada, deduplicação, recorte, fundo branco, seleção de escala e união de legendas')
