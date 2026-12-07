from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda name:(p/(name+'.kt')).read_text()
ui,screen,client,parser,store,profiles=map(read,('YouTubeMetricsDialog','StatisticsScreen','YouTubeApiClient','YouTubeMetrics','YouTubeMetricsStore','StatisticsStore'))
assert 'client.collect(credentials.read()' in ui and 'Confirmar e salvar' in ui and 'YouTubeMetricsDialog' in screen
assert 'store.bindYouTube(brand.id, youtubeProfile, metric.channelId)' in screen and 'youtubeStore.append(brand.id, metric.channelId, metric)' in screen
assert 'expected.youtubeChannelId == null || expected.youtubeChannelId == channelId' in profiles and 'current == expected' in profiles
assert 'stats.opt("hiddenSubscriberCount") == false' in parser and 'number("videoCount")' in parser
assert 'YouTubeHistoryRules.fresh' in store and 'takeLast(60)' in store and 'youtube_metrics_local_v1' in store
assert 'Registros manuais (separados da API)' in screen and 'officialChart' in screen and 'Apagar histórico oficial' in screen
for f in (root/'app/src/main/res/xml').glob('gemini*xml'):
    assert 'youtube_metrics_local_v1.xml' in f.read_text()
print('OK: coleta explícita, vínculo, valores ocultos, cache temporário e separação de fontes')
