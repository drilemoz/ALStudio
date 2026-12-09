#!/usr/bin/env python3
"""Contrato da Home compacta, com acesso ao catálogo mesmo após ocultar atalhos."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / 'app/src/main/java/alsistemas/alstudio/HomeScreens.kt').read_text()
main = (root / 'app/src/main/java/alsistemas/alstudio/MainActivity.kt').read_text()
policy = (root / 'app/src/main/java/alsistemas/alstudio/HomeShortcutPolicy.kt').read_text()
assert 'HomeShortcutPolicy.visible(order, hidden).takeIf { it.isNotEmpty() }' in ui
assert 'horizontalScroll(rememberScrollState())' not in ui
assert 'heightIn(min = 64.dp)' in ui
assert 'Button(onClick = { panel = "create" }, enabled = !preview' in ui
for label, callback in [('Vozes','onVoiceHub'), ('Central de voz','onVoiceHub'), ('Editar áudio','onEditAudio'), ('Extrair áudio','onQuickAudio'), ('Dividir vídeo','onQuickSplit'), ('Biblioteca musical','onMusicLibrary')]:
    assert any(f'"{label}"' in line and callback in line for line in ui.splitlines()), label
assert 'HomeCreateProjectDialog(onDismiss' in ui
assert 'HomeTool("narration"' not in ui and 'HomeTool("compilation"' not in ui
assert 'tool.action()' in ui and 'onVoiceHub = { navTo("voice_hub") }' in main
assert 'HomeShortcutPolicy.move' in ui and 'Restaurar padrão' in ui
assert 'putStringSet("hidden"' in ui and 'putInt("rows"' not in ui
assert '"more"' not in policy and 'Text("Ver todas")' in ui
assert 'onQuickSplit = { navTo("quick_split") }' in main
assert 'onQuickAudio = { navTo("quick_audio") }' in main
assert 'onEditAudio = { navTo("edit_audio") }' in main
assert 'onTab("projects")' in ui and 'Nenhuma edição ainda. Comece em Novo projeto.' in ui
assert 'MainNav("home")' in ui
assert 'Testar visual da Home' not in ui
print('OK: grade limitada, catálogo completo, personalização e rotas originais')
