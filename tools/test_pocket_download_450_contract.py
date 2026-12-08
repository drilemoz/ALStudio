from pathlib import Path
import re
import unittest
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT/'app/src/main/java/alsistemas/alstudio'
class PocketDownload450(unittest.TestCase):
    def test_pinned_download_and_limits(self):
        code = (SRC/'PocketModelDownload.kt').read_text()
        self.assertRegex(code, r'REVISION = "[a-f0-9]{40}"')
        self.assertEqual(len(re.findall(r'\.onnx" to "[a-f0-9]{64}"',code)),5)
        for token in ['next.protocol == "https"','total <= LIMIT','received == length','actual == hash','JSONTokener','coroutineContext.ensureActive()','connection?.disconnect()']:
            self.assertIn(token,code)
        self.assertNotIn('referenceAudio',code)
    def test_transaction_and_ui(self):
        local = (SRC/'PocketVoiceLocal.kt').read_text()
        dialog = (SRC/'VoiceCloneStudioDialog.kt').read_text()
        download = local.split('suspend fun downloadOfficial')[1].split('private fun commitModel')[0]
        self.assertLess(download.index('PocketModelDownload.fetch'),download.index('commitModel(base, stage)'))
        self.assertIn('finally { stage.deleteRecursively() }',download)
        self.assertIn('downloadJob?.cancel()',dialog)
        self.assertIn('Português ainda não validado',dialog)
        self.assertIn('confirmDownload = true',dialog)
if __name__ == '__main__': unittest.main()
