from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
s, u, store, policy, docui = [(p / (name + '.kt')).read_text() for name in ('StandaloneTextToVoiceScreen','NarrationProfilesUi','NarrationProfileStore','DocumentaryNarrationPolicy','DocumentaryNarrationUi')]
assert 'NarrationProfileStore(ctx.filesDir)' in s and 'if (showProfiles) NarrationProfilesDialog' in s
apply = s.split('if (showProfiles) NarrationProfilesDialog',1)[1].split('scriptAction?.let',1)[0]
assert 'documentaryOptions = profile.documentary' in apply and 'generated = null; selectedTone = null' in apply
assert 'text =' not in apply and 'frozenWindows =' not in apply and 'library.delete' not in apply
assert 'DocumentaryNarrationRequest(textModel, documentaryOptions' in s
assert 'documentaryOptions = options' in s and 'runScriptAction(action, "", options)' in s
assert 'subordinadas às regras de preservação factual' in policy and 'Não invente fatos' in policy
assert 'DocumentaryOptionFields(options)' in docui and 'DocumentaryOptionFields(options)' in u
assert 'pendingReplace' in u and 'pendingDelete' in u and 'Dispatchers.IO' in u
assert 'MAX_PROFILES = 20' in store and 'MAX_INSTRUCTIONS = 500' in policy
assert 'read() ?: return@synchronized false' in store and 'it.fd.sync()' in store
assert 'GeminiTtsClient' not in u and 'GeminiVideoCaptionClient' not in u
print('OK: perfis locais, aplicação explícita, proteção do roteiro, confirmação e revisão')
