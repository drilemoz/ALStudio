from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class VoiceSettings462(unittest.TestCase):
    def test_standalone_routes(self):
        code = read('OfflineVoiceStudioScreen')
        for token in ['"settings" ->', '"sherpa" -> SherpaModelSettings', '"server" -> CloneServerSettings', '"models" ->', 'open("lab")', 'open("settings")']:
            self.assertIn(token, code)
    def test_editor_separates_settings_and_fixed_header(self):
        code = read('VoiceCloneStudioDialog')
        main = code.split('"server" -> {',1)[1].split('else -> {',1)[1]
        for token in ['PocketVoiceLocal.install(', 'PocketVoiceLocal.installZip(', 'PocketVoiceLocal.downloadOfficial(', 'PocketCompanionPanel(', 'OutlinedTextField(value = token']:
            self.assertNotIn(token, main)
        for token in ['key(settingsPage)', 'verticalScroll(rememberScrollState())', 'if (settingsPage.isNotEmpty()) settingsPage = ""', 'SherpaModelSettings(', 'CloneServerSettings(']: self.assertIn(token, code)
    def test_shared_panel_and_token_privacy(self):
        panel = read('SherpaModelSettings'); server = read('CloneServerSettings')
        for token in ['PocketVoiceLocal.install(context, uri)', 'PocketVoiceLocal.installZip(context, uri)', 'VoiceModelDownloads.start(context, VoiceModelDownloads.Model.EN)', 'PocketVoiceLocal.removeModel(context)', 'downloadJob?.cancel()', 'onBusy(value)']: self.assertIn(token,panel)
        self.assertIn('PocketVoiceLocal.downloadOfficial(app, progress)', read('VoiceModelDownloads'))
        self.assertIn('VoiceClonePolicy.checkEndpoint(origin)',server)
        self.assertIn('PasswordVisualTransformation()',server)
        self.assertNotIn('putString("token"',server)
        self.assertNotIn('VoiceCloneClient',server)
if __name__ == '__main__': unittest.main()
