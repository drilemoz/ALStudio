from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
s,u,c,r=map(read,('StatisticsScreen','YouTubeVideosDialog','ChannelSync','ChannelEvolutionRules'))
prefs=c
c=c.split('suspend fun refreshVideos(',1)[1].split('companion object { private val videoGate',1)[0]
assert 'StatsCompactEvolution(points, officialChart' in s and 'height(if (min == max) 32.dp else 56.dp)' in s
assert 'expanded && points.size >= 2' in s and 'Última mudança observada' in s and 'sem alteração observada' in s
assert 'sorted.zipWithNext().lastOrNull' in r and 'count >= 2 && min == max' in r
assert 'ChannelVideoRow(video, enabled = enabled, onClick = onVideos)' in s and 'ChannelVideoRow(v)' in u
assert 'sharedRound = cachedVideos' in s and 'if (onSharedRefresh != null) sharedRound else pending?.round ?: rounds.lastOrNull()' in u
assert 'if (onSharedRefresh != null) return@LaunchedEffect' in u and 'if (onClose != null) confirm = true else onSharedRefresh?.invoke()' in u
assert 'if (latestVideos != cachedVideos) { cachedVideos = latestVideos' in s and 'videoCacheReady && !videoCacheError' in s
assert 'repeatOnLifecycle(Lifecycle.State.RESUMED)' in s and 'syncAllowed' in s
assert 'ChannelSyncRules.manualDue(now, cached, prefs.videoAttempt(t))' in c and 'ChannelSyncRules.due(settings.minutes, now, cached, prefs.videoAttempt(t))' in c
assert c.index('prefs.markVideoAttempt(t, now)') < c.index('YouTubeVideosClient(YouTubeApiClient(app, network)).collect')
assert 'prefs.networkFor(if (manual) settings.copy(wifiOnly = false) else settings)' in c
assert 'videoGate.tryLock()' in c and 'videoGate.unlock()' in c and 'jobContext.ensureActive()' in c and 'prefs.revision(t) != rev' in c and 'YouTubeCredentialStore(app).read() != key' in c
assert 'videos.append(t.brand, t.channel, round)' in c and 'youtubeChannelId == t.channel' in prefs
assert ':videoAttempt' in prefs and 'Não somamos a lista para substituir o total oficial' in s
assert all(x not in c for x in ('Gemini','client.upload','JobScheduler','AuthorizationRequest'))
print('OK: evolução compacta, cache único, coleta pública limitada, intervalos, Wi-Fi e isolamento')
