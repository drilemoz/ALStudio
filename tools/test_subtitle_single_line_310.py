#!/usr/bin/env python3
"""Contratos de linha única, paridade visual e diálogos. Não é ensaio Android."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda name: (src / f'{name}.kt').read_text()

renderer = read('SubtitleSingleLineRenderer')
assert 'fontFit(' not in renderer and '.setMaxLines(1)' not in renderer
assert 'Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q' in renderer
assert 'Layout.BREAK_STRATEGY_BALANCED' not in renderer
assert 'LineBreaker.BREAK_STRATEGY_BALANCED' in renderer and 'Layout.getDesiredWidth' in renderer
assert 'SubtitleSingleLinePolicy.display(frame.text)' in renderer
assert 'outline.getSelectionPath' in renderer and 'drawRoundRect' in renderer
assert 'frame.highlighted' in renderer and 'frame.boldActiveWord' in renderer
assert 'SubtitleSingleLineRenderer()' in read('SubtitleStyleGallery')
for name in ('VideoEffects', 'SubtitleSingleLinePreview'):
    assert 'SubtitleSingleLineRenderer()' in read(name)
    assert 'SubtitleSingleLinePolicy.place(' in read(name)
assert 'SubtitlePreviewPolicy.firstAt(cues, playbackMs)' in read('SubtitleLiveClock')
assert 'SubtitlePreviewPolicy.firstAt(p.subtitles, exportPreviewMs)' in read('ExportScreen')
assert 'showAll = true' not in read('SubtitleScreen')
assert 'SubtitleExportDialog(' in read('SubtitleScreen')
dialog = read('SubtitleExportDialog')
assert 'Row(Modifier.fillMaxWidth()' in dialog and dialog.count('FilterChip(selected =') == 2
assert all(action in dialog for action in ('Nome do arquivo (sem extensão)', 'Salvar', 'Fechar', 'Download/ALStudio/'))
assert 'onSave(format, name)' in dialog and 'format.fileName(name)' in dialog
proofread = read('SubtitleProofreadDialog')
assert 'color = MaterialTheme.colorScheme.errorContainer' in proofread
assert 'GeminiRecoveryFeedback(recovery)' in proofread
assert 'request(model)' in proofread
assert (root / 'app/src/test/java/alsistemas/alstudio/SubtitleSingleLinePolicyTest.kt').is_file()
assert (root / 'app/src/androidTest/java/alsistemas/alstudio/SubtitleSingleLineRendererAndroidTest.kt').is_file()
print('OK: quebra automática sem alterar dados, desenho compartilhado e diálogos de legenda')
