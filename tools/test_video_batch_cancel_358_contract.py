from pathlib import Path
root = Path(__file__).resolve().parents[1]
s = (root / "app/src/main/java/alsistemas/alstudio/MediaImportOperations.kt").read_text()
assert s.count("currentCoroutineContext().ensureActive()") >= 3
assert "if (duration > 0L) runCatching { mediaName" in s
assert "ProjectMediaCopies.copy(context, uri, projectId, ProjectMediaCopies.Kind.VIDEO)" in s
print("OK: pontos de cancelamento e leitura de nome condicionada")
