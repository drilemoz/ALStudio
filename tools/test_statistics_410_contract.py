from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
client,store,ui,screen,main=map(read,('YouTubeVideos','YouTubeVideosStore','YouTubeVideosDialog','StatisticsScreen','MainActivity'))
for token in ['"contentDetails"','"playlistItems"','nextPageToken','seenTokens','chunked(50)','repeat(10)','ensureActive()','snippet.optString("channelId") != channelId','!= "public"']:
    assert token in client,token
assert 'noBackupFilesDir' in store and 'AtomicFile' in store and 'YouTubeHistoryRules.fresh' in store and 'MAX_ROUNDS' in store
assert 'Confirmar e salvar coleta' in ui and 'job?.cancel()' in ui and 'LazyColumn' in ui and 'ChannelThumbnail(video' in read('YouTubeVideoDetail') and 'distinct(), 640, retry)' in read('ChannelThumbnail') and 'maxDimension = dimension' in read('ChannelThumbnail') and 'attempt++' in read('ChannelThumbnail') and 'YouTubeVideoDetail(brandId, channelId' in ui
assert 'youtubeProfile?.youtubeChannelId != null' in screen and 'YouTubeVideosDialog(brand.id' in screen
assert 'AppForegroundMaintenance(context, githubUpdates, importScope)' in main
assert 'YouTubeVideosStore(context).pruneExpired()' in read('AppForegroundMaintenance')
print('OK: paginação, canal, armazenamento, confirmação e interface')
