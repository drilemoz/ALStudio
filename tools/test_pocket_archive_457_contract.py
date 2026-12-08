from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT/'app/src/main/java/alsistemas/alstudio'
class PocketArchive457(unittest.TestCase):
    def test_transaction(self):
        source = (SRC/'PocketVoiceLocal.kt').read_text().split('suspend fun installZip')[1].split('suspend fun install(context:')[0]
        for term in ['mutex.withLock', 'PocketModelArchive.extract', 'jobContext.ensureActive()', 'validateTokenizers(stage)', 'finally { stage.deleteRecursively() }']:
            self.assertIn(term,source)
        self.assertLess(source.index('validateTokenizers(stage)'),source.index('commitModel(base, stage)'))
    def test_bounded_and_single_layout(self):
        source = (SRC/'PocketModelArchive.kt').read_text()
        for term in ['MAX_BYTES = 512L', 'MAX_JSON = 2L', '++entries <= 256', 'it != ".."', 'File(stage, leaf)', 'seen.add(leaf)', 'parent == directory', 'decoders.count', 'total <= MAX_BYTES', 'checkpoint()']:
            self.assertIn(term,source)
    def test_ui_and_no_claim_of_compatibility(self):
        source = (SRC/'VoiceCloneStudioDialog.kt').read_text()
        self.assertIn('PocketVoiceLocal.installZip(context, uri)',source)
        self.assertIn('Importar ZIP Sherpa',source)
        self.assertIn('downloadJob?.cancel()',source)
        self.assertIn('Idioma e compatibilidade neural ainda precisam de teste',source)
if __name__=='__main__': unittest.main()
