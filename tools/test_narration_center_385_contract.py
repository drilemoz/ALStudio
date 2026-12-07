#!/usr/bin/env python3
"""Verifica integração estática; smoke Kotlin separado em narration_center_smoke.kt."""
from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
ui, main, sub, policy, nav = map(read, ('SubtitleNarrationCenterScreen','MainActivity','SubtitleScreen','SubtitleNarrationCenterPolicy','EditorNavigation'))
assert 'Heading("Legendas",back) {' in sub and 'onOpenNarration(selected?.id, cursorMs)' in sub
route = read("NarrationRoute")
assert 'navTo("narration")' in main and 'SubtitleNarrationCenterScreen(project' in route
assert 'GeminiNarrationSection(project, cursorMs' in ui and 'onSaveToAudio = onSave' in ui
assert 'VoiceIaScreen(project' in route and 'StandaloneTextToVoiceScreen(onBack = back' in route
assert 'val projectNarrationScript = remember(project?.id)' in main
assert 'pending = batch' in ui and 'chosen.canImport && chosen in batches' in ui
assert 'onImportScript(chosen.text, chosen.startMs)' in ui
assert 'positionMs = start.coerceIn' in route and 'script.generated.value = null' in route
assert 'SubtitleNarrationReuse.eligible' in policy and 'SubtitleNarrationReuse.canImport' in policy
assert '.take(' not in policy and 'SubtitleNarrationTimeline.MAX_SEGMENTS' in policy
assert '"narration" -> "subtitles"' in nav and '"narration_voices", "narration_script" -> "narration"' in nav
assert 'GeminiTtsClient(' not in ui and 'project.copy(' not in ui
print('OK: central, reutilização de motores, confirmação local, rotas e rascunhos separados')
