from pathlib import Path
root = Path(__file__).resolve().parents[1]
p = root/'app/src/main/java/alsistemas/alstudio'
s = (p/'StatisticsScreen.kt').read_text()
nav = (p/'HomeScreens.kt').read_text()
assert 'Triple("statistics",Icons.Default.Insights,"Canais")' in nav
assert 'BackHandler(channelsSettings)' in s and 'if (!channelsSettings) MainNav' in s
settings, main = s.split('if (channelsSettings) {', 1)[1].split('Text("Canais",', 1)
for label in ['Conexões de APIs', 'Registrar dados manuais', 'Importar captura', 'Configurar Gemini', 'Identificação do aplicativo', 'Tutorial e ajuda']:
    assert label in settings, label
for label in ['Visão geral', 'Vídeos', 'Comentários', 'Analytics']:
    assert label in main
assert 'key(brandId, chartPlatform, channelTab)' in s
assert 'latest[chartPlatform]' in s and 'latestYouTube.takeIf { chartPlatform == StatsPlatform.YOUTUBE }' in s
assert 'it.channelId == youtubeProfile?.youtubeChannelId && it.views != null' in s
assert 'videosStore.load(brandId, id).lastOrNull()' in s and 'remember(brandId, youtubeProfile?.youtubeChannelId)' in s
assert 'videoRevision++' in s and '.take(3)' in s
assert 'ChannelVideoRow(video, enabled = enabled, onClick = onVideos)' in s
assert 'enabled = canAuthorizePublication) { Icon(Icons.Default.FileUpload' in s and 'enabled = canOpenAlerts) {' in s and 'Icon(Icons.Default.Notifications' in s
assert 'YouTubeAnalyticsDialog(youtubeProfile.youtubeChannelId' in s
assert 'youtubeStore.append(brand.id, metric.channelId, metric)' in s
assert 'store.append(snapshot)' in s
assert 'client.collect(' not in s and 'GeminiCredentialStore' not in s
print('OK: central, configurações, isolamento por marca/plataforma, cache existente, pré-autorização de envio e notificações desabilitadas')
