from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
h=(p/'HomeScreens.kt').read_text(); m=(p/'MainActivity.kt').read_text(); s=(p/'ProjectStore.kt').read_text(); g=(p/'MediaBrowser.kt').read_text(); e=(p/'ExportScreen.kt').read_text()
assert '"Nova compilação"' in h and 'HomeTool("compilation", "Nova compilação", Icons.Default.MovieCreation, onCompilation)' in h
assert 'newCompilation = false; newProjectName' in m and 'newCompilation = true; newProjectName' in m
assert 'VideoProject(compilation = newCompilation)' in m
assert 'compilation = mediaAction == "new" && newCompilation' in m
assert 'val compilation: Boolean = false' in s and '.put("compilation", compilation)' in s and 'j.optBoolean("compilation", false)' in s
assert 'if (compilation) ExportDestination.HORIZONTAL.name else ExportDestination.ORIGINAL.name' in (p/'PreviewOutputMode.kt').read_text()
assert 'if (compilation) VerticalFrameMode.BLUR.name else VerticalFrameMode.FIT.name' in (p/'PreviewOutputMode.kt').read_text()
assert 'selected.add(i - 1, id)' in g and 'selected.add(i + 1, id)' in g
assert '.sortedBy { selected.indexOf(it.uri.toString()) }' in g and 'compilationDuration(selectedMs)' in g
print('OK: modo compilação, ordem, duração, persistência e defaults de exportação')
