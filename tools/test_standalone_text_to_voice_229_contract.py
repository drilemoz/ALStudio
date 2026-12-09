#!/usr/bin/env python3
"""Contrato do Texto para Voz v0.1.229. Não substitui build/execução Android."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
code=root/'app/src/main/java/alsistemas/alstudio'
home=(code/'HomeScreens.kt').read_text()
main=(code/'MainActivity.kt').read_text()
nav=(code/'EditorNavigation.kt').read_text()
screen=(code/'StandaloneTextToVoiceScreen.kt').read_text()
library=(code/'StandaloneVoiceLibrary.kt').read_text()
policy=(code/'StandaloneVoiceTextPolicy.kt').read_text()
# v0.1.482: central unificada reutiliza o mesmo estúdio.
assert 'HomeTool("voices", "Vozes", Icons.Default.GraphicEq, onVoiceHub)' in home
assert 'HomePrimaryActions(onCreate,' in home
assert 'onVoiceHub = onVoiceHub,' in home
assert 'onGenerate = { navTo("text_to_voice") }' in main
assert '"text_to_voice" -> StandaloneTextToVoiceScreen(' in main
assert '"text_to_voice" -> "voice_hub"' in nav
assert 'GeminiVoiceCenterScreen(' in screen and 'onChoose = { selected -> voice = selected' in screen
assert 'GeminiTtsClient(ctx)' in screen and 'GeminiNarrationStyling.instruction(style)' in screen
assert 'GeminiCredentialStore(ctx)' in screen and 'GeminiLocalPacing(ctx)' in screen
assert 'if (confirm) AlertDialog(' in screen and 'Confirmar e gerar' in screen
assert 'client.synthesize(' in screen and 'client.cancel()' in screen
assert 'ActivityResultContracts.CreateDocument("audio/wav")' in screen
assert 'GeminiUsageLedger(ctx)' in screen and 'tokens informados pelo Gemini' in screen
assert 'tokenEstimate(text)' in screen and '4.000 caracteres' in screen
assert 'standalone_voice' in library and 'gemini_narrations' not in library
assert 'VideoProject(' not in screen and 'AudioTrack(' not in screen
assert 'MAX_CHARS = 4000' in policy and 'text.length <= MAX_CHARS' in policy
assert 'Nada é enviado antes de você confirmar.' in screen
print('OK: TTS autônomo, navegação, selecção Gemini, cota, SAF, WAV e isolamento do editor')
