from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()

class VoiceExport476(unittest.TestCase):
    def test_shared_entry_and_guard(self):
        wizard=read('VoiceCloneWizard')
        lab=read('OfflineVoiceStudioScreen').split('private fun OfflineVoiceLab')[1]
        self.assertIn('if (hasPreview) VoiceTestExportPanel(',wizard)
        self.assertIn('clone = preview.currentFile(), original = original, authorized = consent',wizard)
        self.assertIn('!recordingBusy && !exportBusy',wizard)
        self.assertIn('VoiceTestExportPanel(clone = preview.currentFile(), original = null, authorized = consent',lab)
        self.assertIn('enabled = job == null && !exportBusy',lab)
        self.assertIn('IconButton(enabled = !exportBusy, onClick = { resetPreview()',lab)
    def test_document_selection_and_consent(self):
        p=read('VoiceTestExportPanel')
        for token in ('CreateDocument("audio/wav")','!authorized || source !in sources','uri.scheme != "content"',
                      'pending = source; onBusy(true)','openOutputStream(uri, "wt")','finally { job = null; onBusy(false) }',
                      'job?.cancel()','provedores de nuvem','arquivo parcial','Salvar referência','Salvar teste WAV'):
            self.assertIn(token,p)
        self.assertNotIn('delete()',p)
    def test_streaming_copy_preserves_source(self):
        p=read('VoiceTestWavCopy')
        self.assertLess(p.index('PocketOutputWav.inspect'),p.index('open().use'))
        for token in ('ByteArray(16 * 1024)','checkActive()','total <= expected && total <= maxBytes','total == expected','output.flush()'):
            self.assertIn(token,p)
        self.assertNotIn('delete()',p)
        self.assertNotIn('readBytes()',p)

if __name__=='__main__': unittest.main()
