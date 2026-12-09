"""Local diagnostic must not confuse cached files or discovery with synthesis."""
from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'

def read(name):
    return (SRC / (name + '.kt')).read_text()

class Diagnostics469(unittest.TestCase):
    def test_local_read_only(self):
        code = read('VoiceOfflineDiagnostics')
        for token in ('PocketCompanionDownloads.installed(context)', 'PocketVoiceLocal.supported()', 'PocketVoiceLocal.modelLabel(context)', 'PocketVoiceLocal.requireMemory(context)', 'importação não confirmada', 'síntese ainda não testada'):
            self.assertIn(token, code)
        for token in ('synthesize(', 'downloadOfficial(', 'removeModel(', 'library.add', 'https://'):
            self.assertNotIn(token, code)

    def test_scan_explicit_and_cancelable(self):
        code = read('VoiceOfflineDiagnostics')
        for token in ('PocketPortugueseBridge.voices(context)', 'job == null && !download.active', 'job?.cancel()', 'CoroutineStart.LAZY', 'job = task\n        task.start()', 'finally { job = null }', 'scan = null', 'available::contains'):
            self.assertIn(token, code)
        bridge = read('PocketPortugueseBridge')
        for token in ('requireDisconnected(context)', 'verifyPackage(context)', '!voice.isNetworkConnectionRequired', 'tts.defaultEngine == PACKAGE'):
            self.assertIn(token, bridge)

    def test_routes_and_return(self):
        home = read('OfflineVoiceStudioScreen')
        editor = read('VoiceCloneStudioDialog')
        self.assertIn('open("diagnostics")', home)
        self.assertIn('"diagnostics" -> modelsParent', home)
        self.assertIn('openSettings("diagnostics")', editor)
        self.assertIn('listOf("models", "sherpa", "server", "catalog", "diagnostics")', editor)
        for code in (home, editor):
            self.assertIn('"diagnostics" -> VoiceOfflineDiagnostics(profiles)', code)

if __name__ == '__main__': unittest.main()
