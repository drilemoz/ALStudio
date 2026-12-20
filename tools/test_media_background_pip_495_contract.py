#!/usr/bin/env python3
"""Contrato estático; execução do serviço e Media3 deve ser verificada no Android."""
from pathlib import Path
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/alsistemas/alstudio"
read = lambda name: (src / name).read_text()
ns = "{http://schemas.android.com/apk/res/android}"
manifest = ET.parse(root / "app/src/main/AndroidManifest.xml").getroot()
permissions = {item.get(ns + "name") for item in manifest.findall("uses-permission")}
assert {"android.permission.FOREGROUND_SERVICE", "android.permission.FOREGROUND_SERVICE_MEDIA_PROCESSING",
        "android.permission.FOREGROUND_SERVICE_DATA_SYNC", "android.permission.WAKE_LOCK"} <= permissions
service = next(s for s in manifest.find("application").findall("service")
               if s.get(ns+"name") == ".MediaProcessingService")
assert service.get(ns + "exported") == "false"
assert service.get(ns + "foregroundServiceType") == "dataSync|mediaProcessing"
code = read("MediaProcessingService.kt")
assert "FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING" in code and "Build.VERSION.SDK_INT >= 35" in code
assert "FOREGROUND_SERVICE_TYPE_DATA_SYNC" in code and "START_NOT_STICKY" in code
assert "onTimeout(startId: Int, fgsType: Int)" in code
assert "PARTIAL_WAKE_LOCK" in code and "releaseLock()" in code
assert code.index("startForeground(NOTIFICATION") < code.index("tasks.keys.toList().forEach { runReady(it) }")
assert "tasks.remove(id)" in code and "tasks.clear()" in code
assert "setProgress(100, progress ?: 0, progress == null)" in code
assert "moveTaskToBack(true)" in read("BackgroundMediaControls.kt")
assert "POST_NOTIFICATIONS" in read("BackgroundMediaControls.kt")
for motor in ["ExportTaskViewModel.kt", "AudioExtractionEngine.kt", "AudioClipExportEngine.kt", "QuickVideoSplitEngine.kt"]:
    content = read(motor)
    assert "MediaProcessingService.begin(" in content
    assert "background?.whenReady" in content and "background?.finish(" in content
for ui in ["QuickAudioSessionScreen.kt", "QuickSplitSessionScreen.kt", "AudioClipEditorScreen.kt",
           "ExportScreen.kt", "AudioScreen.kt"]:
    assert "BackgroundMediaButton(" in read(ui)
assert "keepInBackground = true" in read("QuickVideoToolsScreen.kt")
assert "keepInBackground = true" in read("AudioScreen.kt")
assert "keepInBackground: Boolean = false" in read("AudioExtractionEngine.kt")
assert "MediaProcessingService.begin" not in read("ExportEngine.kt")  # previews and samples
assert "DEFAULT_PIP_SCALE = 0.20f" in read("OverlayEditorLogic.kt")
assert "DEFAULT_PIP_MARGIN = 0.01f" in read("OverlayEditorLogic.kt")
assert "defaults: PipDefaults = PipDefaults()" in read("OverlayOperations.kt")
assert "preset.position(overlayAspect, canvasAspect)" in read("OverlayOperations.kt")
assert "val row: Int = 0" in read("PipDefaults.kt") and "val column: Int = 2" in read("PipDefaults.kt")
assert 'j.optDouble("scale", 0.36)' in read("ProjectStore.kt")  # legacy fallback retained
assert "listOf(0, 1, 2, 4, 6, 10)" in read("PipPrecisionControls.kt")
print("OK: serviço de mídia, promoção antes do motor, ciclo de vida, PiP novo e compatibilidade de projetos")
