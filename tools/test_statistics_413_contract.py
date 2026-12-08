from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
ui, screen, yt, fb, profiles=map(read,('StatisticsCompactUi','StatisticsScreen','StatisticsApiSettings','FacebookStatisticsDialog','StatisticsProfileDialogs'))
assert 'usePlatformDefaultWidth = false' in ui and 'fillMaxWidth(.94f)' in ui
assert 'horizontal = 12.dp' in ui and 'verticalScroll(rememberScrollState())' in ui
assert 'Icons.Default.ContentPaste' in ui and 'Icons.Default.ContentCopy' in ui and 'Icons.Default.VisibilityOff' in ui
assert 'rememberSaveable' not in ui and 'PasswordVisualTransformation()' in ui
assert 'primaryClip' in ui and 'setPrimaryClip' in ui and 'showHelp' in ui
assert 'StatisticsConnectionsDialog(' in screen and 'platformSettings' in screen and 'platformDetails' in screen
assert 'updateChooser' in screen and 'Registros manuais (separados da API)' in screen
assert 'Configurar APIs oficiais' not in screen and 'StatsActionRow("Vídeos do YouTube"' in screen
assert 'StatsCopyValue("Pacote Android"' in yt and 'StatsCopyValue("SHA-1"' in yt
assert yt.count('modifier = Modifier.weight(1f)') >= 4 and fb.count('modifier = Modifier.weight(1f)') >= 4
assert 'StatsHelpFooter' in yt and 'StatsHelpFooter' in fb
assert 'secret = true' in yt and 'secret = true' in fb
assert 'profile.php?id=${url.trim()}' in profiles and 'expectedPageId == pageId.trim()' in fb
assert 'tested != null && token.isNotBlank()' in fb and 'store.save(value)' in fb
print('OK: central compacta, ações por plataforma, clipboard explícito, tutoriais e vínculo por ID')
