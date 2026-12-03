#!/usr/bin/env python3
"""Contratos da padronização visual da v0.1.200 (não substituem Gradle nem teste físico)."""
from pathlib import Path
import re

root = Path(__file__).resolve().parents[1]
src = root/'app/src/main/java/alsistemas/alstudio'
shapes = (src/'ALStudioShapes.kt').read_text()
for token in ('val chip = RoundedCornerShape(6.dp)',
              'val button = RoundedCornerShape(8.dp)',
              'val card = RoundedCornerShape(10.dp)',
              'val dialog = RoundedCornerShape(12.dp)',
              'val sheet = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)'):
    assert token in shapes, token
assert 'MaterialTheme(colorScheme = palette, shapes = ALStudioShapes.theme)' in (src/'MainActivity.kt').read_text()

required = {
    'VoiceIaScreen.kt': ('ALStudioShapes.dialog', 1),
    'GeminiVoiceCenterScreen.kt': ('ALStudioShapes.card', 1),
    'SubtitleSpeakersUi.kt': ('ALStudioShapes.dialog', 1),
    'SubtitleVisualEditor.kt': ('ALStudioShapes.dialog', 1),
    'SubtitleWordTimingEditor.kt': ('ALStudioShapes.dialog', 1),
    'TrimScreen.kt': ('ALStudioShapes.sheet', 1),
    'GeminiKeyPoolSettings.kt': ('ALStudioShapes.dialog', 1),
    'GeminiSettingsUi.kt': ('ALStudioShapes.card', 2),
    'ExportScreen.kt': ('ALStudioShapes.card', 3),
    'VideoSavedDialog.kt': ('ALStudioShapes.dialog', 1),
    'HomeScreens.kt': ('ALStudioShapes.card', 2),
    'EditorScreen.kt': ('ALStudioShapes.sheet', 1),
    'QuickVideoToolsScreen.kt': ('ALStudioShapes.button', 3),
}
for file, (expected, count) in required.items():
    text = (src/file).read_text()
    assert text.count(expected) >= count, (file, expected, count)

# Não alterar os elementos com formato propositalmente próprio.
media_browser = (src/'MediaBrowser.kt').read_text()
assert 'shape = RoundedCornerShape(24.dp)' in media_browser  # medalha circular de ordem da seleção
assert 'RoundedCornerShape(3.dp)' in (src/'VoiceIaScreen.kt').read_text()  # barras/segmentos
assert 'shape = ALStudioShapes.sheet' in (src/'PipScreen.kt').read_text()
assert 'class QuickVideoSplitPolicy' not in (src/'QuickVideoToolsScreen.kt').read_text()
assert tuple(map(int, (root/'VERSION').read_text().strip().split('.'))) >= (0, 1, 200)
print('OK: escala, módulos ativos e elementos especiais preservados a partir da v0.1.200')
