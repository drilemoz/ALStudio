#!/usr/bin/env python3
"""Contrato da Home compacta, com acesso ao catálogo mesmo após ocultar atalhos."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / 'app/src/main/java/alsistemas/alstudio/HomeScreens.kt').read_text()
main = (root / 'app/src/main/java/alsistemas/alstudio/MainActivity.kt').read_text()
policy = (root / 'app/src/main/java/alsistemas/alstudio/HomeShortcutPolicy.kt').read_text()
assert 'HomeShortcutPolicy.visible(order, hidden, rows).chunked(4)' in ui
assert 'horizontalScroll(rememberScrollState())' not in ui
assert 'heightIn(min = 64.dp)' in ui
assert 'Button(onClick = onCreate, enabled = !preview' in ui
for label, callback in [('Vozes Google','onVoiceCenter'), ('Texto para Voz','onTextToVoice'), ('Vozes IA','onVoiceStudio'), ('Editar áudio','onEditAudio'), ('Extrair áudio','onQuickAudio'), ('Dividir vídeo','onQuickSplit'), ('Modo Narração','onNarrationMode'), ('Nova compilação','onCompilation'), ('Biblioteca musical','onMusicLibrary')]:
    assert any(f'"{label}"' in line and callback in line for line in ui.splitlines()), label
assert 'allTools.take(3)' in ui and 'tool.action()' in ui
assert 'HomeShortcutPolicy.move' in ui and 'Restaurar padrão' in ui
assert 'putStringSet("hidden"' in ui and 'putInt("rows"' in ui
assert '+ "more"' in policy and 'coerceIn(1, 2)' in policy
assert 'onQuickSplit = { navTo("quick_split") }' in main
assert 'onQuickAudio = { navTo("quick_audio") }' in main
assert 'onEditAudio = { navTo("edit_audio") }' in main
assert 'onTab("projects")' in ui and 'Nenhuma edição ainda. Comece em Novo projeto.' in ui
assert 'MainNav("home")' in ui
assert 'Testar visual da Home' not in ui
print('OK: grade limitada, catálogo completo, personalização e rotas originais')
