from pathlib import Path
import unittest

SRC = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'

class PocketBatch455(unittest.TestCase):
    def test_pending_respects_explicit_assignments_and_existing_audio(self):
        code = (SRC / 'PocketVoiceBatch.kt').read_text()
        for token in ('cue.id in existing', 'cue.id in project.originalVoiceCues',
                      'speakerCloneProfiles[speakerId]', 'cueCloneProfiles[cue.id]',
                      'profile.engine != VoiceClonePolicy.POCKET && profile.engine != VoiceClonePolicy.POCKET_PT',
                      'cue.text.length > 400', 'distinctBy { it.id }', 'sortedBy { it.startMs }'):
            self.assertIn(token, code)

    def test_sequential_transaction_and_offline_only(self):
        code = (SRC / 'PocketVoiceBatch.kt').read_text()
        for token in ('const val LIMIT = 10', 'for ((index, item) in items.withIndex())',
                      'PocketVoiceLocal.synthesize', 'PocketPortugueseBridge.synthesize',
                      'currentCoroutineContext().ensureActive()', 'require(current() == initial)',
                      'VoiceCloneAudio.prepare', 'sobrepõe outra voz', 'GeneratedVoiceMix.lowerOriginal',
                      'check(onSave(revised))', 'committed = true', 'if (!committed) outputs.forEach { it.delete() }'):
            self.assertIn(token, code)
        self.assertEqual(code.count('onSave(revised)'), 1)
        self.assertNotIn('VoiceCloneClient.synthesize', code)
        self.assertNotIn('async {', code)

    def test_ui_has_confirmation_progress_and_cancel(self):
        code = (SRC / 'VoiceCloneStudioDialog.kt').read_text()
        for token in ('PocketVoiceBatch.pending', '.take(PocketVoiceBatch.LIMIT)', 'if (confirmBatch) AlertDialog',
                      'PocketVoiceBatch.generate', 'batchProgress = done.toFloat() / total',
                      'batchJob?.cancel()', 'batchJob = null', 'Nenhuma nova faixa salva'):
            self.assertIn(token, code)

    def test_native_completed_file_cleaned_on_dispatch_cancel(self):
        code = (SRC / 'PocketVoiceLocal.kt').read_text()
        self.assertIn('completed = output', code)
        self.assertIn('completed?.delete()', code)

if __name__ == '__main__': unittest.main()
