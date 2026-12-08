from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
ui,coordinator,rules,dialog,api=map(read,('StatisticsScreen','ChannelSync','ChannelSyncRules','ChannelSyncSettingsDialog','YouTubeApiClient'))
assert 'repeatOnLifecycle(Lifecycle.State.RESUMED)' in ui and 'delay(30_000L)' in ui
assert ui.index('val cached = withContext(Dispatchers.IO)') < ui.index('syncCoordinator.refresh(target, false, manual)')
assert 'syncTarget == null) youtubeDialog = true else manualSyncRequest++' in ui
assert 'syncStore.clearAndPause(syncTarget)' in ui and 'save(t, settings(t).copy(minutes = 0), false)' in coordinator
assert 'listOf(0, 15, 30, 60, 360)' in rules and 'ChannelSyncRules.manualDue' in coordinator
assert 'ChannelMetricGate.exclusive' in coordinator and 'ChannelMetricGate.collect(filter.value)' in api
assert coordinator.index('prefs.mark(t, now)') < coordinator.index('YouTubeApiClient(app, network).collect(key, filter)')
assert 'prefs.revision(t) != rev' in coordinator and 'YouTubeCredentialStore(app).read() != key' in coordinator
assert 'history.append(t.brand, t.channel, metric)' in coordinator and 'youtubeChannelId == t.channel' in coordinator
assert 'background && prefs.background() != t' in coordinator and 'job.isActive' in coordinator
assert 'setPeriodic(s.minutes * ChannelSyncRules.MINUTE)' in coordinator and '.setPersisted(true)' in coordinator
assert 'NetworkCapabilities.TRANSPORT_WIFI' in coordinator and 'network.openConnection(URL(url))' in api
assert 'Somente Wi-Fi (automática)' in dialog and 'uma conta escolhida por vez' in dialog
assert 'GeminiCredentialStore' not in coordinator and 'StatisticsSearchClient' not in coordinator
manifest=(root/'app/src/main/AndroidManifest.xml').read_text()
assert 'android.permission.BIND_JOB_SERVICE' in manifest and 'android.permission.RECEIVE_BOOT_COMPLETED' in manifest
for f in (root/'app/src/main/res/xml').glob('gemini*xml'):
    assert 'channel_sync_local_v1.xml' in f.read_text()
print('OK: cache antes de rede, isolamento, intervalos, bloqueio de duplicatas, JobScheduler e Wi-Fi')
