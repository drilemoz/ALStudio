#!/usr/bin/env python3
"""Central de vídeo: mesmo menu, rotas reutilizadas e retorno ao catálogo."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
home = (src / 'HomeScreens.kt').read_text()
main = (src / 'MainActivity.kt').read_text()
policy = (src / 'HomeShortcutPolicy.kt').read_text()
grid = home.split('val tools = listOf(', 1)[1].split('val byId', 1)[0]
assert 'HomeTool("video", "Dividir vídeo", Icons.Default.Movie, onQuickSplit)' in grid
assert 'byId.getValue("video")' in home
assert home.count('HomeTool("extract", "Extrair áudio"') == 1
assert 'Central de vídeo' not in home and 'openVideo(' not in home
assert 'clickable { tool.action() }' in home and 'panel = ""; tool.action()' not in home
assert 'homeState.SaveableStateProvider("home")' in main
assert '"quick_split" -> QuickVideoToolsScreen(QuickToolMode.SPLIT_VIDEO, ::back)' in main
assert '"quick_audio" -> QuickVideoToolsScreen(QuickToolMode.EXTRACT_AUDIO, ::back)' in main
assert 'HomeCreateProjectDialog(onDismiss' in home
assert 'listOf("audio", "voices", "video", "music")' in policy
print('OK: Central de vídeo compartilhada, ações existentes e retorno à origem')
