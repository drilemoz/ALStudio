from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
c,u,s,g=map(read,('YouTubeAnalyticsClient','YouTubeAnalyticsDialog','StatisticsScreen','StatisticsApiGuide'))
assert 'channel==$channelId' in c and 'channel==MINE' not in c
assert 'instanceFollowRedirects = false' in c and 'requestMethod = "GET"' in c and 'Bearer $token' in c
assert 'youtube.readonly' in c and 'yt-analytics.readonly' in c and 'monetary' not in c
assert 'dates.add(date)' in c and 'date in start..end' in c
assert 'YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.analytics' in u and 'containsAll(YouTubeAnalyticsClient.scopes)' in u
assert 'YouTubePermissionsDialog(channelId' in u and 'TextButton(onClick = { permissionsOpen = true }, enabled = !busy) { Text("Abrir central de permissões") }' in u
assert 'rememberSaveable' not in u and 'SharedPreferences' not in u+c and 'DiagnosticRecorder' not in u+c
assert 'YouTubeAnalyticsDialog(youtubeProfile.youtubeChannelId' in s
assert 'Criar cliente OAuth Android' in g
assert len(read('MainActivity').splitlines()) < 800
print('OK: OAuth somente leitura, ID explícito, período, ausência de persistência e regressão CI')
