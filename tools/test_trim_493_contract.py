from pathlib import Path
d = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
screen = (d/'TrimScreen.kt').read_text()
visual = (d/'TrimVisualTimeline.kt').read_text()
for t in ['cursorMs - 1000L','cursorMs + 1000L','parseTrimClock(text)','Player.REPEAT_MODE_ONE','PreviewPlayback.SPEEDS','marks.putAll(snapshot.marks)','Remover antes','Remover depois','Excluir trecho','Duração final','onDragBegin','TrimTimeCell("Início"','TrimTimeCell("Fim"']:
    assert t in screen,t
for t in ['AudioClipWaveform.inspect','calculateZoom()', 'calculatePan()', 'awaitEachGesture', 'currentRange(', 'Color.White', '0xFFFFD54F','view = full','audio.durationMs','coroutineContext.ensureActive()']:
    assert t in visual,t
assert 'Marcar início' not in screen and 'Marcar fim' not in screen
print('OK: gestos, onda, histórico, reprodução limitada e controles de corte')
