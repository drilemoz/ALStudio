from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class VoiceImport472(unittest.TestCase):
    def test_bounded_local_decoder(self):
        s=read('VoiceReferenceImport')
        for token in ('MAX_INPUT = 32L * 1024 * 1024', 'ensureActive()', '45_000L', 'MediaExtractor()', 'MediaCodec.createDecoderByType(mime)', 'BUFFER_FLAG_END_OF_STREAM', 'decoder.releaseOutputBuffer(index, false)', 'source.delete()', 'extractor.release()', 'startsWith("video/")', 'writeWav(destination, ::guard)'):
            self.assertIn(token,s)
    def test_shared_reference_and_cancellation(self):
        s=read('VoiceReferenceRecorder'); w=read('VoiceCloneWizard')
        for token in ('rememberDeviceAudioPicker(wavOnly = false)', 'VoiceReferenceImport.convert(context, uri, file)', 'recordedCallback(file); candidate = null', 'candidate?.delete(); importing = false', 'if (capturing || importing) job?.cancel()', 'Cancelar conversão', 'Salvar WAV'):
            self.assertIn(token,s)
        self.assertIn('VoiceReferenceRecorder(draft',w)
        self.assertIn('selected = null; voices = emptyList()',w)
        self.assertIn('O cadastro direto ainda não está integrado',w)
        self.assertNotIn('rememberDeviceAudioPicker',w)
    def test_pcm_bounds(self):
        s=read('VoiceReferencePcm')
        for token in ('ShortArray(rate * 30)', 'frames <= mono.size - count', 'VoiceRecordingFormat.valid(samples)', 'VoiceRecordingFormat.header(samples)', 'require(audible)', 'checkActive()'):
            self.assertIn(token,s)
if __name__=='__main__': unittest.main()
