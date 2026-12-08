from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
sync,screen,ui,comments,analytics,settings=map(read,('ChannelSync','StatisticsScreen','YouTubeVideosDialog','YouTubeCommentsPanel','YouTubeAnalyticsDialog','ChannelSyncSettingsDialog'))
for token in ['suspend fun refreshVideos','videoGate.tryLock()','videoGate.unlock()','prefs.videoAttempt(t)','prefs.markVideoAttempt(t, now)','YouTubeVideosClient(YouTubeApiClient(app, network)).collect','videos.append(t.brand, t.channel, round)','prefs.videosPaused(t)','prefs.revision(t) != rev','YouTubeCredentialStore(app).read() != key','coordinator.refreshVideos(target, true)']:
    assert token in sync, token
assert sync.index('prefs.markVideoAttempt(t, now)') < sync.index('YouTubeVideosClient(YouTubeApiClient(app, network)).collect')
assert 'syncCoordinator.refreshVideos(target, false, manual)' in screen and 'cacheRevision = videoRevision' in screen
assert 'LaunchedEffect(brandId, channelId, cacheRevision)' in ui and 'if (onClose != null) confirm = true' in ui
assert 'ChannelSyncStore(context).clearVideos(ChannelSyncTarget(brandId, channelId))' in ui
assert 'refreshRequest = manualSyncRequest' in screen and screen.count('refreshRequest = manualSyncRequest') == 2
for panel in [comments,analytics]:
    assert 'LaunchedEffect(refreshRequest, enabled, busy)' in panel and 'handledRefresh != refreshRequest' in panel
assert 'nenhum OAuth interativo em segundo plano' in settings
print('OK: sincronização independente, cache, cancelamento, exclusão protegida e atualização de abas')
