#!/usr/bin/env python3
"""Structural regression checks; actual URI grants and codecs require Android tests."""
from pathlib import Path
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(root / 'app/src/main/AndroidManifest.xml').getroot()
activity = next(a for a in manifest.findall('./application/activity') if a.get(ns+'name') == '.SharedMediaActivity')
assert activity.get(ns+'exported') == 'true'
f = activity.find('intent-filter')
assert {d.get(ns+'mimeType') for d in f.findall('data')} == {'audio/*', 'video/*'}
assert {a.get(ns+'name') for a in f.findall('action')} == {'android.intent.action.SEND', 'android.intent.action.SEND_MULTIPLE'}
assert {c.get(ns+'name') for c in f.findall('category')} == {'android.intent.category.DEFAULT'}
src = root / 'app/src/main/java/alsistemas/alstudio'
s = (src/'SharedMediaActivity.kt').read_text()
for token in ['checkUriPermission', 'Intent.FLAG_GRANT_READ_URI_PERMISSION', 'uri.scheme == "content"', 'MediaExtractor()', 'extractor.release()', 'if (item.video && item.audio)', 'if (item.audio)', 'if (item.video)', 'AudioClipEditorScreen(back, item.uri, item.video)', 'QuickToolMode.SPLIT_VIDEO, back, item.uri', 'QuickToolMode.EXTRACT_AUDIO, back, item.uri']:
    assert token in s, token
assert 'takePersistableUriPermission' not in s
assert 'useVideo(initialUri, persistDocumentAccess = false)' in (src/'QuickVideoToolsScreen.kt').read_text()
assert 'changeSource(initialUri, fromVideo = initialIsVideo)' in (src/'AudioClipEditorScreen.kt').read_text()
print('OK: filtros de compartilhamento, concessão de leitura, rotas e mídia inicial (estrutural)')
