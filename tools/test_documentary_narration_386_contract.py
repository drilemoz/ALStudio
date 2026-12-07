#!/usr/bin/env python3
from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
s, ui, controls, center, policy = map(read, ('StandaloneTextToVoiceScreen', 'DocumentaryNarrationUi', 'VoiceStudioControls', 'SubtitleNarrationCenterScreen', 'DocumentaryNarrationPolicy'))
assert 'DOCUMENTARY("Revisão documental")' in controls
assert 'IA do roteiro → Revisão documental' in center
assert 'runScriptAction(action, "", options)' in s
assert 'DocumentaryNarrationPolicy.instruction(documentary)' in s
assert 'org.json.JSONObject.quote(input)' in s
assert 'generateStudioValidated(key' in s and 'recovery.track' in s
assert '(json.opt("text") as? String)' in s
assert 'Proposal(original, answer.getString("text").trim())' in s
assert 'proposal.canApply(text) && text != proposal.revised' in s
assert 'text = proposal.revised\n                generated = null\n                selectedTone = null' in s
assert 'current == original && valid(revised)' in policy
assert 'Manter original' in ui and 'enabled = proposal.canApply(current)' in ui
assert 'Text("Original")' in ui and 'Text("Revisado")' in ui
assert 'GeminiTtsClient' not in ui and 'project.copy(' not in ui
print('OK: revisão documental, consentimento, validação, comparação e aplicação protegida')
