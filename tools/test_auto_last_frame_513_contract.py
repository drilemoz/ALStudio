from pathlib import Path
d=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
main=(d/'MainActivity.kt').read_text()
auto=(d/'AutoLastFrame.kt').read_text()
dialog=(d/'ProjectAppNoticeDialogs.kt').read_text()
# New projects capture every selected video before the editor/player is created.
assert 'if (request.createNew) AutoLastFrame.captureBeforeEditor' in main
assert 'if (!enabled(context) || acceptedClips(project, selected).isEmpty())' in auto
assert main.index('AutoLastFrame.captureBeforeEditor(context, updated, imported.clips)') < main.index('projectSession.beginNew(ClipAudioBindings.pruneDeleted(updated))')
assert '{ capturingInitialFrame = it }' in main and 'finally { onProgress(false) }' in auto
assert 'if (request.createNew) initialCapture?.let { AutoLastFrame.notifyResult(context, it) }\n            else AutoLastFrame.enqueue' in main
assert 'ActiveMediaImportDialog(capturingFrame = capturingInitialFrame)' in main
assert 'Capturando o último quadro…' in dialog
# Single worker; successful notification only after the PNG was published.
assert 'worker.asCoroutineDispatcher()' in auto and 'withContext(dispatcher)' in auto
assert auto.index('save(context, project.title, index + 1, clip, checkCancelled)') < auto.index('saved++')
assert 'saved == 1 && failed == 0 -> "Último quadro capturado e salvo"' in auto
assert 'failed > 0 -> "Não foi possível capturar o último quadro"' in auto
assert 'Handler(Looper.getMainLooper()).post' in auto
assert 'notifyResult(app, capture(app, project, selected))' in auto
assert 'jobContext.ensureActive()' in auto
assert 'catch (cancelled: CancellationException)' in auto
print('OK: primeira importação antes do player, aviso honesto de sucesso/falha, fila compartilhada')
