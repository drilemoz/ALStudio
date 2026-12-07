from pathlib import Path
root = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
store = (root / 'ProjectDraftRecoveryStore.kt').read_text()
ui = (root / 'ProjectDraftUi.kt').read_text()
assert 'base.exists() || legacyBackup.exists()' in store
assert 'if (!hasStoredDraft())' in store
assert store.index('file.openRead()') < store.index('input.channel.size()')
assert 'ProjectBackupPolicy.hash(raw) == json.getString("sha256")' in store
assert ui.index('val version = recovery.requestVersion()') < ui.index('delay(650)')
print('OK: recuperação de backup legado e geração antes do debounce')
