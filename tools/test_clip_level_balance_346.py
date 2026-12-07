from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
e = (p/'ExportEngine.kt').read_text(); a = (p/'ClipLevelBalance.kt').read_text(); ui = (p/'ExportScreen.kt').read_text(); vm = (p/'ExportTaskViewModel.kt').read_text()
assert 'clip.volume != 1f' in a and 'clip.preDubVolume != null' in a and 'throw cancelled' in a
assert 'minOf(5_000L, clip.durationMs)' in a and 'ReferenceAudioProbe.analyze' in a
assert 'ClipLevelBalance.analyze(context, project.clips)' in e and 'GainProcessor(clipGains.getValue(index))' in e
assert 'mutableStateOf(p.compilation)' in ui and 'balanceClipAudio = balanceClipAudio' in vm
assert 'balanceClipAudio = balanceClipAudio' in (p/'ExportSampleDialog.kt').read_text()
print('OK: integração de equilíbrio de volume, limites, cancelamento e preservação de ajustes')
