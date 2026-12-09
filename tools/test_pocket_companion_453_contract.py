from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'app/src/main/java/alsistemas/alstudio'

class PocketCompanion453(unittest.TestCase):
    def test_pinned_catalog(self):
        code = (SRC/'PocketCompanionDownloads.kt').read_text()
        for item in ('v0.5.7', 'PocketTTS-Android-Engine-0.5.7.apk', '23adc4f066c41a7f441359f7c78b2d5665cf6208c604e08c79143e831b1f8ae1', 'v0.5.5', 'PocketTTS-portuguese-FP32.zip', '4d1891c5acb5d9ecb6d1a8c3e5f2d57ee730b9408715d66ab1a3d640dedc30e9'):
            self.assertIn(item, code)
    def test_bounded_download(self):
        code = (SRC/'PocketCompanionDownloads.kt').read_text()
        for item in ('url.protocol == "https"', 'url.userInfo == null', 'instanceFollowRedirects = false', 'require(allowed(url))', 'count <= asset.maxBytes', 'expected == count', 'verify(partial, asset)', 'partial.renameTo(destination)', 'finally { partial.delete() }', 'coroutineContext.ensureActive()', 'conn.disconnect()', 'mutex.withLock'):
            self.assertIn(item, code)
        self.assertLess(code.index('verify(partial, asset)'), code.index('partial.renameTo(destination)'))
    def test_installer_identity(self):
        code = (SRC/'PocketCompanionDownloads.kt').read_text()
        for item in ('verify(f, Asset.APK)', 'getPackageArchiveInfo', 'info.packageName == PocketPortugueseBridge.PACKAGE', 'PocketPortugueseBridge.CERT', 'canRequestPackageInstalls()', 'ACTION_MANAGE_UNKNOWN_APP_SOURCES', 'FLAG_GRANT_READ_URI_PERMISSION', 'FileProvider.getUriForFile'):
            self.assertIn(item, code)
        root = ET.parse(ROOT/'app/src/main/res/xml/diagnostic_file_paths.xml').getroot()
        self.assertTrue(any(x.get('path') == 'pocket_companion/' for x in root.findall('cache-path')))
    def test_export_and_cleanup(self):
        code = (SRC/'PocketCompanionDownloads.kt').read_text()
        self.assertIn('verify(f, Asset.PT)', code)
        self.assertIn('openOutputStream(uri, "wt")', code)
        self.assertIn('DocumentsContract.deleteDocument', code)
        self.assertIn('check(!f.exists() || f.delete())', code)
        native = (SRC/'PocketVoiceLocal.kt').read_text().split('suspend fun removeModel', 1)[1].split('suspend fun downloadOfficial', 1)[0]
        self.assertIn('mutex.withLock', native)
        self.assertIn('model(context).deleteRecursively()', native)
        self.assertNotIn('VoiceCloneLibrary', native)
    def test_ui_and_confirmation(self):
        code = (SRC/'PocketCompanionPanel.kt').read_text()
        for item in ('CreateDocument("application/zip")', 'pending = apk', 'pending = pt', 'AlertDialog', 'job?.cancel()', 'onBusy(true)', 'onBusy(false)', 'getLaunchIntentForPackage', 'Atualizar estado', 'Salvar ZIP para importar', 'Apagar ZIP'):
            self.assertIn(item, code)
        self.assertIn('PocketCompanionPanel(onBusy = onBusy, enabled = enabled)', (SRC/'PocketPortuguesePanel.kt').read_text())
        dialog = (SRC/'VoiceCloneStudioDialog.kt').read_text()
        self.assertIn('PocketCompanionPanel(onBusy = { working = it }', dialog)
        dialog = (SRC/'SherpaModelSettings.kt').read_text()
        self.assertIn('PocketVoiceLocal.removeModel(context)', dialog)
        self.assertIn('confirmRemoveModel', dialog)

if __name__ == '__main__': unittest.main()
