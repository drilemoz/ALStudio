from pathlib import Path
import xml.etree.ElementTree as ET
from zipfile import ZipFile
from tempfile import TemporaryDirectory
from verify_native_apks import verify, ABIS, LIBS, POCKET_ABIS, POCKET_LIB
root=Path(__file__).resolve().parents[1]
base=root/'app/src/main/java/alsistemas/alstudio'
manifest=ET.parse(root/'app/src/main/AndroidManifest.xml').getroot(); ns='{http://schemas.android.com/apk/res/android}'
app=manifest.find('application')
assert len([x for x in app.findall('activity') if x.find('intent-filter') is not None])==1
assert any(x.get(ns+'name')=='.music.MusicActivity' and x.get(ns+'exported')=='false' for x in app.findall('activity'))
assert len(app.findall('provider'))==1
assert {x.get(ns+'name') for x in app.findall('service')} >= {'.music.OperationService','.music.OnlineOperationService','.music.PlaybackService'}
assert not any('UpdateJob' in x.get(ns+'name','') for x in app.findall('service'))
main=(base/'MainActivity.kt').read_text(); picker=(base/'DeviceAudioPicker.kt').read_text(); music=(base/'music/MusicActivity.kt').read_text(); home=(base/'HomeScreens.kt').read_text()
assert 'Biblioteca musical' in home and 'onMusicLibrary' in main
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
