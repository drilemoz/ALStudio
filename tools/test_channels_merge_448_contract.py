from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
s=read('StatisticsScreen'); c=read('ChannelSync'); u=read('YouTubeVideosDialog'); upload=read('YouTubeUploadAuthorizationDialog')
# Both development branches must remain reachable, not merely present in the archive.
for token in ('YouTubePermissionsDialog(publicationChannel','ChannelPublicationQueueDialog(brandId, publicationChannel','ChannelAlertsDialog(syncTarget, activeTitle','StatsCompactEvolution(points, officialChart','sharedRound = cachedVideos','ChannelThumbnailCache.avatar(url)'):
    assert token in s, token
assert 'queueAccount = brandId' in s and 'queueAccount = selected.accountId' in read('ExportChannelPublicationDialog')
assert 'YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.upload' in upload and 'if (scheduled)' in upload and 'queue.begin(' in upload
assert 'owner.verifyOwner(channel, token)' in read('YouTubeVideoUploadClient')
# One coordinator, one process-wide mutex for preview, confirm and auto/background video requests.
assert not (p/'ChannelVideoSyncCoordinator.kt').exists()
assert c.count('private val videoGate = Mutex()') == 1
for start,end in [('suspend fun preview(','suspend fun savePreview('),('suspend fun savePreview(','suspend fun refreshVideos('),('suspend fun refreshVideos(','companion object { private val videoGate')]:
    body=c.split(start,1)[1].split(end,1)[0]
    assert 'videoGate.tryLock()' in body and 'videoGate.unlock()' in body
assert 'prefs.revision(t) == preview.revision' in c and 'YouTubeCredentialStore(app).read()?.let(::fingerprint) == preview.keyHash' in c
assert 'videos.append(t.brand, t.channel, preview.round)' in c
assert 'coordinator.refreshVideos(target, true)' in c and 'syncCoordinator.refreshVideos(target, false, manual)' in s
assert 'onSharedRefresh = { manualSyncRequest++ }' in s and 'onSharedRefresh?.invoke()' in u
assert 'if (onSharedRefresh != null) return@LaunchedEffect' in u
assert 'ChannelVideoRow(video, enabled = enabled, onClick = onVideos)' in s and 'ChannelVideoRow(v)' in u
assert 'coordinator.savePreview(ChannelSyncTarget(brandId, channelId), r)' in u
assert 'prefs.videosPaused(t)' in c and 'ChannelCollectionKind.VIDEOS' in c
assert '!publicationOpen && !queueOpen && !reportOpen && !alertsOpen && !permissionsOpen' in s
assert 'refreshRequest = manualSyncRequest' in s and 'YouTubeAnalyticsPanel(' in s
assert 'ChannelCacheRules.ANALYTICS_TTL_MS' in read('YouTubeAnalyticsDialog')
assert 'titles, repliedHere)' in read('YouTubeCommentsPanel')
assert 'MAX_BYTES = 12 * 1024 * 1024' in read('ChannelThumbnail')
print('OK: duas séries integradas, autorização, fila, alertas, cache único, sincronização, histórico e confirmação')
