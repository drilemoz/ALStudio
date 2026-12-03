"""Block release when the acoustic engine is missing from a packaged ABI."""
from pathlib import Path
from zipfile import ZipFile

ABIS = ("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
NAMES = dict(zip(ABIS, ("arm32", "arm64", "x86", "x86_64")))
LIBS = ("libchromaprint.so", "libalstudio_fingerprint.so", "libc++_shared.so")

def verify(path, required, only=None):
    with ZipFile(path) as archive:
        names = set(archive.namelist())
    actual = {n.split('/')[1] for n in names if n.startswith('lib/') and n.endswith('.so') and len(n.split('/')) == 3}
    if not set(required) <= actual or (only is not None and actual != {only}):
        raise ValueError(f"{path.name}: arquiteturas incorretas: {sorted(actual)}")
    for abi in actual:
        for lib in LIBS:
            if f'lib/{abi}/{lib}' not in names:
                raise ValueError(f"{path.name}: biblioteca {lib} ausente em {abi}")
    for name in ('SOURCE.txt','LGPL-2.1.txt','LICENSE.md'):
        if f'assets/licenses/chromaprint/{name}' not in names:
            raise ValueError(f"{path.name}: licença ausente: {name}")

if __name__ == '__main__':
    for abi in (*ABIS, 'universal'):
        paths = list(Path('dist').glob(f'*-{NAMES.get(abi, abi)}.apk'))
        if len(paths) != 1:
            raise SystemExit(f'Esperado um APK para {abi}')
        verify(paths[0], ABIS if abi == 'universal' else (abi,), None if abi == 'universal' else abi)
        print(f'{abi}: bibliotecas e licenças verificadas')
