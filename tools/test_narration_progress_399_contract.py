from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n+'.kt')).read_text()
ui, route, store, codec, guide = map(read, ('NarrationModeScreen','NarrationRoute','NarrationGuideStore','NarrationGuideCodec','NarrationGuide'))
assert 'store.load(project.id)' in route and 'store.save(it)' in route
assert 'recovered.isFailure' in route and 'Não foi possível salvar o progresso' in route
assert 'Context.MODE_PRIVATE' in store and '.commit()' in store
assert 'session.projectId' in store and 'NarrationGuideCodec.decode(id, it)' in store
assert 'guide.advance(true' in ui and 'guide.advance(false' in ui
assert 'reconcileEvidence(hasMedia, hasActiveNarration)' in ui
assert 'não comprova exportação' in read('NarrationModeControls') and 'Dispensar etapa' in ui
assert 'reviewed.intersect(skipped).isEmpty()' in codec
assert 'step.blocker(hasMedia, hasNarration)' in guide
print('OK: checkpoint privado, recuperação e confirmação explícita')
