from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
class PocketOutput459(unittest.TestCase):
    def test_both_paths_validate_before_return(self):
        for name in ('PocketVoiceLocal.kt', 'PocketPortugueseBridge.kt'):
            code = (SRC/name).read_text()
            self.assertLess(code.index('PocketOutputWav.inspect'), code.index('completed = output'))
            self.assertIn('jobContext.ensureActive()', code)
    def test_bridge_io_and_cleanup(self):
        code = (SRC/'PocketPortugueseBridge.kt').read_text()
        self.assertIn('withContext(Dispatchers.IO)', code)
        self.assertIn('if (!keep) { tts.stop(); output.delete() }', code)
    def test_bounded_validator(self):
        code = (SRC/'PocketOutputWav.kt').read_text()
        for token in ('ByteArray(16 * 1024)', 'checkActive()', 'dataSize % (channels * 2)', 'require(signal)', 'byteRate == sampleRate * align'):
            self.assertIn(token, code)
if __name__ == '__main__': unittest.main()
