from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'app/src/main/java/alsistemas/alstudio'

class PocketPortugueseTimeline454(unittest.TestCase):
    def test_metadata_only_and_no_duplicates(self):
        code = (SRC / 'VoiceCloneLibrary.kt').read_text()
        for token in ('val companionVoice: String? = null', 'engine == POCKET_PT',
                      'item.optString("companionVoice")', 'put("companionVoice", it)',
                      'it.companionVoice?.let(VoiceClonePolicy::validCompanionVoice) == true',
                      'else it.companionVoice == null && reference(it).isFile',
                      'if (profile.engine != VoiceClonePolicy.POCKET_PT) reference(profile).delete()'):
            self.assertIn(token, code)
        add = code.split('fun addCompanion(',1)[1].split('fun remove(',1)[0]
        for token in ('validCompanionVoice(voice)', 'it.companionVoice == voice', 'persist(existing + profile)'):
            self.assertIn(token, add)
        self.assertNotIn('reference(', add)
        self.assertNotIn('openInputStream', add)
        self.assertIn('require(VoiceClonePolicy.remoteEngine(engine) || engine == VoiceClonePolicy.POCKET)', code)

    def test_registration_requires_explicit_consent_and_available_voice(self):
        panel = (SRC / 'PocketPortuguesePanel.kt').read_text()
        self.assertIn('enabled && consent && selected != null && label.isNotBlank()', panel)
        self.assertIn('selected = voice; consent = false', panel)
        self.assertIn('onRegister(label.trim(), voice)', panel)
        dialog = (SRC / 'VoiceCloneStudioDialog.kt').read_text()
        self.assertIn('require(voice in PocketPortugueseBridge.voices(context))', dialog)
        self.assertIn('library.addCompanion(label, voice)', dialog)
        self.assertIn('selectedId = profile.id', dialog)

    def test_generation_preserves_offline_routing_and_timeline_guards(self):
        dialog = (SRC / 'VoiceCloneStudioDialog.kt').read_text()
        branch = dialog.split('} else if (profile.engine == VoiceClonePolicy.POCKET_PT) {', 1)[1].split('} else {',1)[0]
        self.assertIn('PocketPortugueseBridge.synthesize(context,', branch)
        self.assertIn('requireNotNull(profile.companionVoice), currentCue.text', branch)
        self.assertNotIn('VoiceCloneClient', branch)
        for token in ('require(VoiceClonePolicy.remoteEngine(profile.engine))', 'if (companion) cue.text.isNotBlank() && cue.text.length <= 400',
                      'VoiceCloneAudio.prepare(generated, current, currentCue, profile)', 'require(latest == current)',
                      'it.kind == VoiceIaPolicy.KIND && it.subtitleId == currentCue.id', 'GeneratedVoiceMix.lowerOriginal',
                      'if (!onSave(revised))', 'output = null // Arquivo agora pertence ao projeto',
                      'output?.delete(); working = false', 'generationJob?.cancel()'):
            self.assertIn(token, dialog)
        audio = (SRC / 'VoiceCloneClient.kt').read_text()
        self.assertIn('VoiceIaPolicy.fingerprint(it) == VoiceIaPolicy.fingerprint(cue)', audio)
        self.assertIn('VoiceIaPolicy.fits(start, durationMs, project.durationMs)', audio)
        self.assertIn('ttsModel = profile.engine', audio)
        self.assertIn('require(VoiceClonePolicy.remoteEngine(profile.engine))', audio)

if __name__ == '__main__': unittest.main()
