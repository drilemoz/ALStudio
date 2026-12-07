#!/usr/bin/env python3
from pathlib import Path
r=Path(__file__).resolve().parents[1]
b=r/'app/src/main/java/alsistemas/alstudio'
s=(b/'ExportOrphanCleanup.kt').read_text()
e=(b/'ExportEngine.kt').read_text()
assert 'init { ExportOrphanCleanup.oncePerProcess(context.cacheDir) }' in e
assert '@Synchronized' in s and 'if (initialized) return' in s
assert 'video.matches(child.name)' in s and 'frames.matches(child.name)' in s
assert 'canonicalFile' in s and 'deleteRecursively' not in s
assert 'android:process=' not in (r/'app/src/main/AndroidManifest.xml').read_text()
print('OK: limpeza limitada a temporários de exportação, uma vez por processo')
