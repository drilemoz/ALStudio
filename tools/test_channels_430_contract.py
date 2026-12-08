from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
r,d,s=map(read,('ChannelUploadAuthorizationRules','YouTubeUploadAuthorizationDialog','StatisticsScreen'))
assert 'chartPlatform == StatsPlatform.YOUTUBE, canManage' in s
assert 'remember(brandId, chartPlatform, publicationChannel)' in s
assert 'publicationOpen && publicationChannel != null && canAuthorizePublication' in s
assert 'key(brandId, publicationChannel)' in s
assert 'scopesGranted.containsAll(scopes)' in r
assert 'setRequestedScopes(ChannelUploadAuthorizationRules.scopes.map { Scope(it) })' in d
assert 'ownerClient.verifyOwner(channel, access)' in d and 'ChannelUploadAuthorizationRules.granted' in d
assert 'Button(onClick = { authorize() }' in d and 'DisposableEffect(Unit)' in d
assert 'if (active && allowed)' in d and 'if (busy || !active || !allowed)' in d
assert 'Nenhum vídeo enviado' in d
assert all(x not in d+r for x in ('/upload/youtube','videos.insert','SharedPreferences','rememberSaveable','client_secret','doOutput','LaunchedEffect','GeminiCredentialStore'))
assert 'ids == listOf(channel)' in read('ChannelCommentActionRules')
print('OK: autorização separada, canal vinculado, escopos, isolamento e autorização sem chamada direta ao endpoint de envio')
