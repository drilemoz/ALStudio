from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
c=(p/'YouTubeAnalyticsClient.kt').read_text(); u=(p/'YouTubeAnalyticsDialog.kt').read_text(); s=(p/'StatisticsScreen.kt').read_text()
assert 'YouTubeAnalyticsPanel(linkedVideoChannel, cachedVideos?.videos.orEmpty().associateBy' in s
assert 'channelTab == "Analytics" && chartPlatform == StatsPlatform.YOUTUBE && linkedVideoChannel != null' in s
assert 'key(brandId, chartPlatform, channelTab)' in s and 'key(linkedVideoChannel)' in s
assert 'YouTubeAnalyticsContent(channelId, emptyMap(), true)' in u
assert 'AnalyticsReportKind.SUMMARY' in u and 'AnalyticsReportKind.DAILY' in u and 'AnalyticsDailyChart(r)' in u
assert 'params["dimensions"] = "video"' in c and 'params["sort"] = "-views"' in c and 'params["maxResults"] = "50"' in c
assert 'baseParams(channelId, start, end).toMutableMap()' in c and 'channel==$channelId' in c
assert 'seen.add(it)' in c and 'names.toSet() == expected.toSet()' in c
assert 'AnalyticsReportRules.series' in u and 'if (value != null)' in u
assert 'containsAll(YouTubeAnalyticsClient.scopes)' in u and 'if (!active || !allowed)' in u
assert 'DisposableEffect(Unit)' in u and 'report = null; periodReport = null' in u
assert not any(x in c+u for x in ('SharedPreferences','AtomicFile','GeminiCredentialStore','rememberSaveable','"POST"','client_secret'))
assert 'LaunchedEffect(channelId, kind, period, enabled)' in u and 'requestReport()' in u
assert 'YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.analytics' in u and 'result.hasResolution()' in u and 'launcher.launch' not in u
assert 'owner.verifyOwner(channelId, token)' in u
assert 'LaunchedEffect' not in c
print('OK: painel integrado, leitura automática sem consentimento interativo, escopo e isolamento')
