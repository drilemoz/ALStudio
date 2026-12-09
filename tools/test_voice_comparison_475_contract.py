from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'

def read(name): return (SRC/(name+'.kt')).read_text()

class VoiceComparison475(unittest.TestCase):
    def test_wizard_uses_session_or_library_reference(self):
        w=read('VoiceCloneWizard')
        self.assertIn('if (pt) draft.recordedFile.value else saved?.let { library.reference(it) }',w)
        self.assertIn('VoiceComparisonPanel(original, preview, cloneInfo, hasPreview, enabled = idle && consent)',w)
        self.assertIn('preview.clear(); hasPreview = false; cloneInfo = null',w)
        self.assertIn('cloneInfo = info; hasPreview = true',w)
        self.assertIn('if (VoiceClonePolicy.remoteEngine(engine)) Text(',w)
    def test_playback_exclusive_and_lifecycle(self):
        p=read('VoiceComparisonPanel')
        for token in ('originalPlayer.stop(); clone.stop()', 'stopAll(); error = null; active = track',
                      'ComparisonTrack.ORIGINAL', 'ComparisonTrack.CLONE', 'Lifecycle.Event.ON_STOP',
                      'originalPlayer.close(); clone.stop()', 'LaunchedEffect(hasClone, cloneInfo, enabled)',
                      'Playback.FINISHED', 'Playback.ERROR', 'enabled && hasClone && cloneInfo != null'):
            self.assertIn(token,p)
    def test_original_borrowed_and_validated(self):
        p=read('VoiceComparisonPanel')
        for token in ('PocketVoicePreview(ownsFile = false)', 'PocketOutputWav.inspect(original, VoiceClonePolicy.MAX_REFERENCE)',
                      'ctx.ensureActive()', 'originalPlayer.setFile(original)', 'Sem referência nesta sessão'):
            self.assertIn(token,p)
        self.assertNotIn('.delete()',p)
        player=read('PocketVoicePreview')
        self.assertIn('private val ownsFile: Boolean = true',player)
        self.assertIn('if (ownsFile) file?.delete()',player)

if __name__=='__main__': unittest.main()
