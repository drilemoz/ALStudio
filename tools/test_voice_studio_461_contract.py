"""Standalone voice central navigation and offline-only preview contract."""
from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class VoiceStudio461(unittest.TestCase):
    def test_entry_points(self):
        home, main, nav = map(read, ('HomeScreens','MainActivity','EditorNavigation'))
        for token in ('"Vozes IA", "Clonar, configurar e testar vozes sem abrir projeto"', 'onClick("voice_studio")'): self.assertIn(token, home)
        self.assertIn('onVoiceStudio = { navTo("voice_studio") }', main)
        self.assertIn('"voice_studio" -> OfflineVoiceStudioScreen(onBack = ::back)', main)
        self.assertIn('"voice_center", "voice_studio", "text_to_voice"', nav)
        self.assertNotIn('voice_studio', nav.split('private val projectRoutes')[1].split('private val mediaActions')[0])
        self.assertIn('"voice_center", "voice_studio" -> if (previous == "settings") "settings" else "home"', nav)
    def test_separate_pages_and_shared_library(self):
        code = read('OfflineVoiceStudioScreen')
        for token in ('VoiceCloneLibrary(context)', 'library.load()', 'library.addCompanion(label, voice)', 'PocketCompanionPanel(', 'showModels = false', 'OfflineVoiceLab(profiles', 'BackHandler(enabled = busy || page != "menu")'):
            self.assertIn(token, code)
        self.assertIn('if (showModels)', read('PocketPortuguesePanel'))
        for token in ('VideoProject', 'VoiceCloneClient', 'onSave(', 'audioTracks'):
            self.assertNotIn(token, code)
    def test_lab_local_only(self):
        code = read('OfflineVoiceStudioScreen').split('private fun OfflineVoiceLab')[1]
        for token in ('VoiceClonePolicy.POCKET || it.engine == VoiceClonePolicy.POCKET_PT', 'consent && input.isNotBlank()', 'PocketVoiceLocal.synthesize(', 'PocketPortugueseBridge.synthesize(', 'else -> error(', 'PocketOutputWav.inspect(', 'preview.setFile(generated)', 'onDispose { preview.close() }', 'job?.cancel()', 'output?.delete()'):
            self.assertIn(token, code)
    def test_editor_no_false_generation(self):
        code = read('VoiceCloneStudioDialog')
        self.assertIn('if (active == null) "3. Selecione uma voz"', code)
        self.assertIn('else if (active != null) {\n                    Text(if (origin.isBlank()', code)
        self.assertIn('CloneServerSettings(origin,', code)
        self.assertIn('if (generationJob != null) "Gerando…"', code)
if __name__ == '__main__': unittest.main()
