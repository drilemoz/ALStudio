from pathlib import Path
import json,re,xml.etree.ElementTree as ET
from check_version_sync import check
root=Path(__file__).resolve().parents[1]
base=root/'app/src/main/java/alsistemas/alstudio'
assert check(root)==('0.1.337',338) or tuple(map(int,check(root)[0].split('.')))>(0,1,337)
gradle=(root/'app/build.gradle.kts').read_text()
assert 'namespace = "alsistemas.alstudio"' in gradle and 'applicationId = "alsistemas.alstudio"' in gradle
assert 'buildConfigField("String", "GITHUB_RELEASE_REPOSITORY", "\\\"drilemoz/ALStudio\\\"")' in gradle
assert ET.parse(root/'app/src/main/res/values/strings.xml').find("string[@name='app_name']").text=='ALStudio'
assert 'android:label="@string/app_name"' in (root/'app/src/main/AndroidManifest.xml').read_text()
assert 'ALStudio-v$version-universal.apk' in (base/'GitHubUpdateCore.kt').read_text()
assert 'ALStudio-v{VERSION}' in (root/'tools/package_apks.py').read_text()
assert 'ALStudio-v$VERSION-' in (root/'.github/workflows/android-apk.yml').read_text()
assert 'Java_alsistemas_alstudio_music_NativeFingerprint_start' in (root/'app/src/main/cpp/fingerprint.cpp').read_text()
assert 'System.loadLibrary("alstudio_fingerprint")' in (base/'music/NativeFingerprint.kt').read_text()
assert 'libalstudio_fingerprint.so' in (root/'tools/verify_native_apks.py').read_text()
for p in root.rglob('*'):
 if not p.is_file() or '__pycache__' in p.parts or p==Path(__file__).resolve(): continue
 if p.suffix not in {'.kt','.kts','.xml','.json','.py','.cpp','.sh','.yml','.md','.txt'}:continue
 assert not re.search(r'(?i)uai[ _.-]?(cortes|music[aá]?|música)|com\.alsistemas',p.read_text()),p
print('OK: pacote, identidade, canal fixo, APKs e JNI do ALStudio')
