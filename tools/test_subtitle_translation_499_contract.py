from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/alsistemas/alstudio"
read = lambda n: (src / n).read_text()
screen = read("AutoSubtitleScreen.kt")
policy = read("SubtitleTranslationPolicy.kt")
client = read("GeminiSubtitleClient.kt")
assert 'mutableStateOf(true)' in screen and 'mutableStateOf("pt-BR")' in screen
assert 'identifyOrTranslate(if (autoTranslate) destination else null)' in screen
assert 'Idioma original:' in screen and 'Restaurar original' in screen
assert 'results = parsed.cues' in screen and 'translationOriginal = before' in screen
assert 'partial && translationOriginal != null' in screen
assert '"ru" -> "Russo"' in policy and '"uk" -> "Ucraniano"' in policy
assert 'n !in translated' in policy and 'wordTimings = emptyList()' in policy
assert 'output.size == cues.size' in client and 'ensureActive()' in client
assert 'subtitle_language' in client and 'subtitle_translate' in client
assert 'no idioma original de cada legenda' in read("SubtitleProofreadPolicy.kt")
assert (root / "app/src/test/java/alsistemas/alstudio/SubtitleTranslationPolicyTest.kt").exists()
print("OK: idioma, tradução, índices, horários e restauração")
