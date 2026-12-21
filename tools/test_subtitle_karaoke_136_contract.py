#!/usr/bin/env python3
"""Regressão estática das três variantes de karaokê (não substitui Android)."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
s=root/'app/src/main/java/alsistemas/alstudio'
a=(s/'SubtitleAnimations.kt').read_text()
w=(s/'SubtitleWordEffects.kt').read_text()
ui=(s/'SubtitleScreen.kt').read_text()
g=(s/'SubtitleStyleGallery.kt').read_text()
raster=(s/'SubtitleSingleLineRenderer.kt').read_text()
v=(s/'VideoEffects.kt').read_text()
style=(s/'SubtitleStyles.kt').read_text()
for name in ('KARAOKE_PULSE','KARAOKE_BOLD','KARAOKE_UNDERLINE'):
    assert 'const val '+name in a
    assert 'SubtitleAnimations.'+name in style
assert 'highlightColorOverride' in a and 'blendColor' in w
assert 'frame.highlightColorOverride' in v and 'frame.highlightColorOverride' in raster
assert 'frame.underlineActiveWord' in v and 'frame.underlineActiveWord' in raster
assert 'frame.boldActiveWord' in v and 'frame.boldActiveWord' in raster
assert 'UnderlineSpan()' in v
assert 'active?.hashCode()' in v and 'frame?.highlightColorOverride' in v
assert 'SubtitleSingleLineRenderer()' in g
assert 'SubtitleOverlayOnFrame(' in ui and 'SubtitleSingleLineRenderer()' in (s/'SubtitleSingleLinePreview.kt').read_text()
assert 'frame.underlineActiveWord' in raster and 'frame.boldActiveWord' in raster
assert 'SubtitleAnimations.isKaraoke' in (s/'SubtitleVisualEditor.kt').read_text()
assert 'SubtitleAnimations.isKaraoke(cue.animation)' in (s/'SubtitleWordTimingEditor.kt').read_text()
from check_version_sync import check
version, code=check(root)
# A conferência geral garante que todos os metadados batem com o Gradle.
# Este contrato é histórico: deve funcionar também nas versões seguintes.
assert tuple(map(int, version.split('.'))) >= (0, 1, 136) and code >= 137
print('OK: variantes de karaokê, prévia, exportação, cache e versão')
