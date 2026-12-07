from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (src/n).read_text()
split = read('SubtitleManualSplit.kt')
assert 'hasIndividualTimes(cue)' in split and 'wordTimings.drop(boundary)' in split
assert 'UUID.randomUUID()' in split and 'it.index - boundary' in split
assert 'SubtitleManualSplit.split(cue, boundary)' in read('AutoSubtitleScreen.kt')
assert 'Dividir legenda' in read('AutoSubtitlePanel.kt')
lib = read('PrivateOverlayLibraryDialog.kt')
assert 'Buscar mídia' in lib and 'PrivateOverlayThumbnail(file)' in lib and 'withContext(Dispatchers.IO)' in lib
assert 'inSampleSize = sample' in lib and 'Build.VERSION.SDK_INT >= 29' in lib
print('OK: divisão manual e biblioteca pesquisável')
