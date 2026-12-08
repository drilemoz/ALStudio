from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
s,ui,client,rules,api=map(read,('StatisticsScreen','YouTubeCommentsPanel','YouTubeCommentsClient','ChannelCommentRules','YouTubeApiClient'))
assert 'key(brandId, chartPlatform, channelTab)' in s and 'YouTubeCommentsPanel(linkedVideoChannel, cachedVideos?.videos.orEmpty()' in s
assert 'channelTab == "Comentários" && chartPlatform == StatsPlatform.YOUTUBE && linkedVideoChannel != null' in s
assert 'rememberCoroutineScope()' in ui and 'withContext(Dispatchers.IO)' in ui and 'job?.cancel()' in ui
assert 'if (busy || !enabled' in ui and 'ensureActive()' in ui and 'videoId != requestedVideo' in ui
assert 'page.next !in visited' in ui and 'pages >= ChannelCommentRules.MAX_PAGES' in ui and '.distinctBy { it.id }' in ui
assert 'credentials.read()' in ui and 'api::get' in client and 'requestMethod = "GET"' in api
assert 'ChannelCommentRules.matches(channelId, videoId, owner, video)' in client and 'validCommentId(id)' in client
assert '"allThreadsRelatedToChannelId" to channel else "videoId" to video' in rules
assert '"moderationStatus" to "published"' in rules and '"textFormat" to "plainText"' in rules and '"order" to "time"' in rules
assert 'PAGE_SIZE = 50' in rules and 'MAX_PAGES = 5' in rules and 'c.replies == 0L' in rules
assert 'commentsDisabled' in api and 'Comentários desativados' in api
assert all(t not in ui+client+rules for t in ('GeminiCredentialStore','SharedPreferences','AtomicFile','comments.insert','comments.delete','setModerationStatus','requestMethod = "POST"','youtube.force-ssl'))
assert 'LaunchedEffect(channelId, videoId, enabled)' in ui and 'if (enabled && last == 0L) fetch(false)' in ui
assert 'LaunchedEffect' not in client+rules
print('OK: comentários públicos isolados, leitura automática limitada e proteção contra escrita')
