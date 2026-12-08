from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
ui,screen,store,client,guide=map(read,('StatisticsApiSettings','StatisticsScreen','YouTubeCredentialStore','YouTubeApiClient','StatisticsApiGuide'))
assert 'StatisticsApiSettings(' in screen and 'StatisticsConnectionsDialog(' in screen
assert 'secret = true' in ui and 'PasswordVisualTransformation()' in (p/'StatisticsCompactUi.kt').read_text() and 'rememberSaveable' not in ui.replace('// Never rememberSaveable for secrets.','')
assert 'store.read()' in ui and 'store.save(typed)' in ui and 'store.remove()' in ui and 'removeConfirm' in ui
assert 'AndroidKeyStore' in store and 'AES/GCM/NoPadding' in store and 'youtube_secret_local' in store and 'MODE_PRIVATE' in store
assert 'x-goog-api-key' in client and 'instanceFollowRedirects = false' in client and 'conn.disconnect()' in client
assert 'filter.value == id' in client and 'items.length() == 1' in client
assert 'store.append' not in client+ui and 'GeminiCredentialStore' not in client+store
assert 'console.cloud.google.com/apis/credentials' in guide and 'Testar conexão' in guide
for f in (root/'app/src/main/res/xml').glob('gemini*xml'):
    assert 'youtube_secret_local.xml' in f.read_text()
print('OK: configuração, credenciais isoladas, teste explícito, sem escrita de métricas')
