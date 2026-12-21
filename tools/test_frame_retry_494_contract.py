from pathlib import Path
src = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
saver = (src/'VideoFrameSaver.kt').read_text()
policy = (src/'FrameDecodePolicy.kt').read_text()
editor = (src/'EditorScreen.kt').read_text()
renderer = (src/'FrameSnapshotRenderer.kt').read_text()
privacy = (src/'DiagnosticPrivacy.kt').read_text()
assert 'sdk >= 30' in policy
assert 'Attempt(Source.PRIMARY, sdk >= 30), Attempt(Source.DESCRIPTOR, false)' in policy
assert 'source.readCodec(requestedMs, checkCancelled)' in saver
assert 'source.read(attempt.source)' in saver
assert 'openAssetFileDescriptor(uri, "r")' in saver
assert 'it.setDataSource(asset.fileDescriptor, asset.startOffset, length)' in saver
assert 'else retriever.getFrameAtTime(timeUs, option)' in saver
assert 'FrameDecodePolicy.timeUs(requestedMs, duration)' in saver
assert 'if (bitmap != null)' in saver and 'return bitmap' in saver
assert 'if (keyframe) MediaMetadataRetriever.OPTION_CLOSEST_SYNC' in saver
assert 'else MediaMetadataRetriever.OPTION_CLOSEST' in saver
assert 'keyframe: Boolean = false' in saver and 'keyframe = true' in saver
assert 'frameKeyframeFallback = FrameRecoveryCandidate' in editor and 'kind == FrameFailureKind.DECODE' in editor
assert editor.count('VideoFrameSaver.saveNearestKeyframe(') == 1
assert editor.index('Alternativas de captura') < editor.index('VideoFrameSaver.saveNearestKeyframe(')
assert 'inclusive fora do trecho cortado' in editor
assert 'renderJob.copy(directSourceFrame = false)' in editor and '_render_compat.png' in editor
assert 'candidate.copy(renderJob = null)' in editor
assert 'createScaledBitmap' not in saver
for kind in ('SOURCE_OPEN','DECODE','FILTER','PNG_ENCODE','PNG_STORE','MEMORY'):
    token = 'FRAME_' + kind + '_FAILED'
    assert token in policy and token in privacy
assert 'catch (e: FrameCaptureFailure)' in renderer and 'continuation.resumeWithException(e)' in renderer
assert 'resolver.delete(uri, null, null)' in saver
assert 'partial.renameTo(file)' in saver and 'partial.delete()' in saver
print('OK: decodificação em etapas, confirmação de quadro-chave, diagnóstico e gravação PNG protegida')
