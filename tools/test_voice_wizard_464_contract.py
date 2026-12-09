from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class VoiceWizard464(unittest.TestCase):
    def test_shared_entry_and_model_navigation(self):
        home = read('OfflineVoiceStudioScreen'); editor = read('VoiceCloneStudioDialog')
        self.assertIn('VoiceCloneWizard(library, allowServer = false', home)
        self.assertIn('VoiceCloneWizard(library, allowServer = true', editor)
        for source in (home, editor):
            self.assertIn('returnToWizard = true', source)
            self.assertIn('returnToWizard = false', source)
        self.assertIn('selectedId = profile.id', editor)
    def test_reference_and_consent(self):
        code = read('VoiceCloneWizard')
        for token in ['listOf("Motor", "Referência", "Identificação", "Teste")', 'rememberDeviceAudioPicker(wavOnly = true)', 'reference = uri; consent = false', 'selected = voice; consent = false', 'if (!consent || !hasReference || label.isBlank())', 'require(voice != null && voice in PocketPortugueseBridge.voices(context))', 'library.addCompanion(name, voice)', 'library.add(context, requireNotNull(uri), name, chosenEngine)', 'saved = profile; onSaved(profile); step = 3']:
            self.assertIn(token, code)
    def test_test_offline_and_cleanup(self):
        code = read('VoiceCloneWizard')
        for token in ['PocketPortugueseBridge.synthesize(', 'PocketVoiceLocal.synthesize(', 'PocketOutputWav.inspect(', 'preview.setFile(generated)', 'onDispose { preview.close() }', 'job?.cancel()', 'output?.delete()', 'idle && ready && consent && text.isNotBlank()', 'if (VoiceClonePolicy.remoteEngine(engine)) Text("Referência cadastrada.']:
            self.assertIn(token, code)
        for token in ['VoiceCloneClient', 'VideoProject', 'onSave(', 'audioTracks']:
            self.assertNotIn(token, code)
if __name__ == '__main__': unittest.main()
