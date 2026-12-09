"""Regressões estruturais da navegação de geração e confirmação do lote."""
from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'

class VoiceGeneration467(unittest.TestCase):
    def setUp(self):
        self.code = (SRC / 'VoiceCloneStudioDialog.kt').read_text()

    def test_separate_catalog_and_modes(self):
        for token in ['if (cue == null) "batch" else "single"', 'generationMode == "single"', 'generationMode == "batch"', '"catalog" -> {', 'settingsPage = "catalog"', 'onSelect = { profile -> selectedId = profile.id; settingsPage = "" }', '"settings" -> {', 'showTest = !showTest']:
            self.assertIn(token, self.code)
        self.assertEqual(self.code.count('VoiceCloneCatalog(profiles'), 1)
        self.assertIn('enabled = !working && cue != null', self.code)

    def test_batch_preview_and_confirmation_use_same_items(self):
        for token in ['val nextItems = batchPending.take(PocketVoiceBatch.LIMIT)', 'nextItems.forEach { item ->', 'Text(item.profile.name', 'Text(item.cue.text.take(120)', 'reviewedProject = project; reviewedBatch = nextItems; confirmBatch = true', 'initial != reviewedProject || items != reviewedBatch']:
            self.assertIn(token, self.code)
        self.assertLess(self.code.index('initial != reviewedProject || items != reviewedBatch'), self.code.index('PocketVoiceBatch.generate('))
        self.assertIn('batchJob?.cancel()', self.code)
        self.assertIn('Nenhuma nova faixa salva', self.code)

    def test_single_limits_replacement_and_cancel(self):
        for token in ['cue.text.length <= 400', 'cue.text.length <= 800', 'if (hasExisting)', 'substituirá somente essa faixa', 'generationJob != null && (local || companion)', 'message = "Geração cancelada."']:
            self.assertIn(token, self.code)
        self.assertIn('it.kind == VoiceIaPolicy.KIND && it.subtitleId == currentCue.id', self.code)
        self.assertIn('LaunchedEffect(generationMode, showTest, testText)', self.code)

if __name__ == '__main__': unittest.main()
