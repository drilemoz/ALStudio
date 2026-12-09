#!/usr/bin/env python3
"""Central de vídeo: mesmo menu, rotas reutilizadas e retorno ao catálogo."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
home = (src / 'HomeScreens.kt').read_text()
main = (src / 'MainActivity.kt').read_text()
policy = (src / 'HomeShortcutPolicy.kt').read_text()
grid = home.split('val tools = listOf(', 1)[1].split('val byId', 1)[0]
catalog = home.split('val allTools = listOf(', 1)[1].split('val audioTools', 1)[0]
video = home.split('val videoTools = listOf(', 1)[1].split('if (panel == "create")', 1)[0]
assert 'HomeTool("video", "Vídeo", Icons.Default.Movie) { openVideo(false) }' in grid
assert 'HomeTool("video", "Central de vídeo", Icons.Default.Movie) { openVideo(true) }' in catalog
assert 'Dividir vídeo' not in catalog
assert 'HomeTool("split", "Dividir vídeo", Icons.Default.ContentCut, onQuickSplit)' in video
assert 'audioTools.first { it.id == "extract" }' in video
assert home.count('HomeTool("extract", "Extrair áudio"') == 1
assert 'var videoFromCatalog by rememberSaveable' in home
assert 'if (videoFromCatalog) "all" else ""' in home
assert 'else if (video) dismissVideo()' in home
assert 'else if (video) videoTools' in home
assert '(video && videoFromCatalog)' in home
assert 'clickable { tool.action() }' in home and 'panel = ""; tool.action()' not in home
assert 'homeState.SaveableStateProvider("home")' in main
assert '"quick_split" -> QuickVideoToolsScreen(QuickToolMode.SPLIT_VIDEO, ::back)' in main
assert '"quick_audio" -> QuickVideoToolsScreen(QuickToolMode.EXTRACT_AUDIO, ::back)' in main
assert 'HomeCreateProjectDialog(onDismiss' in home
assert 'listOf("audio", "voices", "video", "music")' in policy
print('OK: Central de vídeo compartilhada, ações existentes e retorno à origem')
