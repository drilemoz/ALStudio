from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
ui = (p / 'NarrationModeScreen.kt').read_text()
controls = (p / 'NarrationModeControls.kt').read_text()
assert 'showChecklist = true' in ui and 'NarrationChecklistDialog(guide' in ui
assert 'NarrationGuideStep.entries.forEach' not in ui
assert 'NarrationGuideStep.entries.forEach' in controls
assert 'enabled = step.ordinal <= guide.step.ordinal' in controls
assert 'step in guide.reviewed || step in guide.skipped' in controls
assert 'guide.reviewed.size + guide.skipped.size' in ui
assert 'completed.toFloat() / NarrationGuideStep.entries.size' in ui
assert 'showHelp = true' in ui and 'NarrationModeHelpDialog' in ui
assert 'if (cursorExpanded)' in ui and 'mutableStateOf(false)' in ui
assert 'heightIn(min = 48.dp)' in controls and 'Surface(onClick = onClick, enabled = enabled' in controls
assert 'verticalScroll(rememberScrollState())' in controls
assert 'progressIssue?.let' in ui and 'guide.advance(true' in ui and 'guide.advance(false' in ui
assert 'GeminiTtsClient(' not in ui + controls and 'project.copy(' not in ui + controls
print('OK: checklist em diálogo, progresso real, ajuda, cursor recolhível e ações compactas')
