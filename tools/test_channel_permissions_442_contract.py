from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
a=read('YouTubeAuthorizationCenter'); s=read('StatisticsScreen')
assert 'val all = (analytics + comments + upload).distinct()' in a
assert 'AuthorizationRequest.builder().setRequestedScopes(scopes.map { Scope(it) })' in a
assert 'else if (!allowConsent)' in a and a.index('else if (!allowConsent)') < a.index('launcher.launch(')
assert 'permissions.containsAll(requested)' in a and 'owner.verifyOwner(channel, access)' in a
assert 'Autorizar todas as funções' in a and 'Testar integração' in a
assert 'StatsActionRow("Permissões do YouTube"' in s and 'key(brandId, publicationChannel)' in s
assert 'YouTubePermissionsDialog(publicationChannel' in s
for name,sc in [('YouTubeCommentActionsDialog','comments'),('YouTubeUploadAuthorizationDialog','upload'),('YouTubeAnalyticsDialog','analytics')]:
    u=read(name)
    assert 'YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.'+sc in u
    if name == 'YouTubeCommentActionsDialog':
        assert 'YouTubePermissionsDialog(' not in u and 'Canais → Configurações → Permissões do YouTube' in u
    else:
        assert 'required = YouTubeAuthorizationCenter.'+sc in u
    assert 'result.hasResolution()' in u and 'launcher.launch' not in u and 'AuthorizationRequest.builder()' not in u
    assert 'LaunchedEffect(' in u
    assert all(x not in u+a for x in ('SharedPreferences','rememberSaveable','client_secret'))
assert 'client.reply(' not in a and 'client.reject(' not in a and 'client.upload(' not in a
print('OK: autorização única, escopos por função, recuperação silenciosa, identidade e ausência de gravação ou ações automáticas')
