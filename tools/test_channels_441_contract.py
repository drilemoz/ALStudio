from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
s,u,c,thumb=map(read,('StatisticsScreen','YouTubeVideosDialog','ChannelSync','ChannelThumbnail'))
prefs=c
preview=c.split('suspend fun preview(',1)[1].split('suspend fun savePreview(',1)[0]
assert 'videoGate.tryLock()' in preview and 'finally { videoGate.unlock() }' in preview
assert 'ChannelSyncRules.manualDue' in preview and preview.index('prefs.markVideoAttempt(t, now)') < preview.index('.collect(key, t.channel, progress)')
assert 'prefs.revision(t) == rev' in preview and 'YouTubeCredentialStore(app).read() == key' in preview and 'videos.append' not in preview
assert 'coordinator.preview(ChannelSyncTarget(brandId, channelId))' in u and 'Confirmar e salvar coleta' in u
clear=prefs.split('fun clearVideos(',1)[1].split('fun resumeVideos(',1)[0]
assert 'synchronized(lock)' in clear and clear.index('revision(t) + 1') < clear.index('YouTubeVideosStore(app).clear(t.brand)')
assert 'ChannelCollectionKind.VIDEOS' in clear and 'clearVideos(ChannelSyncTarget(brandId, channelId))' in u
assert 'LruCache<String, Entry>(MAX_BYTES)' in thumb and 'allocationByteCount' in thumb and '12 * 1024 * 1024' in thumb and 'TTL_MS' in thumb
assert 'YouTubeVideoRules::thumbnail' in thumb and 'instanceFollowRedirects = false' in u
assert 'catch (_: Exception) { videoCacheError = true }' in s and 'catch (_: Exception) { cachedVideos = null; videoCacheError = true }' not in s
assert s.index('Icon(Icons.Default.Refresh, "Atualizar canal e aba selecionada")') < s.index('StatsChannelAvatar(chartPlatform')
assert '"Totais: ${statsDate(it)}"' in s and '!publicationOpen && !queueOpen && !reportOpen && !alertsOpen' in s
print('OK: coleta coordenada, invalidação de histórico, cache limitado e cabeçalho compacto')
