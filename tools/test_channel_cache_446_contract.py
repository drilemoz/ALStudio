from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda name:(p/(name+'.kt')).read_text()
image, analytics, sync, rules=map(read, ('ChannelThumbnail','YouTubeAnalyticsDialog','ChannelSync','ChannelCacheRules'))
for token in ['LruCache<String, Long>(256)', 'ChannelCacheRules.imageKey(url, dimension)', 'if (retry) failures.remove(key)', 'failures.put(key, SystemClock.elapsedRealtime())', 'retry = attempt > 0', 'ChannelCacheRules.FAILURE_TTL_MS']:
    assert token in image, token
assert 'FAILURE_TTL_MS = 60_000L' in rules and 'ANALYTICS_TTL_MS = 120_000L' in rules
assert analytics.index('owner.verifyOwner(channelId, token)') < analytics.index('suspend fun daily()')
for token in ['remember(channelId) { mutableStateOf<DailyAnalyticsCache?>', 'cached.start == selected.start && cached.end == selected.end', 'ChannelCacheRules.ANALYTICS_TTL_MS', 'if (force) dailyCache = null', 'requestReport(force = true)', 'dailyCache?.wallTime ?: collectedAt', 'Cobertura consultada:']:
    assert token in analytics, token
assert sync.index('val attempted = prefs.videoAttempt(t)') < sync.index('val cached = videos.load(')
assert sync.index('val attempted = prefs.attempt(t)') < sync.index('val cached = history.load(')
print('OK: cache negativo limitado, resolução, expiração, atualização explícita, cobertura e pré-filtro de histórico')
