#!/usr/bin/env python3
"""Garante integração única de curva temporal Compose/Media3 e compatibilidade de legados."""
from pathlib import Path
r=Path(__file__).resolve().parents[1]
a=r/'app/src/main/java/alsistemas/alstudio'
core=(r/'subtitle-core/src/main/kotlin/alsistemas/alstudio/subtitles/core/SubtitleMotionPolicy.kt').read_text()
anim=(a/'SubtitleAnimations.kt').read_text()
preview=(a/'SubtitleScreen.kt').read_text()
export=(a/'VideoEffects.kt').read_text()
editor=(a/'SubtitleVisualEditor.kt').read_text()
gallery=(a/'SubtitleStyleGallery.kt').read_text()
assert 'object SubtitleMotionPolicy' in core and 'fun evaluate(' in core
for token in ('SOFT_POP','CINEMATIC','SOFT_FADE','IMPACT','GLIDE'):
    assert 'const val '+token in core
    assert 'SubtitleMotionPolicy.'+token in anim
assert 'SubtitleMotionPolicy.evaluate(cue.animation, elapsed, duration, rate)' in anim
inline_preview=(a/'SubtitleSingleLinePreview.kt').read_text()
assert 'SubtitleOverlayOnFrame(' in preview and 'SubtitleAnimations.frame(cue, playbackMs)' in inline_preview
assert 'SubtitleAnimations.frame(it,' in export
assert 'frame?.slideX ?: 0f' in export and 'setAlphaScale' in export
assert 'frame.slideX, frame.slideY' in inline_preview
assert 'SubtitleAnimations.CINEMATIC' in editor
assert 'SubtitleStudioPresets.recommended' in gallery
for legacy in ('TYPEWRITER','KARAOKE','FADE','POP','RISE','WORD_REVEAL'):
    assert 'const val '+legacy in anim
assert (r/'subtitle-core/src/test/kotlin/alsistemas/alstudio/subtitles/core/SubtitleMotionPolicyTest.kt').exists()
print('OK: 0.1.204 curvas suaves isoladas, legados preservados e exportador/prévia compartilhados')
