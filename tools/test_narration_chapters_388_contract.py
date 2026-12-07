from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda name: (p / (name + '.kt')).read_text()
s, ui, policy, route, library = map(read, ('StandaloneTextToVoiceScreen','NarrationChaptersUi','NarrationChapters','NarrationRoute','StandaloneVoiceLibrary'))
assert 'NarrationChaptersDialog(chapters, activeChapter, text' in s
assert 'val requestedChapter = activeChapter' in s and 'NarrationChapters.edit(checkpoint, requestedChapter, requestedText, file.name)' in s
assert 'activeChapter = index; text = chapter.text; generated = null' in s
assert 'mode = VoiceStudioMode.CONTINUOUS' in s and 'script.activeChapter.value = null' in route
assert 'chapterScope = "project:${project.id}"' in route and 'chapterScope: String = "home"' in s
assert 'SubtitleNarrationCenterPolicy.batches' in route and 'joinToString("\\n\\n")' in route
assert 'GeminiTtsClient' not in ui and 'GeminiVideoCaptionClient' not in ui
assert 'store.save(plan)' in ui and 'store.load()' in ui and 'pending = "save"' in ui
assert 'library.resolve(item.audioName)' in ui and 'fun resolve(name: String)' in library
assert 'MAX_SOURCE = 120_000' in policy and 'TARGET = 2000' in policy and 'it.fd.sync()' in policy
assert 'StandaloneVoiceTextPolicy.MAX_CHARS' in policy and 'Character.isHighSurrogate' in policy
print('OK: integração capítulos, escopo, confirmação, persistência e geração existente')
