from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
store, ui, center, route, visual = map(read, ('TravelDiary','TravelDiaryDialog','SubtitleNarrationCenterScreen','NarrationRoute','VisualNarrationDialog'))
assert 'TravelDiaryStore(context.filesDir, project.id)' in ui
assert 'read() != expected' in store and 'it.fd.sync()' in store
assert 'MAX_ENTRIES = 200' in store and 'MAX_CONTEXT = 4000' in store
assert 'Diário de viagem' in center and 'onImportDiary(text, start)' in center
assert 'onImportDiary = { text, start -> importText' in route
assert 'Adicionar contexto do diário' in visual and 'TravelDiary.append(notes, text)' in visual
assert 'existingContext = notes' in visual and 'suggestion = null' in visual
assert 'initialStart = start, initialEnd = end' in visual
assert 'Text("Excluir registro?")' in ui and 'Nenhuma API será chamada agora' in ui
assert 'GeminiTtsClient' not in ui and 'GeminiVideoCaptionClient' not in ui and 'project.copy(' not in ui
print('OK: diário privado, seleção explícita, integração e preservação de contexto')
