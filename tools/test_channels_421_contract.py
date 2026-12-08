from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
ui,store,model,api,rules,cache,loader=map(read,('StatisticsScreen','StatisticsStore','StatisticsProfiles','YouTubeApiClient','YouTubeApiRules','YouTubeMetricsStore','YouTubeVideosDialog'))
assert 'val parentId: String? = null' in model and 'val rootId: String' in model
assert 'row.optString("parentId").takeIf' in store and '.put("parentId", b.parentId ?: "")' in store
assert 'brands + StatsBrand(id, clean.name, mapOf(clean.platform to clean), rootId)' in store
assert 'snapshot.platform in it.platforms' in store and 'profile.platform in brand.platforms' in store
assert 'store.addAccount(brand.rootId, profile)' in ui and 'brands.filter { it.rootId == root.id }' in ui
assert 'youtubeRows = emptyList(); youtubeError = null; brandId = id' in ui
assert 'remember(brandId, youtubeProfile?.youtubeChannelId)' in ui and 'it.id == youtubeProfile?.youtubeChannelId' in ui
assert 'thumbnails(default(url),medium(url),high(url))' in rules and 'YouTubeApiRules.avatar' in api
assert 'it.brandId == brandId && it.channel.id == channelId' in cache and 'YouTubeHistoryRules.fresh(time, now)' in cache
assert 'writeIdentities(identities(System.currentTimeMillis()).filter' in cache
assert 'loadBoundedYouTubeImage(YouTubeApiRules.avatar' in loader and 'instanceFollowRedirects = false' in loader and '256 * 1024' in loader
assert 'store.bindYouTube(brand.id, youtubeProfile, metric.channelId)' in ui and 'store.registerVerifiedYouTube(selectedBrand.id' in ui
assert 'enabled = canAuthorizePublication) { Icon(Icons.Default.FileUpload' in ui
print('OK: escopos de conta, leitura legada, isolamento, identidade oficial e carregamento seguro')
