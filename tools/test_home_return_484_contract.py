#!/usr/bin/env python3
"""Retorno à origem, sem descartar painel; testes Android acompanham API atual."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root/'app/src/main/java/alsistemas/alstudio'
home = (src/'HomeScreens.kt').read_text()
main = (src/'MainActivity.kt').read_text()
test = (root/'app/src/androidTest/java/alsistemas/alstudio/HomeAboutPreviewAndroidTest.kt').read_text()
assert 'val homeState = rememberSaveableStateHolder()' in main
assert '"home" -> homeState.SaveableStateProvider("home")' in main
assert 'var panel by rememberSaveable' in home
assert 'key(panel) { AlertDialog' in home
assert 'clickable { tool.action() }' in home
assert 'panel = ""; tool.action()' not in home
assert 'if (panel == "all" || panel == "audio" || panel == "video")' in home
assert 'Text("Todas as ferramentas")' in home
assert 'returnRestoresMenuOfOriginAfterLeavingHome' in test
assert 'onVoiceHub =' in test
assert all(legacy not in test for legacy in ('onVoiceCenter =', 'onVoiceStudio =', 'onTextToVoice ='))
print('OK: estado da Home, retorno ao catálogo e testes Android atualizados')
