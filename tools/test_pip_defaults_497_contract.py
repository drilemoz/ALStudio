#!/usr/bin/env python3
"""Check the global PiP flow, geometry, storage and existing layer preservation."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/alsistemas/alstudio"
read = lambda name: (src / name).read_text()
settings = read("PipDefaultsScreen.kt")
model = read("PipDefaults.kt")
store = read("PipDefaultsStore.kt")
main = read("MainActivity.kt")
insert = read("OverlayOperations.kt")
assert '"pip_defaults" -> PipDefaultsScreen(::back)' in main
assert 'onClick("pip_defaults")' in read("HomeScreens.kt")
assert '"pip_defaults"' in read("EditorNavigation.kt").split("private val projectRoutes")[0]
assert '"pip_defaults"' not in read("EditorNavigation.kt").split("private val projectRoutes")[1].split("private val mediaActions")[0]
assert '"general", "pip_defaults", "backup_settings"' in read("EditorNavigation.kt")
assert main.count("OverlayOperations.insert(") == 1 and "defaults = PipDefaultsStore(context).load()" in main
assert insert.index("previous?.copy(uri") < insert.index("val preset = defaults.normalized()")
assert "sizePercent.coerceIn(5, 100)" in model and "marginPercent.coerceIn(0, 10)" in model
assert "OverlayEditorLogic.quickPreset" in model and "preset.marginPercent / 100f" in model
assert "preset.position(assetAspect, canvasAspect)" in settings
assert "for (r in 0..2)" in settings and "for (c in 0..2)" in settings
assert "rememberSaveable" in settings and "store.save(preset)" in settings
assert "if (store.save(preset))" in settings and "Restaurar padrão" in settings
assert "Context.MODE_PRIVATE" in store and ".commit()" in store
for key in ("size_percent", "row", "column", "margin_percent"):
    assert f'read("{key}"' in store and f'putInt("{key}"' in store
assert (root / "app/src/androidTest/java/alsistemas/alstudio/PipDefaultsAndroidTest.kt").exists()
assert "customGlobalPresetFitsAllOrientationsAndPreservesReplacementGeometry" in (root / "app/src/test/java/alsistemas/alstudio/OverlayOperationsTest.kt").read_text()
print("OK: preferências persistentes, nove posições, tamanho e margem, importação e substituição")
