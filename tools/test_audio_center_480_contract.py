#!/usr/bin/env python3
"""Contrato da Central de áudio e da migração dos atalhos."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
home = (src / 'HomeScreens.kt').read_text()
policy = (src / 'HomeShortcutPolicy.kt').read_text()
main = (src / 'MainActivity.kt').read_text()
grid = home.split('val tools = listOf(', 1)[1].split('val byId', 1)[0]
assert 'HomeTool("audio", "Editar áudio", Icons.Default.ContentCut, onEditAudio)' in grid
assert 'HomeTool("extract"' not in grid and '"extract"' not in policy
assert 'HomeTool("music", "Músicas", Icons.Default.LibraryMusic, onMusicLibrary)' in grid
assert 'HomeTool("extract", "Extrair áudio", Icons.Default.AudioFile, onQuickAudio)' in home
assert 'byId.getValue("audio")' in home and 'byId.getValue("music")' in home
assert 'Central de áudio' not in home and 'openAudio(' not in home
assert 'onDismissRequest = dismiss' in home and 'onClick = dismiss' in home
assert 'clickable { tool.action() }' in home and 'panel = ""; tool.action()' not in home
assert 'homeState.SaveableStateProvider("home")' in main
assert '"quick_audio" -> QuickVideoToolsScreen(QuickToolMode.EXTRACT_AUDIO, ::back)' in main
assert '"edit_audio" -> AudioClipEditorScreen(::back)' in main
assert 'onMusicLibrary = { context.startActivity' in main
print('OK: central, rotas existentes, retorno ao catálogo e atalho musical independente')
