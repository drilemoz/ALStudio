from pathlib import Path
import xml.etree.ElementTree as ET
from zipfile import ZipFile
from tempfile import TemporaryDirectory
from verify_native_apks import verify, ABIS, LIBS, POCKET_ABIS, POCKET_LIB
root=Path(__file__).resolve().parents[1]
base=root/'app/src/main/java/alsistemas/alstudio'
manifest=ET.parse(root/'app/src/main/AndroidManifest.xml').getroot(); ns='{http://schemas.android.com/apk/res/android}'
app=manifest.find('application')
# Preserve a single launcher and explicitly allow the audio/video share entry.
def validate_activity_filters(application):
    activities = application.findall('activity')
    filtered = [a for a in activities if a.findall('intent-filter')]
    assert sorted(a.get(ns+'name') for a in filtered) == ['.MainActivity', '.SharedMediaActivity']
    assert not application.findall('activity-alias')
    expected = {
        '.MainActivity': ({'android.intent.action.MAIN'}, {'android.intent.category.LAUNCHER'}, set()),
        '.SharedMediaActivity': ({'android.intent.action.SEND', 'android.intent.action.SEND_MULTIPLE'}, {'android.intent.category.DEFAULT'}, {'audio/*', 'video/*'}),
    }
    for a in filtered:
        assert a.get(ns+'exported') == 'true'
        filters = a.findall('intent-filter')
        if a.get(ns+'name') == '.SharedMediaActivity':
            assert len(filters) == 2
            view = filters[1]
            assert [x.get(ns+'name') for x in view.findall('action')] == ['android.intent.action.VIEW']
            assert [x.get(ns+'name') for x in view.findall('category')] == ['android.intent.category.DEFAULT']
            assert [x.attrib for x in view.findall('data')] == [{ns+'scheme':'content',ns+'mimeType':'audio/*'}]
        else:
            assert len(filters) == 1
        f = filters[0]
        actions, categories, mimes = expected[a.get(ns+'name')]
        assert {x.get(ns+'name') for x in f.findall('action')} == actions
        assert {x.get(ns+'name') for x in f.findall('category')} == categories
        assert {x.get(ns+'mimeType') for x in f.findall('data')} == mimes
        assert all(set(x.attrib) == {ns+'mimeType'} for x in f.findall('data'))
    assert {a.get(ns+'name') for a in activities if a.get(ns+'exported') == 'true'} == set(expected)

validate_activity_filters(app)
from copy import deepcopy
for case in ('extra_launcher', 'wildcard', 'extra_filter', 'missing_share', 'view_video', 'view_web', 'exported_music'):
    altered = deepcopy(app)
    share = next(a for a in altered.findall('activity') if a.get(ns+'name') == '.SharedMediaActivity')
    if case == 'extra_launcher':
        launcher = next(a for a in altered.findall('activity') if a.get(ns+'name') == '.MainActivity')
        duplicate = deepcopy(launcher)
        duplicate.set(ns+'name', '.UnexpectedActivity')
        altered.append(duplicate)
    elif case == 'wildcard':
        share.find('intent-filter/data').set(ns+'mimeType', '*/*')
    elif case == 'extra_filter':
        share.append(deepcopy(share.find('intent-filter')))
    elif case == 'view_video':
        share.findall('intent-filter')[1].find('data').set(ns+'mimeType', 'video/*')
    elif case == 'view_web':
        share.findall('intent-filter')[1].find('data').set(ns+'scheme', 'https')
    elif case == 'missing_share':
        altered.remove(share)
    else:
        next(a for a in altered.findall('activity') if a.get(ns+'name') == '.music.MusicActivity').set(ns+'exported', 'true')
    try:
        validate_activity_filters(altered)
    except AssertionError:
        pass
    else:
        raise AssertionError(f'Manifesto inválido aceito: {case}')
assert any(x.get(ns+'name')=='.music.MusicActivity' and x.get(ns+'exported')=='false' for x in app.findall('activity'))
assert len(app.findall('provider'))==1
assert {x.get(ns+'name') for x in app.findall('service')} >= {'.music.OperationService','.music.OnlineOperationService','.music.PlaybackService'}
assert not any('UpdateJob' in x.get(ns+'name','') for x in app.findall('service'))
main=(base/'MainActivity.kt').read_text(); picker=(base/'DeviceAudioPicker.kt').read_text(); music=(base/'music/MusicActivity.kt').read_text(); home=(base/'HomeScreens.kt').read_text()
assert 'HomeTool("music", "Músicas", Icons.Default.LibraryMusic, onMusicLibrary)' in home and 'onMusicLibrary' in main
assert 'includeMusicLibrary = true' in main and 'mediaTasks.audio(uri' in main
assert 'StartActivityForResult()' in picker and 'callback(result.data?.data)' in picker
assert 'EXTRA_PICK_AUDIO' in picker and 'chooseForEditor(song)' in music and 'setResult(RESULT_OK' in music
assert 'ProjectStore(this).theme()' in music and 'Updates.' not in music
assert not (base/'music/Updates.kt').exists()
assert 'Java_alsistemas_alstudio_music_NativeFingerprint_start' in (root/'app/src/main/cpp/fingerprint.cpp').read_text()
with TemporaryDirectory() as tmp:
    path=Path(tmp)/'universal.apk'
    with ZipFile(path,'w') as z:
        for abi in ABIS:
            for lib in LIBS: z.writestr(f'lib/{abi}/{lib}',b'')
            if abi in POCKET_ABIS: z.writestr(f'lib/{abi}/{POCKET_LIB}',b'')
        for name in ('SOURCE.txt','LGPL-2.1.txt','LICENSE.md'): z.writestr(f'assets/licenses/chromaprint/{name}',b'')
    verify(path,ABIS)
    with ZipFile(path,'w') as z: z.writestr('lib/arm64-v8a/libchromaprint.so',b'')
    try: verify(path,ABIS)
    except ValueError: pass
    else: raise AssertionError('APK incompleto aceito')
print('OK: integração da biblioteca, seletor, manifesto, atualizador único e contrato nativo simulado')
