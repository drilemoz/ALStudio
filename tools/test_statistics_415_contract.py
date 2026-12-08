from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
c,u,s,r,g,store=map(read,('StatisticsCaptureClient','StatisticsCaptureDialog','StatisticsScreen','StatisticsCaptureRules','StatisticsApiGuide','StatisticsStore'))
assert 'inlineData' in c and 'responseMimeType' in c and 'statistics_capture' in c
assert 'MAX_BYTES' in c and 'instanceFollowRedirects = false' in c and 'GeminiLocalPacing' in c
assert 'STOP' in c and 'as? String' in c and 'não some vídeos' in c.lower()
assert 'ActivityResultContracts.GetContent()' in u and 'image != null && consent && !busy' in u
assert 'confirmed && valid && timestamp != null' in u and 'job?.cancel(); client.cancel()' in u
assert 'rememberSaveable' not in u and '"capture"' in u
assert 'store.loadBrands().firstOrNull' in s and 'StatisticsCaptureDialog(brand, captureProfile' in s
assert 'row.optString("source", "manual")' in store and '.put("source", row.source)' in store
assert 'takeLast(60)' in store and 'Importar captura' in g and '6 * 1024 * 1024' in r
print('OK: captura multimodal, consentimento, totais revisados, data, histórico e compatibilidade')
