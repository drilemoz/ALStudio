from pathlib import Path
d=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
share=(d/'SharedMediaActivity.kt').read_text()
main=(d/'MainActivity.kt').read_text()
bridge=(d/'SharedVideoEditorTransfer.kt').read_text()
policy=(d/'SharedVideoEditorPolicy.kt').read_text()
auto=(d/'AutoLastFrame.kt').read_text()
for token in ('SharedMediaSummary(item)', 'alStudioColorScheme(preference)', 'CompactIconTile(action.label', 'Novo projeto', 'Adicionar a projeto', 'videos.map { it.uri }', 'batch.orEmpty()', 'sortedByDescending { it.updated }', 'AutoLastFrame.captureShared'):
    assert token in share, token
for token in ('ClipData.newRawUri','FLAG_GRANT_READ_URI_PERMISSION','FLAG_ACTIVITY_SINGLE_TOP','FLAG_ACTIVITY_CLEAR_TOP','SharedVideoEditorPolicy.decide','SharedVideoEditorTransfer.cancel()','onImport(request.uris)'):
    assert token in bridge, token
assert 'putExtra(' not in bridge
assert 'importVideoClips(it, persistDocumentAccess = false)' in main
assert 'pendingPicker = "append"; openGallery("editor", "append")' in main
assert 'if (project?.id != id || !projectSession.isEditingDraft) openProject(id)' in main
assert 'pendingExitEditor = false; SharedVideoEditorTransfer.cancel()' in main
assert 'if (busy || recovery || screen == "export")' in policy
assert 'dirty && (target == null || target != current)' in policy
assert 'action == "append" && current == target' in policy
assert 'suspend fun captureShared' in auto and 'withContext(dispatcher)' in auto
print('OK: compartilhamento integrado, seleção de projeto, proteção de rascunhos e reutilização da captura')
