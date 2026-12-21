from pathlib import Path
d=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
main=(d/'MainActivity.kt').read_text()
auto=(d/'AutoLastFrame.kt').read_text()
settings=(d/'HomeScreens.kt').read_text()
assert main.count('AutoLastFrame.enqueue(')==2
assert main.index('else if (!write(updated)) return@startMediaTask') < main.index('AutoLastFrame.enqueue(context, updated, imported.clips)')
assert 'if (saved) {\n                    pendingVideoInsertion?.let { AutoLastFrame.enqueue(context, changed, it.clips)' in main
assert 'getBoolean(KEY, true)' in auto and 'AutoLastFrame.setEnabled(context,enabled)' in settings
assert 'clip.id in ids && !clip.isImage' in auto
assert 'Executors.newSingleThreadExecutor()' in auto and 'if (key in recent) continue' in auto
assert 'getFrameAtIndex(count-1)' in auto and 'FrameCaptureTarget(clip.uri,clip.endMs-1L)' in auto
assert 'VideoFrameSaver.saveBitmap' in auto and 'VideoFrameSaver.save(' in auto
assert not any(x in auto for x in ['Toast','AlertDialog','requestPermissions','startActivity','saveNearestKeyframe'])
print('OK: captura após inserção aceita, lote serial, quadro limpo, sem diálogo')
