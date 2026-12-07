from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
client=(p/'StatisticsSearchClient.kt').read_text(); ui=(p/'StatisticsSearchUi.kt').read_text(); screen=(p/'StatisticsScreen.kt').read_text(); guide=(p/'StatisticsApiGuide.kt').read_text()
assert 'google_search' in client and 'groundingChunks' in client and 'sources.isNotEmpty()' in client
assert 'x-goog-api-key' in client and 'GeminiCredentialStore(app).read()' in client and 'instanceFollowRedirects = false' in client
assert 'GeminiLocalPacing(app).beforeRequest' in client and 'ledger.safeRecord' in client
assert 'fun cancel()' in client and '2 * 1024 * 1024' in client and 'finishReason' in client
assert 'settings.javaScriptEnabled = false' in ui and 'settings.blockNetworkLoads = true' in ui and 'job?.cancel()' in ui
assert 'store.append' not in client+ui and 'Registrar números conferidos manualmente' in ui
assert 'StatsSearchDialog' in screen and 'Pesquisar canais' in screen and 'google-search' in guide
print('OK: contrato estático de pesquisa, fontes, credenciais, consumo, cancelamento e revisão manual')
