from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
class VoiceLab466(unittest.TestCase):
    def test_compact_selection_and_invalidation(self):
        s=(SRC/'OfflineVoiceStudioScreen.kt').read_text().split('private fun OfflineVoiceLab')[1]
        for token in ('VoiceCloneCatalogPolicy.matches(', 'heightIn(max = 240.dp)', '${input.length}/400 caracteres', 'consent = false; resetPreview()', 'input = it.take(400); resetPreview()', 'if (!it) { resetPreview()', 'metrics = null; playback = null; position = 0'):
            self.assertIn(token,s)
    def test_measured_playback(self):
        s=(SRC/'OfflineVoiceStudioScreen.kt').read_text().split('private fun OfflineVoiceLab')[1]
        for token in ('preview.positionMs()', 'delay(200)', 'position.toFloat() / durationMs', 'Playback.FINISHED', 'Playback.ERROR', 'preview.stop()', 'VoiceLabMetrics(elapsed, info.seconds, info.rate, info.channels, generated.length())', 'ensureActive()', 'output?.delete()'):
            self.assertIn(token,s)
        self.assertLess(s.index('val elapsed ='),s.index('val info ='))
        player=(SRC/'PocketVoicePreview.kt').read_text()
        for token in ('player?.currentPosition', 'if (player === it)', 'onState(Playback.FINISHED)', 'onState(Playback.ERROR)', 'onState(Playback.PLAYING)', 'current?.release()'):
            self.assertIn(token,player)
if __name__ == '__main__': unittest.main()
