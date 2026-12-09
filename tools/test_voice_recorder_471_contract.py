from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class Recorder471(unittest.TestCase):
    def test_microphone_bounds_and_cleanup(self):
        s=read('VoiceReferenceRecorder')
        for t in ('RequestPermission()', 'AudioRecord.READ_NON_BLOCKING', 'VoiceRecordingFormat.MAX_SAMPLES - count', 'ensureActive()', 'recorder.release()', 'candidate?.delete()', 'Lifecycle.Event.ON_STOP', 'job?.cancel()', 'CreateDocument("audio/wav")'):
            self.assertIn(t,s)
        self.assertIn('android.permission.RECORD_AUDIO', (ROOT/'app/src/main/AndroidManifest.xml').read_text())
    def test_wizard_uses_reference_and_resets_consent(self):
        s=read('VoiceCloneWizard')
        for t in ('VoiceReferenceRecorder(draft', 'draft.clearRecording(); draft.recordedFile.value = file', 'if (!pt) { reference = uri; consent = false } else { selected = null; voices = emptyList() }', 'consent = false', 'O cadastro direto ainda não está integrado'):
            self.assertIn(t,s)
        for n in ('OfflineVoiceStudioScreen','VoiceCloneStudioDialog'):
            self.assertIn('onDispose { owned.clearRecording() }',read(n))
    def test_menu_compact(self):
        s=read('OfflineVoiceStudioScreen')
        self.assertEqual(s.count('VoiceMenuTile('),4)
        self.assertIn('Icons.Default.MoreVert',s)
        self.assertIn('Pocket TTS · Português',s)
if __name__=='__main__': unittest.main()
