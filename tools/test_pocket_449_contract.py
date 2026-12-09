#!/usr/bin/env python3
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'app/src/main/java/alsistemas/alstudio'
class Pocket449(unittest.TestCase):
    def test_no_network_on_local_path(self):
        local = (SRC/'PocketVoiceLocal.kt').read_text()
        dialog = (SRC/'VoiceCloneStudioDialog.kt').read_text()
        client = (SRC/'VoiceCloneClient.kt').read_text()
        self.assertNotIn('HttpURLConnection', local)
        self.assertNotIn('openConnection', local)
        self.assertIn('if (profile.engine == VoiceClonePolicy.POCKET) {\n                                PocketVoiceLocal.synthesize', dialog)
        self.assertIn('require(VoiceClonePolicy.remoteEngine(profile.engine))', client)
        self.assertIn('if (local) localInstalled && PocketVoiceLocal.supported()', dialog)
        self.assertIn('hasReference && consent && label.isNotBlank()', (SRC/'VoiceCloneWizard.kt').read_text())
    def test_model_guard_and_native_cleanup(self):
        local = (SRC/'PocketVoiceLocal.kt').read_text()
        for needle in ['mutex.withLock', 'MAX_MODEL = 512L', 'require(complete(stage))', 'stage.renameTo(current)', 'tts.free()', 'referenceAudio = ref.samples', 'Process.is64Bit()', 'numThreads = 2', 'size % (channels * 2)', 'output.delete()']:
            self.assertIn(needle, local)
    def test_ci_dependency(self):
        self.assertIn('libs/sherpa-onnx-2.0.1.aar', (ROOT/'app/build.gradle.kts').read_text())
        self.assertIn('bash tools/prepare_pocket_tts.sh', (ROOT/'.github/workflows/android-apk.yml').read_text())
        self.assertIn('sha256sum -c', (ROOT/'tools/prepare_pocket_tts.sh').read_text())
if __name__ == '__main__': unittest.main()
