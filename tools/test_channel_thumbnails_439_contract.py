from pathlib import Path
p = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read = lambda name: (p/(name+'.kt')).read_text()
c = read('ChannelThumbnail')
for token in ['LruCache<String, Entry>', '12 * 1024 * 1024', 'Semaphore(3)', 'Mutex()', 'withLock', 'withPermit', 'Dispatchers.IO', 'allocationByteCount', 'TTL_MS', 'SystemClock.elapsedRealtime()', 'YouTubeVideoRules::thumbnail', 'ensureActive()', 'distinct(), 640, retry)', 'maxDimension = dimension', 'attempt++', 'boundsInWindow()']:
    assert token in c, token
assert 'File(' not in c and 'GlobalScope' not in c and 'Credential' not in c
for name in ['YouTubeVideosDialog','YouTubeVideoDetail','YouTubeCommentsPanel','YouTubeAnalyticsDialog']:
    assert 'ChannelThumbnail(' in read(name), name
assert 'ChannelVideoRow(video, enabled = enabled' in read('StatisticsScreen') and 'ChannelThumbnail(video' in read('YouTubeVideosDialog')
assert 'visibleOnly = true' in read('YouTubeAnalyticsDialog')
assert 'thumbnails(default(url),medium(url))' in read('YouTubeVideos')
assert 'medium ?: standard' in read('YouTubeVideos')
assert 'thumbnailFallback' in read('YouTubeVideosStore') and 'thumbnailFallback: String? = null' in read('YouTubeVideoRules')
assert 'if (thumbnails) for (v in pageVideos)' not in read('YouTubeVideosDialog')
assert 'instanceFollowRedirects = false' in read('YouTubeVideosDialog') and '256 * 1024' in read('YouTubeVideosDialog')
print('OK: miniaturas compartilhadas, limites, fallback, cache e integração de cinco superfícies')
