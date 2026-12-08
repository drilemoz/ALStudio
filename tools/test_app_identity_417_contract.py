from pathlib import Path
root = Path(__file__).resolve().parents[1]
p = root/'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p/(n+'.kt')).read_text()
ui, cert, client, home, main, compact, yt, analytics = map(read, ('AppIdentityScreen','AppCertificateIdentity','YouTubeApiClient','HomeScreens','MainActivity','StatisticsCompactUi','StatisticsApiSettings','YouTubeAnalyticsDialog'))
assert 'StatsCopyValue("Pacote Android", context.packageName)' in ui
assert 'StatsCopyValue("SHA-1", sha1)' in ui and 'StatsCopyValue("SHA-256", sha256)' in ui
assert 'Copiar todas' not in ui and 'ClipData.newPlainText(label, value)' in compact
assert 'GET_SIGNING_CERTIFICATES' in cert and 'GET_SIGNATURES' in cert and 'apkContentsSigners' in cert
assert 'signingCertificateHistory' not in cert and 'AppCertificateIdentity.singleSha1(app)' in client
assert 'onClick("app_identity")' in home and '"app_identity" -> AppIdentityScreen(::back)' in main
assert all('AppIdentityDialog { showIdentity = false }' in t for t in (compact,yt,analytics))
assert 'certificates = withContext(Dispatchers.IO)' in ui and 'Certificados indisponíveis' in ui
print('OK: identificação do APK, cópia individual e atalhos de configuração')
