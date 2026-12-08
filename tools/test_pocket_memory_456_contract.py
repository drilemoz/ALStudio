from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
class PocketMemory456(unittest.TestCase):
    def test_bounded_pcm_buffer(self):
        code = (SRC/'PocketVoiceLocal.kt').read_text()
        for token in ('ByteArray(16 * 1024)', 'buffer.size / frameBytes', 'f.readFully(buffer, 0, frames * frameBytes)', 'samples[frame++] = sample', 'require(hasSignal)', 'toShort().toInt()'):
            self.assertIn(token, code)
        self.assertNotIn('repeat(channels) { sum += java.lang.Short.reverseBytes(f.readShort())', code)
    def test_memory_signal_before_inference_and_each_batch_item(self):
        local = (SRC/'PocketVoiceLocal.kt').read_text()
        self.assertIn('check(!info.lowMemory)', local)
        self.assertLess(local.index('requireMemory(context)\n            val ref'), local.index('val tts = OfflineTts'))
        batch = (SRC/'PocketVoiceBatch.kt').read_text()
        self.assertLess(batch.index('PocketVoiceLocal.requireMemory(context)'), batch.index('val file = when'))
    def test_portuguese_serialization_and_cleanup(self):
        code = (SRC/'PocketPortugueseBridge.kt').read_text()
        for token in ('synthesisMutex.withLock', 'PocketVoiceLocal.requireMemory(context)', 'completed = output', 'completed?.delete()', 'if (!keep) { tts.stop(); output.delete() }'):
            self.assertIn(token, code)
        self.assertLess(code.index('synthesisMutex.withLock'), code.index('withEngine(context) { tts ->', code.index('synthesisMutex.withLock')))
if __name__ == '__main__': unittest.main()
