from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
c,u,s,g,store,settings=map(read,('FacebookGraphClient','FacebookStatisticsDialog','StatisticsScreen','StatisticsApiGuide','FacebookCredentialStore','StatisticsApiSettings'))
assert 'requestMethod = "GET"' in c and 'instanceFollowRedirects = false' in c and 'Bearer $secret' in c
assert 'obj.optString("id") == expected' in c and 'me?fields=id,name,followers_count' in c
assert 'page_media_view,page_total_media_view_unique' in c and 'maxByOrNull' in c
assert 'PasswordVisualTransformation()' in u and 'rememberSaveable' not in u
assert 'it[0] == profile.url' in u and 'it[1] == pageId.trim()' in u and 'Confirmar Página e salvar token' in u
assert 'store.save(value)' in u and 'store.remove()' in u and 'FacebookStatisticsDialog(brand.id, facebookProfile' in s
assert 'AndroidKeyStore' in store and 'AES/GCM/NoPadding' in store and 'facebook_secret_local' in store
assert 'Graph API Explorer' in g and 'openFacebook' in settings
assert 'GeminiCredentialStore' not in c+u+store and 'StatsSnapshot(' not in c+u
for f in (root/'app/src/main/res/xml').glob('gemini*xml'):
    assert 'facebook_secret_local.xml' in f.read_text()
print('OK: Meta somente leitura, identidade da Página, token protegido, dados por período separados')
