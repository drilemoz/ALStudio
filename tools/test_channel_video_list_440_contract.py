from pathlib import Path
root = Path(__file__).resolve().parents[1]
p = root / 'app/src/main/java/alsistemas/alstudio'
ui = (p/'YouTubeVideosDialog.kt').read_text()
rules = (p/'ChannelVideoListRules.kt').read_text()
for token in ['BasicTextField(query', 'Icons.Default.Sort', 'Icons.Default.FilterList', 'Icons.Default.HelpOutline', 'if (showHelp) AlertDialog', 'items(visible, key = { it.id })', 'LaunchedEffect(query, sort, filter, latest?.time)', 'ChannelVideoListRules.compactTitle(video)', 'ChannelVideoListRules.compactCount(value)', 'Coleta de vídeos:', 'Lista parcial:', 'Confirmar e salvar coleta', 'ChannelThumbnail(video', 'contentDescription = "$label: ${statsNumber(value)}"']:
    assert token in ui, token
for token in ['VideoPageControls', 'pageVideos', 'var thumbnails by remember', 'video.description, maxLines']:
    assert token not in ui, token
assert ui.count('VideoMetric(Icons.Default.') == 3
assert 'normalized(v.title).contains(q)' in rules and 'normalized(v.description).contains(q)' in rules
assert 'val n = kotlin.math.floor' in rules and 'if (value == null) return "—"' in rules
assert ui.index('if (showHelp) AlertDialog') < ui.index('YouTube Data API • vídeos públicos')
print('OK: compactação, filtros, ajuda, lista lazy, métricas e coleta preservada')
