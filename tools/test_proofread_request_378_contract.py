from pathlib import Path
root = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
client = (root / 'GeminiSubtitleClient.kt').read_text()
method = client.split('suspend fun proofreadTranscript(', 1)[1].split('suspend fun transcribe(', 1)[0]
assert 'val promptPart = JSONObject().put("text", SubtitleProofreadPolicy.prompt(group))' in method
assert 'val payload = JSONObject().put("contents", org.json.JSONArray().put(content))' in method
assert '.put("generationConfig", config)' in method
assert 'SubtitleProofreadPolicy.isAutomaticCandidate(it.text)' in method
assert 'if (eligible.isEmpty()) return@withContext cues' in method
assert 'SubtitleProofreadPolicy.apply(cues, acceptedChanges)' in method
print('OK: montagem separada do JSON e filtro de revisão automática')
