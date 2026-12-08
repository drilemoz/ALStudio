from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
screen,ui,client,store,rules=map(read,('StatisticsScreen','YouTubeVideosDialog','YouTubeVideos','YouTubeVideosStore','ChannelVideoListRules'))
assert 'key(linkedVideoChannel)' in screen and 'YouTubeVideosPanel(brandId, linkedVideoChannel, Modifier.weight(1f)' in screen
assert 'onCacheChanged = { videoRevision++ }' in screen
assert 'store.load(brandId, channelId)' in ui and 'store.append(brandId, channelId, r)' in ui
assert 'Confirmar e salvar coleta' in ui and 'job?.cancel()' in ui
assert 'if (thumbnails) for (v in pageVideos)' in ui and 'var thumbnails by remember { mutableStateOf(true) }' in ui
assert 'ChannelVideoListRules.page(visible, currentPage)' in ui and 'PAGE_SIZE = 20' in rules
assert 'contentDetails/duration' in client and 'snippet.optString("description")' in client
assert 'MAX_DESCRIPTION_CHARS' in store and 'number("durationSeconds")' in store
assert 'v.optString("description", "")' in store
assert 'snippet.optString("channelId") != channelId' in client and '!= "public"' in client
assert 'v.comments == 0L' in rules and 'v.comments == null' in rules
assert 'if (onClose != null) TextButton(onClick = { erase = true }' in ui
assert 'GeminiCredentialStore' not in ui and 'GeminiCredentialStore' not in client
print('OK: painel embutido, cache isolado, filtros, paginação e consentimento preservados')
