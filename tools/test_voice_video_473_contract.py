from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'app/src/main/java/alsistemas/alstudio'
class VoiceVideo473(unittest.TestCase):
    def test_audio_track_and_distinct_input_limits(self):
        s = (SRC / 'VoiceReferenceImport.kt').read_text()
        for t in ('MAX_VIDEO_INPUT = 128L * 1024 * 1024', 'if (fromVideo) MAX_VIDEO_INPUT else MAX_INPUT', 'require(hasVideo == fromVideo)', 'formats.indexOfFirst', 'startsWith("audio/")', 'require(track >= 0)', 'extractor.selectTrack(track)', 'MediaCodec.createDecoderByType(mime)', 'writeWav(destination, ::guard)'):
            self.assertIn(t, s)
        self.assertEqual(s.count('extractor.selectTrack('), 1)
        self.assertNotIn('MediaMetadataRetriever', s)
    def test_shared_ui_and_reference_transaction(self):
        s = (SRC / 'VoiceReferenceRecorder.kt').read_text()
        for t in ('ActivityResultContracts.OpenDocument()', 'importVideo.launch(arrayOf("video/*"))', 'importReference(uri, true)', 'VoiceReferenceImport.convert(context, uri, file, fromVideo = true)', 'recordedCallback(file); candidate = null', 'candidate?.delete(); importing = false', 'if (capturing || importing) job?.cancel()', 'não há separação de falantes'):
            self.assertIn(t, s)
        self.assertEqual(s.count('VoiceReferenceImport.convert(context, uri, file, fromVideo = true)'), 1)
    def test_instrumentation_fixtures(self):
        base = ROOT / 'app/src/androidTest/assets/voice_reference_473'
        for name in ('with_audio', 'no_audio', 'silent', 'too_long'):
            self.assertGreater((base / (name + '.mp4')).stat().st_size, 1000)
        test = (ROOT / 'app/src/androidTest/java/alsistemas/alstudio/VoiceReferenceVideoAndroidTest.kt').read_text()
        for token in ('extractsAudioOnly', 'rejectsMissingAudioSilenceAndLongVideo', 'rejectsWrongPickerType'):
            self.assertIn(token, test)
if __name__ == '__main__': unittest.main()
