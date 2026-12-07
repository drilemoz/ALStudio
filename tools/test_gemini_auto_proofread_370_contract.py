from pathlib import Path
root = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
ui=(root/'AutoSubtitleScreen.kt').read_text()
client=(root/'GeminiSubtitleClient.kt').read_text()
lite=(root/'GeminiLiteTranscription.kt').read_text()
assert 'cloud && !align && !usedLite && generated.isNotEmpty()' in ui
assert 'geminiClient.proofreadTranscript(generated, key, report)' in ui
assert 'proofreadFailed = true\n                        generated' in ui
assert 'SubtitleSpeechDraft.place(reviewed, source.offsetMs, actual)' in ui
assert 'SubtitleProofreadPolicy.batch(eligible, offset)' in client
assert 'SubtitleProofreadPolicy.apply(cues, acceptedChanges)' in client
assert 'wordRanges(it.before.text).size == SubtitleWordEffects.wordRanges(it.after.text).size' in client
assert 'Corrija ortografia' in lite and 'Não parafraseie' in lite
print('OK: revisão automática, preservação de horários e fallback')
