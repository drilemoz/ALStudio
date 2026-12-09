from pathlib import Path
import unittest
SRC = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (SRC/(name+'.kt')).read_text()
class VoiceCatalog465(unittest.TestCase):
    def test_shared_catalog(self):
        home, editor, ui = map(read, ('OfflineVoiceStudioScreen','VoiceCloneStudioDialog','VoiceCloneCatalogUi'))
        for page in (home, editor):
            self.assertIn('VoiceCloneCatalog(profiles', page)
            self.assertIn('library.rename(profile.id, name)', page)
            self.assertIn('library.remove(profile)', page)
            self.assertIn('AlertDialog(onDismissRequest = { deleteTarget = null }', page)
        for token in ('VoiceCloneCatalogPolicy.matches(', 'FilterChip(', 'sortedWith(', 'key(profile.id)', 'assignedId == profile.id', 'onTest(profile)', 'VoiceClonePolicy.remoteEngine(profile.engine)'):
            self.assertIn(token, ui)
        self.assertIn('assignedId = assignedId', editor)
    def test_rename_retains_identity(self):
        rename = read('VoiceCloneLibrary').split('fun rename(')[1].split('@Synchronized fun remove')[0]
        self.assertIn('current.copy(name = name)', rename)
        self.assertIn('existing.map { if (it.id == id) renamed else it }', rename)
        self.assertNotIn('delete()', rename)
        self.assertNotIn('UUID', rename)
    def test_lab_preselection(self):
        home = read('OfflineVoiceStudioScreen')
        self.assertIn('labVoiceId = profile.id; open("lab")', home)
        self.assertIn('initialVoiceId = labVoiceId', home)
        self.assertIn('voices.firstOrNull { it.id == initialVoiceId }', home)
        self.assertIn('consent && input.isNotBlank()', home)
if __name__ == '__main__': unittest.main()
