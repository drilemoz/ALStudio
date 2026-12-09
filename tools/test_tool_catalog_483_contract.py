#!/usr/bin/env python3
"""One-row Home, independent catalog and migrated customization."""
from pathlib import Path
src = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
home = (src/'HomeScreens.kt').read_text()
policy = (src/'HomeShortcutPolicy.kt').read_text()
assert 'listOf("audio", "voices", "video", "music")' in policy
assert 'HomeTool("more"' not in home and ' + "more"' not in policy
assert 'TextButton(onClick = { panel = "all" }, enabled = !preview) { Text("Ver todas") }' in home
assert home.index('Text("Ver todas")') < home.index('HomeShortcutPolicy.visible(order, hidden).takeIf')
assert 'getInt("rows"' not in home and 'putInt("rows"' not in home
assert 'putString("order"' in home and 'putStringSet("hidden"' in home
assert 'Text("Categorias"' in home and 'catalogDescriptions[tool.id]' in home
assert 'if (panel == "customize") AlertDialog(onDismissRequest = { panel = "all" }' in home
assert 'TextButton(onClick = { panel = "all" }) { Text("Concluir") }' in home
assert 'save(HomeShortcutPolicy.defaults, emptySet())' in home
assert 'HomeCreateProjectDialog(onDismiss' in home
print('OK: catálogo independente, quatro atalhos, preferências e retorno')
