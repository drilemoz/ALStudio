from pathlib import Path
src = Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
def read(name): return (src/(name+'.kt')).read_text()
share = read('SharedMediaActivity')
view = share.split('request.action == Intent.ACTION_VIEW',1)[1].split('return listOf(uri)',1)[0]
assert all(t in view for t in ['request.data', 'startsWith("audio/")', 'uri.scheme != "content"', 'checkUriPermission'])
assert 'require(info.audio && !info.video)' in share and 'if (item.audio && !item.video)' in share
assert 'Intent(context, MusicActivity::class.java)' in read('OpenMusicPlayer')
assert 'onPlay(savedUri!!)' in read('QuickAudioSessionScreen')
assert 'openMusicPlayer(context, uri, extractedAudioName)' in read('QuickVideoToolsScreen')
assert 'savedExtraction = destination' in read('AudioScreen')
player=read('music/MusicActivity')
for t in ['LaunchedEffect(playbackController, pendingAudio)', 'controller.getMediaItemAt(it).mediaId == track.id', 'controller.addMediaItem(track.mediaItem())', 'controller.seekTo(index, 0L)', 'controller.play()', 'audioHandled']:
    assert t in player
print('OK: integração de áudio com o player existente e abertura pelo Android')
