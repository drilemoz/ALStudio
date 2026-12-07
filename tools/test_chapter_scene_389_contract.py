from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
s, ui, importer, route, chapters = map(read, ('StandaloneTextToVoiceScreen','ChapterSceneUi','ChapterSceneImport','NarrationRoute','NarrationChaptersUi'))
assert 'ChapterSceneDialog(chapters, chapterImporter)' in s
assert 'chapterImporter = ChapterSceneImport' in route
assert 'plan.all { files.containsKey(it.audioName) }' in chapters
assert 'Calcular horários' in ui and 'Inserir capítulos' in ui
assert 'verifiedMediaDuration(context, Uri.fromFile(it))' in importer
assert 'ClipAudioBindings.resolved(project)' in importer and 'ProjectMediaCopies.copy' in importer
assert 'preview.sourceProject !== project' in importer and 'preview.sourceCursor != cursor' in importer
assert 'project.audioTracks.any { it.uri == copy.toString() }' in importer
assert 'persist(project.copy(audioTracks = project.audioTracks + copies))' in importer
assert 'GeminiTtsClient' not in importer and 'GeminiTtsClient' not in ui
print('OK: prévia, importação conjunta, proteção de projeto e integração da sincronização')
