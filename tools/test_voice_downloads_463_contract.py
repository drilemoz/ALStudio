from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class VoiceDownloads463(unittest.TestCase):
    def test_process_scope_and_single_download(self):
        manager = read('VoiceModelDownloads')
        for token in ['CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)', 'context.applicationContext', 'MutableStateFlow', 'asStateFlow()', 'if (mutable.value.active) return', 'job = task', 'task.start()', 'current.cancel()', 'finally {', 'mutable.value = State(model, false, result)']:
            self.assertIn(token, manager)
        self.assertNotIn('rememberCoroutineScope', manager)
        self.assertNotIn('Activity', manager.replace('No Activity',''))
    def test_all_downloads_use_manager(self):
        manager = read('VoiceModelDownloads')
        for token in ['Asset.APK, progress', 'Asset.PT, progress', 'PocketVoiceLocal.downloadOfficial(app, progress)']:
            self.assertIn(token, manager)
        for name in ['PocketCompanionPanel','SherpaModelSettings']:
            panel = read(name)
            self.assertIn('VoiceModelDownloads.start(context,', panel)
            self.assertIn('VoiceDownloadStatus(showFinished = true)', panel)
            self.assertIn('!download.active', panel)
            self.assertNotIn('PocketCompanionDownloads.download(', panel)
            self.assertNotIn('PocketVoiceLocal.downloadOfficial(', panel)
        self.assertIn('LaunchedEffect(download.active)', read('VoiceCloneStudioDialog'))
    def test_progress_and_navigation(self):
        status = read('VoiceDownloadStatus')
        self.assertIn('VoiceModelDownloads.state.collectAsState()', status)
        self.assertIn('VoiceModelDownloads.cancel()', status)
        self.assertIn('LinearProgressIndicator', status)
        self.assertIn('VoiceDownloadStatus()', read('HomeScreens'))
        screen = read('OfflineVoiceStudioScreen')
        self.assertIn('VoiceDownloadStatus(showFinished = true)', screen)
        self.assertIn('fun back() { if (!busy)', screen)
        self.assertNotIn('if (download.active) return', screen)
if __name__ == '__main__': unittest.main()
