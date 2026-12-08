"""Contrato da configuração JNI e regressões do APK universal (workflow 5)."""
from pathlib import Path
import re
from tempfile import TemporaryDirectory
from zipfile import ZipFile
from verify_native_apks import ABIS, LIBS, verify

root = Path(__file__).resolve().parents[1]
gradle = (root / 'app/build.gradle.kts').read_text()
legacy = ('armeabi', 'mips', 'mips64')
assert set(re.findall(r'"\*\*/([^/]+)/\*\*"', gradle)) == set(legacy)
assert 'jniLibs { excludes +=' in gradle
assert 'isUniversalApk = true' in gradle
include = re.search(r'include\(([^\n]+)\)', gradle).group(1)
assert set(re.findall(r'"([^"]+)"', include)) == set(ABIS)
licenses = tuple(f'assets/licenses/chromaprint/{name}' for name in ('SOURCE.txt', 'LGPL-2.1.txt', 'LICENSE.md'))

def entries(abis):
    return {f'lib/{abi}/{lib}' for abi in abis for lib in LIBS} | set(licenses) | {f'lib/{abi}/libsherpa-onnx-jni.so' for abi in abis if abi in ('arm64-v8a', 'x86_64')}

with TemporaryDirectory() as tmp:
    apk = Path(tmp) / 'fixture.apk'
    def write(names):
        with ZipFile(apk, 'w') as z:
            for name in sorted(names):
                z.writestr(name, b'fixture')
    def reject(names, required, reason, only=None):
        write(names)
        try:
            verify(apk, required, only)
        except ValueError as exc:
            assert reason in str(exc), str(exc)
        else:
            raise AssertionError(f'APK inválido aceito: {reason}')
    good = entries(ABIS)
    write(good)
    verify(apk, ABIS)
    for abi in ABIS:
        write(entries((abi,)))
        verify(apk, (abi,), abi)
        reject(entries((abi,)) | {'lib/mips64/libjnidispatch.so'}, (abi,), 'extras', abi)
    for abi in legacy:
        reject(good | {f'lib/{abi}/libjnidispatch.so'}, ABIS, 'extras')
        reject(good | entries((abi,)), ABIS, 'extras')
    reject(entries(ABIS[:-1]), ABIS, 'faltando')
    for lib in LIBS:
        reject(good - {f'lib/arm64-v8a/{lib}'}, ABIS, f'biblioteca {lib} ausente')
    reject(good - {'lib/arm64-v8a/libsherpa-onnx-jni.so'}, ABIS, 'motor Pocket TTS ausente')
    for license in licenses:
        reject(good - {license}, ABIS, 'licença ausente')
print('OK: exclusões JNI, 5 variantes válidas e 17 casos inválidos rejeitados')
