from pathlib import Path
import xml.etree.ElementTree as ET
r=Path(__file__).resolve().parents[1]
d=r/'app/src/main/java/alsistemas/alstudio/music'
panel=(d/'RemoteMusicPanel.kt').read_text()
activity=(d/'MusicActivity.kt').read_text()
qr=(d/'RemoteMusicQr.kt').read_text()
scanner=(d/'RemoteMusicQrScanner.kt').read_text()
assert 'RemoteMusicPanel(remoteDialogOpen)' in activity
assert activity.count('remoteDialogOpen=true')==2
assert 'screen="Controle remoto"' not in activity
assert 'AlertDialog(' in panel and 'heightIn(max = maxHeight)' in panel
assert 'SecureFlagPolicy.SecureOn' in panel
assert 'RemoteMusicQr.encode(code)' in panel
assert 'RemoteMusicQrScanner(' in panel
assert 'RemoteMusicProtocol.request(pairing, command)' in panel
assert 'LaunchedEffect(visible, connected)' in panel and 'if (!visible) return@LaunchedEffect' in panel
assert 'PlaybackService.disableRemote()' in panel and 'PlaybackService.enableRemote()' in panel
assert 'permission.launch(Manifest.permission.CAMERA)' in panel and 'if (!visible) return' in panel
assert 'RemoteMusicProtocol.parse(code)' in qr and 'BarcodeFormat.QR_CODE' in qr
assert 'QrCode' not in (d/'RemoteMusicProtocol.kt').read_text()
for token in ('androidx.camera.core.Preview','STRATEGY_KEEP_ONLY_LATEST','bindToLifecycle','image.close()','boundAnalysis?.clearAnalyzer()','provider?.unbind(*active)','decoder.shutdown()'):
    assert token in scanner, token
assert 'RemoteMusicQr.pairingOrNull(code)' in scanner
manifest=ET.parse(r/'app/src/main/AndroidManifest.xml').getroot()
ns='{http://schemas.android.com/apk/res/android}'
assert any(x.get(ns+'name')=='android.permission.CAMERA' for x in manifest.findall('uses-permission'))
assert any(x.get(ns+'name')=='android.hardware.camera' and x.get(ns+'required')=='false' for x in manifest.findall('uses-feature'))
gradle=(r/'app/build.gradle.kts').read_text()
assert 'com.google.zxing:core:3.5.3' in gradle and 'androidx.camera:camera-camera2:1.4.2' in gradle
print('OK: popup QR, câmera vinculada ao ciclo de vida, conexão ALM1 preservada e fallback manual')
