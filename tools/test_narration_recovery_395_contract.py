from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
s, store, ui, visual, policy = [(p/(n+'.kt')).read_text() for n in ('StandaloneTextToVoiceScreen','NarrationChapters','NarrationChaptersUi','VisualNarrationDialog','VisualNarrationPolicy')]
assert 'chapterStore.checkpoint(beforePlan, checkpoint)' in s
assert s.index('chapterStore.checkpoint(beforePlan, checkpoint)') < s.index('client.synthesize(key, requestedModel')
assert 'NonCancellable + Dispatchers.IO' in s and 'chapterStore.checkpoint(checkpoint!!, next)' in s
assert 'saved != expected && saved != next' in store and 'saved == null' in store
assert 'Usar WAV salvo' in s and 'it.text == text' in s and 'library.resolve(readyName)' in s
assert 'Ir ao primeiro pendente' in ui and 'Restaurar plano salvo' in ui
assert 'ECONOMY_FRAMES = 3' in policy and 'maxFrames in 1..MAX_FRAMES' in policy
assert 'economy = !economy; reset()' in visual and 'Autorizar envio e gerar roteiro' in visual
print('OK: recuperação, proteção de plano, confirmação e economia visual')
