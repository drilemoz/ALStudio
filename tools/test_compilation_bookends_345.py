from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
m = (p/'MainActivity.kt').read_text(); d = (p/'CompilationBookendsDialog.kt').read_text()
assert 'persistedUriPermissions.any' in m and 'it.isReadPermission' in m
assert 'request.createNew && importTarget.compilation && includeIntro' in m
assert 'request.createNew && importTarget.compilation && includeOutro' in m
assert 'head?.clips.orEmpty() + imported.clips + tail?.clips.orEmpty()' in m
assert 'projectSession.append(importTarget, ordered' in m
assert 'throw cancelled' in m and 'ClipImportBatch(emptyList(), 1)' in m
assert 'compilationPrefs.edit().remove' in m and 'onClick = onContinue' in d
assert 'ambos' in d.lower() and 'somente os vídeos selecionados' in d
print('OK: modelos opcionais, acesso persistente, ordem e tratamento de mídia indisponível (contrato estrutural)')
