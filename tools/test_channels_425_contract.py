from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
s,ui,detail,rules=map(read,('StatisticsScreen','YouTubeVideosDialog','YouTubeVideoDetail','ChannelVideoDetailRules'))
assert 'recentVideoId = v.id' in s and 'remember(brandId, youtubeProfile?.youtubeChannelId)' in s
assert 'YouTubeVideoDetail(brandId, youtubeProfile.youtubeChannelId, round, id, false' in s
assert 'YouTubeVideoDetail(brandId, channelId, round, v.id, pending != null' in ui
assert 'YouTubeVideosStore(context).load(brandId, channelId)' in detail
assert 'round.channelId != channelId' in rules and 'YouTubeHistoryRules.fresh' in rules and 'singleOrNull' in rules
assert 'Preview' not in rules and 'Prévia não salva' in detail and 'Histórico salvo' in detail
assert 'StatsCopyValue("Link da publicação", link)' in detail and 'StatsCopyValue("ID do vídeo", video.id)' in detail
assert 'watchUrl(video.id)' in detail and 'validId(videoId)' in rules
assert 'ChannelThumbnail(video' in detail and 'contentScale = ContentScale.Fit' in detail and 'distinct(), 640, retry)' in read('ChannelThumbnail') and 'maxDimension = dimension' in read('ChannelThumbnail')
assert 'usePlatformDefaultWidth = false' in detail and 'systemBarsPadding()' in detail
assert 'statsNumber(sample.video.views)' in detail and 'statsNumber(count)' in detail
assert 'GeminiCredentialStore' not in detail and 'YouTubeVideosClient' not in detail and '.append(' not in detail
print('OK: detalhes compartilhados, histórico isolado, prévia separada, miniatura opcional e atalhos validados')
