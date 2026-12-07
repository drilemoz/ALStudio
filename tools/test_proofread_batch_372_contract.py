from pathlib import Path
root = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
policy = (root / 'SubtitleProofreadPolicy.kt').read_text()
client = (root / 'GeminiSubtitleClient.kt').read_text()
method = client.split('suspend fun proofreadTranscript(', 1)[1].split('suspend fun transcribe(', 1)[0]
assert 'cues.asSequence().drop(' in policy
assert '.take(MAX_CUES).takeWhile' in policy
assert 'acceptedChanges.addAll(changes)' in method
assert method.count('SubtitleProofreadPolicy.apply(') == 1
assert 'SubtitleProofreadPolicy.apply(cues, acceptedChanges)' in method
assert 'currentCoroutineContext().ensureActive()' in method
print('OK: lotes preguiçosos e aplicação única da revisão')
