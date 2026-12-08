from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
c,d,r,s,h=map(read,('FacebookReelUploadClient','FacebookReelPublicationDialog','FacebookReelRules','StatisticsScreen','ExportChannelPublicationDialog'))
assert c.count('FacebookGraphClient.page(token, page)')==2
assert c.index('FacebookGraphClient.page(token, page)') < c.index('val start = post(')
assert c.index('check(response(c).optBoolean("success"))') < c.index('val finish = post(')
assert 'instanceFollowRedirects = false' in c and 'FacebookReelRules.validSession(url, video)' in c
assert 'setFixedLengthStreamingMode(source.size)' in c and 'ByteArray(256 * 1024)' in c and 'ctx.ensureActive()' in c
assert '"video_state" to "PUBLISHED"' in c and '"is_ai_generated" to draft.ai.toString()' in c
assert 'attempted = true' in d and '!reviewing' in d and 'Confirmar e publicar' in d and d.count('client.upload(')==1
assert 'verifyBinding = { check(binding() == id) }' in d and 'current != profile' in d
assert 'credential.read()' in d and 'credential.save(' not in d and 'token = ""' in d
assert 'onAttempted()' in d and 'activeJob.cancel()' in d and 'secret = true' in d
assert 'u.host == "rupload.facebook.com"' in r and 'u.rawQuery == null' in r and 'u.userInfo == null' in r
assert 'FacebookReelPublicationDialog(brandId, facebookProfile' in s and 'facebookDestination' in h and 'facebookDestinations(store.loadBrands())' in h
assert all(x not in c+d+r for x in ('GeminiCredentialStore','client_secret','rememberSaveable','Thread.sleep'))
print('OK: Reel confirmado, identidade revalidada, sessão restrita, token temporário, streaming e exportação')
