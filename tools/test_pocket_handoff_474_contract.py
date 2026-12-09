from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
class Handoff474(unittest.TestCase):
    def test_explicit_export_and_offline_engine(self):
        w = (SRC/'VoiceCloneWizard.kt').read_text()
        for token in ('handoffConsent && pt && job == null && !recordingBusy && !exportBusy && step == 1', 'ActivityResultContracts.CreateDocument("audio/wav")', 'PocketReferenceHandoff.export(context, file, uri, suggested)', 'PocketPortugueseBridge.openRegistration(context)', 'handoffBaseline = before; handoffName = exported', 'selected = null; consent = false; voices = emptyList()', 'idle && handoffConsent && !download.active', 'require(voice != null && voice in PocketPortugueseBridge.voices(context))'):
            self.assertIn(token,w)
        b = (SRC/'PocketPortugueseBridge.kt').read_text()
        for token in ('verifyOfflineAccess(context)', 'getLaunchIntentForPackage(PACKAGE)', 'verifyPackage(context)', 'requireDisconnected(context)'):
            self.assertIn(token,b)
        self.assertNotIn('ACTION_SEND',b)
    def test_bounded_wav_export(self):
        e = (SRC/'PocketReferenceHandoff.kt').read_text()
        for token in ('destination.scheme == "content"', 'PocketPortugueseBridge.verifyOfflineAccess(context)', 'PocketOutputWav.inspect(file, VoiceClonePolicy.MAX_REFERENCE)', 'info.rate == 16000 && info.channels == 1', 'info.seconds in 3.0..30.0', 'ensureActive()', 'openOutputStream(destination, "wt")'):
            self.assertIn(token,e)
    def test_never_automatically_select_new_voice(self):
        w = (SRC/'VoiceCloneWizard.kt').read_text()
        for token in ('PocketHandoffPolicy.newVoices(handoffBaseline, voices)', 'voices.sortedBy { it !in newIds }', 'selected = voice; consent = false', 'handoffConsent.value = false; handoffBaseline.value = null; handoffName.value = null'):
            self.assertIn(token,w)
        self.assertNotIn('selected = newIds',w)
if __name__=='__main__': unittest.main()
