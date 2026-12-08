from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
s,d,a,r,c=map(read,('StatisticsScreen','ChannelAlertsDialog','ChannelAlertsStore','ChannelAlertRules','ChannelSync'))
v=c.split('suspend fun refreshVideos(',1)[1].split('companion object { private val videoGate',1)[0]
assert 'remember(syncTarget, chartPlatform)' in s and 'ChannelAlertsDialog(syncTarget, activeTitle' in s
assert 'alertsSnapshot?.count' in s and 'enabled = canOpenAlerts' in s and 'onQueue = { alertsOpen = false; queueOpen = true }' in s
assert 'ChannelPublicationQueue(app).load(t.brand, t.channel)' in a and '"${t.brand}:${t.channel}"' in a
assert 'getBoolean("${key(t)}:enabled", false)' in a and 'ActivityResultContracts.RequestPermission()' in d
assert 'permission.launch(Manifest.permission.POST_NOTIFICATIONS)' in d and 'if (granted) save(true)' in d
assert 'ChannelAlertRules.notifyFailure(previous, optedIn(t))' in a and '!previous && optedIn' in r
assert 'ChannelCollectionKind.TOTALS' in c and 'ChannelCollectionKind.VIDEOS' in v and 'success(t,' in c and 'success(t,' in v
assert 'Notification.VISIBILITY_PRIVATE' in a and 'PendingIntent.FLAG_IMMUTABLE' in a and 'manager()?.cancel' in a
assert 'state == "uncertain"' in r and 'MIN_LEAD_SECONDS' in r and '24 * 3600L' in r
assert all(x not in a+d+r for x in ('YouTubeApiClient','AuthorizationRequest','client.upload','JobScheduler','GeminiCredentialStore','accessToken'))
for f in (root/'app/src/main/res/xml').glob('gemini*xml'):
    assert 'channel_alerts_local_v1.xml' in f.read_text()
print('OK: alertas locais, consentimento Android, isolamento, deduplicação e nenhum trabalho remoto novo')
