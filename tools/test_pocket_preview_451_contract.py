from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import unittest
from verify_native_apks import ABIS, LIBS, POCKET_ABIS, POCKET_LIB, verify
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT/'app/src/main/java/alsistemas/alstudio'

class Pocket451(unittest.TestCase):
    def test_native_guard_per_abi(self):
        with TemporaryDirectory() as tmp:
            path = Path(tmp)/'test.apk'
            for abi in ABIS:
                for missing in (False, True):
                    with ZipFile(path, 'w') as z:
                        for lib in LIBS: z.writestr(f'lib/{abi}/{lib}', b'')
                        if not missing and abi in POCKET_ABIS: z.writestr(f'lib/{abi}/{POCKET_LIB}', b'')
                        for name in ('SOURCE.txt','LGPL-2.1.txt','LICENSE.md'):
                            z.writestr(f'assets/licenses/chromaprint/{name}', b'')
                    if missing and abi in POCKET_ABIS:
                        with self.assertRaisesRegex(ValueError, f'motor Pocket TTS ausente em {abi}'):
                            verify(path, (abi,), abi)
                    else: verify(path, (abi,), abi)
    def test_preview_isolated(self):
        dialog = (SRC/'VoiceCloneStudioDialog.kt').read_text()
        section = dialog.split('Text("Teste do modelo · sem alterar o projeto"')[1].split('Button(onClick = {\n                    preview.stop()')[0]
        for token in ('PocketVoiceLocal.synthesize(context, profile, text)', 'preview.setFile(file)', 'preview.play()', 'preview.clear()', 'generated?.delete()', 'testText.isNotBlank()', 'localInstalled'):
            self.assertIn(token, section)
        for token in ('onSave(', 'audioTracks', 'VoiceCloneClient', 'VoiceCloneAudio.prepare'):
            self.assertNotIn(token, section)
        self.assertIn('onDispose { preview.close() }', dialog)
        self.assertIn('LaunchedEffect(selectedId, modelLabel, settingsPage)', dialog)
        preview = (SRC/'PocketVoicePreview.kt').read_text()
        for token in ('current?.release()', 'file?.delete()', 'prepareAsync()', 'closed = true; clear()'):
            self.assertIn(token, preview)

if __name__ == '__main__': unittest.main()
