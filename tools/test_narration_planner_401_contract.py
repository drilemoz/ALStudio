from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
ui = (p / 'NarrationModeScreen.kt').read_text()
dialog = (p / 'NarrationScenePlannerUi.kt').read_text()
planner = (p / 'NarrationScenePlanner.kt').read_text()
assert ui.count('"Planejar narração"') == 2 and 'NarrationScenePlannerDialog(project, script' in ui
assert 'VoiceStudioPlan.balancedSceneTexts' in planner and 'VoiceStudioPlan.estimateMs' in planner
assert 'val densities = listOf(30, 50, 75, 100)' in planner and 'mutableIntStateOf(50)' in dialog
assert 'MAX_TEXT = 120_000' in planner and 'VoiceStudioPlan.MAX_SCENES' in planner
assert 'draft.chapters.value.joinToString' in dialog and 'draft.text.value' in dialog
assert 'withContext(Dispatchers.Default)' in dialog and 'LazyColumn(' in dialog
assert 'result.overBudget' in dialog and 'scene.exceedsBudget' in dialog
assert 'clipboard.setText(AnnotatedString(scene.text))' in dialog
assert 'GeminiTtsClient(' not in dialog + planner and 'project.copy(' not in dialog + planner
assert 'não consideram áudio já ocupado' in dialog
print('OK: planejador consultivo, fontes de roteiro, limites, estimativas, alertas e cópia manual')
