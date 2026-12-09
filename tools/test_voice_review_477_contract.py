from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class VoiceReview477(unittest.TestCase):
    def test_handoff_picker_guards_navigation_until_result(self):
        w=read('VoiceCloneWizard')
        self.assertIn('val idle = job == null && !recordingBusy && !exportBusy && pendingName == null',w)
        self.assertIn('finally { job = null; onBusy(pendingName != null) }',w)
        result=w.split('val exportForPocket =',1)[1].split('val steps =',1)[0]
        self.assertIn('pendingBaseline = null; pendingName = null',result)
        self.assertIn('&& step == 1)',result)
        self.assertIn('onBusy(false)',result.split('} else {',1)[1])
        self.assertIn('pendingBaseline = null; pendingName = null; status =',w)
    def test_wav_exports_share_validation_and_preserve_sources(self):
        for name in ('VoiceReferenceRecorder','PocketReferenceHandoff'):
            code=read(name)
            self.assertIn('VoiceTestWavCopy.copy(file, VoiceClonePolicy.MAX_REFERENCE, { coroutine.ensureActive() })',code)
            self.assertNotIn('it.copyTo(target)',code)
        self.assertIn('uri.scheme == "content" && file != null && job == null && enabledNow',read('VoiceReferenceRecorder'))
    def test_settings_and_truthful_comparison(self):
        w=read('VoiceCloneWizard')
        self.assertIn('if (showSetup) {',w)
        self.assertIn('O motor auxiliar não informa esse vínculo ao ALStudio.',w)
        self.assertIn('O cadastro direto ainda não está integrado',w)
if __name__=='__main__': unittest.main()
