from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
c,u,s,g,r=map(read,('TikTokDisplayClient','TikTokStatisticsDialog','StatisticsScreen','StatisticsApiGuide','TikTokDisplayRules'))
assert 'TikTokDisplayRules.username("@$username") == expected' in c and 'user.id == confirmedId' in c
assert 'MAX_PAGES = 10' in r and 'PAGE_SIZE = 20' in r and 'nextCursor' in c
assert 'instanceFollowRedirects = false' in c and 'Bearer $secret' in c and 'requestMethod = if (list) "POST" else "GET"' in c
assert 'rememberSaveable' not in u and 'secret = true' in u and 'StatsHelpFooter' in u
assert 'TikTokStatisticsDialog(tikTokProfile' in s and 'openTikTok' in s
assert 'user.info.profile' in g and 'video.list' in g
assert 'StatsSnapshot(' not in c+u and 'GeminiCredentialStore' not in c+u and 'SharedPreferences' not in c+u
assert 'Lista parcial' in u and 'vídeos consultados' in u
print('OK: TikTok leitura, identidade, paginação, token temporário, tutorial e rotas')
