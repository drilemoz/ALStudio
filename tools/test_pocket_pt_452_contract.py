from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT/'app/src/main/java/alsistemas/alstudio'

class PocketPortuguese452(unittest.TestCase):
    def test_engine_restrictions(self):
        code = (SRC/'PocketPortugueseBridge.kt').read_text()
        for token in ('GET_SIGNATURES', 'MessageDigest.getInstance("SHA-256")', 'AIRPLANE_MODE_ON', 'cm.allNetworks.isEmpty()', 'tts.defaultEngine == PACKAGE', 'voice.locale.language == "pt"', '!voice.isNetworkConnectionRequired', 'tts.voice?.name == voiceName', 'requireDisconnected(context)', 'tts.synthesizeToFile', 'withTimeout(180_000)', 'tts.shutdown()', 'output.delete()', 'PocketOutputWav.inspect'):
            self.assertIn(token, code)
        self.assertNotIn('VoiceCloneClient', code)
        self.assertNotIn('HttpsURLConnection', code)
    def test_preview_only(self):
        panel = (SRC/'PocketPortuguesePanel.kt').read_text()
        for token in ('PocketPortugueseBridge.voices', 'PocketPortugueseBridge.synthesize', 'consent && selected != null', 'preview.setFile(generated)', 'onDispose { preview.close() }', 'job?.cancel()', 'file?.delete()'):
            self.assertIn(token, panel)
        for token in ('onSave(', 'audioTracks', 'VoiceCloneAudio.prepare'):
            self.assertNotIn(token, panel)
        self.assertIn('PocketPortuguesePanel(onBusy = { working = it }', (SRC/'VoiceCloneStudioDialog.kt').read_text())
    def test_manifest(self):
        root = ET.parse(ROOT/'app/src/main/AndroidManifest.xml').getroot()
        ns = '{http://schemas.android.com/apk/res/android}'
        self.assertTrue(any(p.get(ns+'name') == 'org.pockettts.android.engine' for p in root.findall('queries/package')))
        self.assertTrue(any(p.get(ns+'name') == 'android.intent.action.TTS_SERVICE' for p in root.findall('queries/intent/action')))

if __name__ == '__main__': unittest.main()
