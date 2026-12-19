#!/usr/bin/env python3
"""Contrato de fonte: risadas reutilizáveis e alinhadas ao final; testes Kotlin no CI Android."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/alsistemas/alstudio"
policy = (src / "EndingLaughPolicy.kt").read_text()
library = (src / "EndingLaughLibrary.kt").read_text()
dialog = (src / "EndingLaughDialog.kt").read_text()
screen = (src / "AudioScreen.kt").read_text()
assert "Window(projectMs - length, length)" in policy
assert "minOf(projectMs, sourceMs)" in policy
assert "project.copy(audioTracks = project.audioTracks + track)" in policy
assert "sourceStartMs = 0L" in policy
assert 'LIBRARY_ID = "laugh_library_v1"' in library
assert "ProjectMediaCopies.copy(context, source, LIBRARY_ID, ProjectMediaCopies.Kind.AUDIO)" in library
assert 'mimes.none { it.startsWith("video/") }' in library
assert "verifiedMediaDuration(context, uri)" in library
assert ".commit()" in library
assert 'picker.launch(arrayOf("audio/*"))' in dialog
assert "EndingLaughLibrary.checkDuration" in dialog and "EndingLaughPolicy.attach" in dialog
assert "latestSave(next)" in dialog and "player.release()" in dialog
assert "EndingLaughDialog(p," in screen and "onSave = onSaveAndReturn" in screen
assert "Risadas no final" in screen
print("OK: contrato de biblioteca de risadas, alinhamento ao final e salvamento pelo editor.")
