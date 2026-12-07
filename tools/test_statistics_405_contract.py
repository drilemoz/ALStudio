from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda name:(p/(name+'.kt')).read_text()
ui, store, profiles, dialogs=map(read, ('StatisticsScreen','StatisticsStore','StatisticsProfiles','StatisticsProfileDialogs'))
assert 'row.optString("brandId", StatsBrand.LEGACY_ID)' in store
assert 'groupBy { it.brandId to it.platform }' in store and 'takeLast(60)' in store
assert 'rows.filter { it.brandId == brandId }' in ui and 'brandRows.filter' in ui
assert 'store.saveBrand(editing?.id, name)' in ui and 'store.saveProfile(brand.id, profile)' in ui
assert 'old.url == clean.url || (old.youtubeChannelId == null && load().none' in store and 'hasHistory || old.youtubeChannelId != null' in dialogs
assert 'Ao salvar, você confirma' in dialogs and 'uri.userInfo == null' in profiles
assert 'MODE_PRIVATE' in store and 'writeBrands' in store
print('OK: compatibilidade legado, marcas independentes, histórico protegido, cadastro e validação')
