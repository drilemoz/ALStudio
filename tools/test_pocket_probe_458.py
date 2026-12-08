import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import subprocess
import wave
from probe_pocket_model import FILES, model_files, probe, wav_info

class PocketProbe458(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.model = self.root/'model'; self.model.mkdir()
        for name in [*FILES.values(), 'decoder.int8.onnx']:
            (self.model/name).write_text('[1]' if name.endswith('.json') else 'fixture')
        self.reference = self.root/'ref.wav'; self.output = self.root/'out.wav'
        self.write_wav(self.reference, 24000, 1200)
    @staticmethod
    def write_wav(path, frames, sample):
        with wave.open(str(path), 'wb') as out:
            out.setparams((1, 2, 8000, frames, 'NONE', 'not compressed'))
            out.writeframes(int(sample).to_bytes(2,'little',signed=True)*frames)
    def test_good_structure(self):
        self.assertEqual(len(model_files(self.model)), 7)
    def test_ambiguous_decoder(self):
        (self.model/'decoder.onnx').write_text('fixture')
        with self.assertRaises(ValueError): model_files(self.model)
    def test_bad_tokenizer(self):
        (self.model/'vocab.json').write_text('{}')
        with self.assertRaises(ValueError): model_files(self.model)
    def test_silent_reference(self):
        self.write_wav(self.reference, 24000, 0)
        with self.assertRaises(ValueError): wav_info(self.reference, True)
    def test_short_reference(self):
        self.write_wav(self.reference, 8000, 1200)
        with self.assertRaises(ValueError): wav_info(self.reference, True)
    def run_probe(self):
        return probe(Path('/fixture/sherpa'), self.model, self.reference, 'Olá', self.output)
    def fake_run(self, args, **kwargs):
        target = next(x.split('=',1)[1] for x in args if x.startswith('--output-filename='))
        self.write_wav(Path(target), 8000, 500)
        self.assertIn('--num-threads=2',args)
        self.assertEqual(args[-1], 'Olá')
        return subprocess.CompletedProcess(args, 0)
    @patch('probe_pocket_model.subprocess.run')
    def test_success_not_android_certification(self, run):
        run.side_effect = self.fake_run
        report = self.run_probe()
        self.assertFalse(report['android_verified'])
        self.assertEqual(report['scope'], 'host_only')
        self.assertTrue(self.output.is_file())
    @patch('probe_pocket_model.subprocess.run')
    def test_engine_failure(self, run):
        run.return_value = subprocess.CompletedProcess([], 1)
        with self.assertRaises(ValueError): self.run_probe()
        self.assertFalse(self.output.exists())
    @patch('probe_pocket_model.subprocess.run')
    def test_silent_output(self, run):
        def silence(args, **kwargs):
            self.fake_run(args, **kwargs)
            target = next(x.split('=',1)[1] for x in args if x.startswith('--output-filename='))
            self.write_wav(Path(target),8000,0)
            return subprocess.CompletedProcess(args,0)
        run.side_effect = silence
        with self.assertRaises(ValueError): self.run_probe()
        self.assertFalse(self.output.exists())
    def test_existing_output_preserved(self):
        self.output.write_bytes(b'original')
        with self.assertRaises(ValueError): self.run_probe()
        self.assertEqual(self.output.read_bytes(), b'original')

if __name__ == '__main__': unittest.main()
