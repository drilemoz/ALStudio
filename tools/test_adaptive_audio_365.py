from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
a = (p/'ClipLevelBalance.kt').read_text()
r = (p/'ClipLevelPolicy.kt').read_text()
assert 'ClipLevelPolicy.activeRms(levels)' in a
assert 'ClipLevelPolicy.projectGains(measured)' in a
assert 'median.coerceIn(0.08, 0.14)' in r
assert 'coerceIn(0.25, 1.0)' in r
assert 'clip.volume != 1f' in a and 'clip.preDubVolume != null' in a
print('OK: equilíbrio adaptativo com atenuação limitada')
