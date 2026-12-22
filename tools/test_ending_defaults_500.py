from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda name: (src / (name + '.kt')).read_text()
main = read('MainActivity')
assert main.count('useEndingVideo = false; useEndingLaugh = false; pendingNewProjectName = true') == 4
assert 'request.createNew && useEndingLaugh' in main
assert 'request.createNew && useEndingVideo' in main
assert 'ending.applyLaugh(assembled, tail?.clips?.size ?: 0' in main
assert 'dropLast(tailCount)' in read('EndingDefaults')
assert 'EndingLaughPolicy.attach' in read('EndingDefaults')
assert 'standardEnding = useEndingVideo' in main
assert 'if (standardEnding)' in read('CompilationBookendsDialog')
assert read('EditorNavigation').count('"ending_defaults"') == 2
assert 'EndingLaughLibrary.importAudio' in read('EndingDefaultsScreen')
assert 'EndingChoice("Vídeo final"' in read('HomeProjectDialogs')
assert 'EndingChoice("Risadas"' in read('HomeProjectDialogs')
assert (root / 'app/src/test/java/alsistemas/alstudio/EndingDefaultsTest.kt').exists()
print('OK: seleção por projeto, áudio anterior ao encerramento e preferências')
