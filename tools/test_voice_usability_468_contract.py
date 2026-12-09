"""Regressões de retorno e rascunho local da central de vozes."""
from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
def read(name):
    return (SRC / (name + '.kt')).read_text()

class VoiceUsability468(unittest.TestCase):
    def test_standalone_origin(self):
        code = read('OfflineVoiceStudioScreen')
        for token in ('if (next == "lab") labParent = page', '"lab" -> labParent',
                      '"wizard" -> wizardParent', '"models", "sherpa", "server" -> modelsParent',
                      'page = previous', 'labVoiceId = profile.id; open("lab")',
                      'if (!returnToWizard) page = modelsParent; open("wizard")'):
            self.assertIn(token, code)
        self.assertIn('BackHandler(enabled = busy || page != "menu") { back() }', code)

    def test_editor_origin_and_busy_guard(self):
        code = read('VoiceCloneStudioDialog')
        for token in ('settingsParent = settingsPage', 'settingsPage = settingsParent',
                      'wizardParent = settingsPage', 'settingsPage = wizardParent',
                      'Dialog(onDismissRequest = ::backSettings)', 'onClick = ::backSettings',
                      'onClick = ::openWizard', 'onExit = ::backSettings'):
            self.assertIn(token, code)
        self.assertIn('fun backSettings() {\n        if (working) return', code)

    def test_draft_lifetime_and_consent(self):
        wizard = read('VoiceCloneWizard')
        draft = wizard.split('internal class VoiceWizardDraft {', 1)[1].split('/** One shared flow.', 1)[0]
        self.assertNotIn('rememberSaveable', draft)
        for field in ('step','engine','reference','voices','selected','label','consent','saved','text'):
            self.assertIn('val '+field+' = mutableStateOf', draft)
            self.assertIn('var '+field+' by draft.'+field, wizard)
        for token in ('reference = uri; consent = false', 'selected = voice; consent = false',
                      'if (!consent || !hasReference || label.isBlank())', 'if (step == 0) onExit()'):
            self.assertIn(token, wizard)
        for name in ('OfflineVoiceStudioScreen','VoiceCloneStudioDialog'):
            code = read(name)
            self.assertIn('draft = wizardDraft', code)
            self.assertIn('wizardDraft = VoiceWizardDraft()', code)
            self.assertIn('wizardDraft.step.value in 1..2', code)
            self.assertIn('wizardDraft.step.value--', code)
            self.assertNotIn('rememberSaveable { mutableStateOf(VoiceWizardDraft()) }', code)
        self.assertIn('if (returnToWizard && page in listOf("models", "sherpa")) returnToWizard = false\n            else { wizardDraft = VoiceWizardDraft()', read('OfflineVoiceStudioScreen'))
        self.assertIn('onModels = { returnToWizard = true; settingsPage = it }', read('VoiceCloneStudioDialog'))

    def test_shared_compact_menu(self):
        for name in ('OfflineVoiceStudioScreen','VoiceCloneStudioDialog'):
            self.assertIn('VoiceMenuRow(Icons.Default.', read(name))
        row = read('VoiceMenuRow')
        for token in ('Surface(onClick = onClick, enabled = enabled', 'heightIn(min = 56.dp)',
                      'Column(Modifier.weight(1f))', 'Icons.Default.ChevronRight',
                      'IconButton(onClick = back, enabled = enabled)', 'maxLines = 2'):
            self.assertIn(token,row)

if __name__ == '__main__': unittest.main()
