#!/usr/bin/env python3
"""Contrato da Central de áudio e da migração dos atalhos."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
home = (src / 'HomeScreens.kt').read_text()
policy = (src / 'HomeShortcutPolicy.kt').read_text()
main = (src / 'MainActivity.kt').read_text()
grid = home.split('val tools = listOf(', 1)[1].split('val byId', 1)[0]
catalog = home.split('val allTools = listOf(', 1)[1].split('val audioTools', 1)[0]
audio = home.split('val audioTools = listOf(', 1)[1].split('if (panel == "create")', 1)[0]
assert 'HomeTool("audio", "Áudio", Icons.Default.ContentCut) { openAudio(false) }' in grid
assert 'HomeTool("extract"' not in grid and '"extract"' not in policy
assert 'HomeTool("music", "Músicas", Icons.Default.LibraryMusic, onMusicLibrary)' in grid
assert 'Central de áudio' in catalog and 'openAudio(true)' in catalog
for label, callback in [('Editar áudio', 'onEditAudio'), ('Extrair áudio', 'onQuickAudio'), ('Biblioteca musical', 'onMusicLibrary')]:
    assert any(label in line and callback in line for line in audio.splitlines())
    assert label not in catalog
assert 'if (audioFromCatalog) "all" else ""' in home
assert 'else if (audio) audioTools' in home
assert 'onDismissRequest = dismiss' in home and 'onClick = dismiss' in home
assert 'clickable { tool.action() }' in home and 'panel = ""; tool.action()' not in home
assert 'homeState.SaveableStateProvider("home")' in main
assert '"quick_audio" -> QuickVideoToolsScreen(QuickToolMode.EXTRACT_AUDIO, ::back)' in main
assert '"edit_audio" -> AudioClipEditorScreen(::back)' in main
assert 'onMusicLibrary = { context.startActivity' in main
print('OK: central, rotas existentes, retorno ao catálogo e atalho musical independente')
