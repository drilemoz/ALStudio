"""Home integral, catálogo direto, preferências preservadas e captura recolhível."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
home = (src / 'HomeScreens.kt').read_text()
main = home.split('fun MainHome(', 1)[1].split('fun MainNav(', 1)[0]
settings = home.split('fun SettingsScreen(', 1)[1].split('fun GeneralScreen(', 1)[0]
frame = (src / 'FrameTreatmentDialog.kt').read_text()
assert 'LazyColumn(Modifier.weight(1f)' in main
assert 'items(projects, key = { "project_${it.id}" })' in main
assert 'projects.take(' not in main and 'projects.size' in main
assert 'ProjectItem(p,onOpen,onRename,onDelete,onDuplicate)' in main
assert 'projects.sortedByDescending { it.updated }' in (src / 'ProjectStore.kt').read_text()
for group in ('Geral e aparência', 'Modelos automáticos', 'Inteligência artificial', 'Armazenamento e segurança', 'Sobre e diagnóstico'):
    assert f'SettingsGroupHeading("{group}")' in settings
for route in ('general', 'appearance', 'pip_defaults', 'ending_defaults', 'speech_model', 'voice_studio', 'api_center', 'gemini_settings', 'backup_settings', 'diagnostics', 'app_identity', 'about'):
    assert f'onClick("{route}")' in settings
assert 'var treatmentExpanded by remember(session) { mutableStateOf(false) }' in frame
assert 'if (!originalTreatment) Row' in frame
assert 'if (treatmentExpanded) Column' in frame
assert 'treatmentExpanded = !treatmentExpanded' in frame
assert 'onSave(currentTreatment, preview, captureMode)' in frame
assert 'homeScrollsToLastProjectWithoutDeletingOthers' in (root/'app/src/androidTest/java/alsistemas/alstudio/HomeAboutPreviewAndroidTest.kt').read_text()
print('OK: lista integral lazy, ajustes agrupados, filtros recolhíveis e salvamento preservado')
