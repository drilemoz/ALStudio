from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
e,s,h,r,d=map(read,('ExportScreen','VideoSavedDialog','ExportChannelPublicationDialog','ExportChannelHandoffRules','YouTubeUploadAuthorizationDialog'))
assert 'savedVideo?.takeIf { exportVm.isForProject(p.id) }' in e and 'projectPublicationTitle=p.title' in e
assert 'if (persistDraft()) showChannelPublication = true' in s and 'enabled = !publicationAttempted && !generating' in s
assert 'currentDraft()' in s and 'onAttempted = { publicationAttempted = true }' in s
assert 'rememberSaveable(uri.toString())' in s
assert 'check(account in ExportChannelHandoffRules.destinations(store.loadBrands()))' in h
assert 'readChannelUploadSource(context.contentResolver, uri)' in h and 'Dispatchers.IO' in h
assert 'initialSource = file' in h and 'initialDescription = draft.description, initialHashtags = draft.hashtags' in h
assert 'profile.youtubeChannelId ?: return@mapNotNull null' in r and 'singleOrNull()' in r
assert all(x not in h for x in ('client.upload(', 'executeUpload(', 'AuthorizationRequest', 'GeminiCredentialStore', 'HttpURLConnection'))
assert 'initialSource == null && selected != null' in d and 'onAttempted()' in d
assert d.count('client.upload(')==1 and 'Confirmar e enviar ao YouTube' in d
print('OK: exportação confirmada, conta selecionada, metadados locais, tentativa única e fluxo autorizado reutilizado')
