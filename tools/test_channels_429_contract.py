from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
r=(p/'ChannelReportRules.kt').read_text(); u=(p/'ChannelReportDialog.kt').read_text(); s=(p/'StatisticsScreen.kt').read_text(); c=(p/'GeminiVideoCaptionClient.kt').read_text()
method=c.split('suspend fun generateChannelStrategy',1)[1].split('/** Estúdio de Voz',1)[0]
assert 'it.brandId == account && it.platform == platform && it.source == "manual"' in r
assert 'StatisticsHistoryRules.inWindow' in r and 'distinct().size == 1' in r
assert 'if (exact)' in u and 'remember(rows)' in u and 'exact = false' in u
assert 'HistoryComparison(' in u and 'ChannelReportRules.remaining' in u
assert 'remember(brandId, chartPlatform, activeProfile)' in s and 'ChannelReportDialog(brandId, chartPlatform, brandRows' in s
assert 'strategy: ChannelStrategy' in method and 'strategy.prompt()' in method
assert method.count('requestJsonOnce(')==1 and 'generateRecovering' not in method and 'failover' not in method
assert '"tools"' not in method and '"channel_strategy"' in method and '"STOP"' in method
assert 'confirm = true' in u and 'Enviar uma vez' in u and 'GeminiLocalPacing' in u and 'GeminiCredentialStore' in u
assert 'client.generateChannelStrategy(key, selectedModel, selectedStrategy)' in u
assert 'LaunchedEffect' not in u and 'rememberSaveable' not in u and 'client.cancel()' in u
assert all(x not in r+u for x in ['YouTubeMetrics', 'YouTubeAnalytics', 'YouTubeVideosStore', 'FacebookStatistics', 'TikTokStatistics'])
print('OK: escopo manual, consentimento, meta local e envio Gemini limitado a objetivo fixo')
