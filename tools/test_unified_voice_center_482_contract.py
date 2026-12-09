#!/usr/bin/env python3
"""Central única; acesso aos motores explícito, retorno e preservação dos componentes."""
from pathlib import Path
src = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda name: (src / (name + '.kt')).read_text()
home, main, hub, nav, offline = map(read, ('HomeScreens', 'MainActivity', 'UnifiedVoiceCenterScreen', 'EditorNavigation', 'OfflineVoiceStudioScreen'))
assert 'HomeTool("voices", "Vozes", Icons.Default.GraphicEq, onVoiceHub)' in home
assert 'HomeTool("voices", "Central de voz", Icons.Default.GraphicEq, onVoiceHub)' in home
for old in ('HomeTool("voice_ai"', 'HomeTool("voice_google"', 'HomeTool("tts"', 'allTools.take(3)'):
    assert old not in home
assert 'onVoiceHub = { navTo("voice_hub") }' in main
assert 'var voiceHubTab by rememberSaveable' in main
assert 'listOf("Gerar áudio", "Minhas vozes", "Catálogo")' in hub
for entry in ('lab', 'library', 'settings'):
    assert f'onOffline("{entry}")' in hub
assert 'onClick = onGenerate' in hub and 'onClick = onCatalog' in hub
assert 'usa internet e API' in hub and 'Laboratório offline' in hub
assert 'synthesize(' not in hub and 'LaunchedEffect' not in hub
assert 'onGenerate = { navTo("text_to_voice") }' in main
assert 'onCatalog = { navTo("voice_center") }' in main
assert 'onGeminiSettings = { navTo("gemini_settings") }' in main
assert 'initialPage = if (previous == "voice_hub") offlineVoiceEntry else "menu"' in main
assert 'if (page == rootPage) onBack()' in offline
assert 'if (!busy)' in offline and 'BackHandler(enabled = busy || page != "menu")' in offline
assert '"voice_hub" -> "home"' in nav and '"text_to_voice" -> "voice_hub"' in nav
assert '"settings", "voice_hub" -> previous' in nav
assert 'previous == "voice_hub" || previous == "text_to_voice"' in nav
assert 'onClick("voice_studio")' in home  # direct settings access still works
print('OK: central de voz, três abas, motores explícitos, rotas, ajustes e retorno')
