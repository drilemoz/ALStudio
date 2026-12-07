from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
client=(p/'StatisticsSearchClient.kt').read_text(); ui=(p/'StatisticsSearchUi.kt').read_text(); guide=(p/'StatisticsApiGuide.kt').read_text()
assert 'URL("Consulta pelo link", "url_context", "statistics_url_context")' in client
assert 'put(mode.tool, JSONObject())' in client and 'urlContextMetadata' in client and 'url_context_metadata' in client
assert 'URL_RETRIEVAL_STATUS_SUCCESS' in client and 'StatsProfileRules.sameProfileUrl(expected.url, url)' in client
assert 'check(text.isNotBlank() && sources.isNotEmpty())' in client and 'mode.operation, response, status' in client
assert 'StatsCollectionMode.entries' in ui and 'client.search(profile, model, mode)' in ui and 'URL sem leitura' in ui
assert 'Nenhuma consulta adicional será feita automaticamente' in ui and 'URL Context' in guide and 'generate-content/url-context' in guide
print('OK: contrato de seleção, consulta URL, confirmação de leitura e alternativa explícita')
