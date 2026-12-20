from pathlib import Path
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main/java/alsistemas/alstudio'
def read(name): return (src/(name+'.kt')).read_text()
tile,home,main,panel,screen=map(read,('CompactIconTile','HomeProjectDialogs','MainActivity','AutoSubtitlePanel','AutoSubtitleScreen'))
assert 'heightIn(min = 64.dp)' in tile and 'Role.Checkbox' in tile and 'Role.RadioButton' in tile
assert 'enabled = enabled' in tile and 'colors.primaryContainer' in tile
assert 'EndingChoice("Vídeo final"' in home and 'EndingChoice("Risadas"' in home
assert 'Não configurado' in home and 'onConfigureEnding' in home
assert 'endingSetupOrigin = screen; screen = "ending_defaults"' in main
assert 'pendingNewProjectName && endingSetupOrigin == null' in main
assert 'screen = origin; endingSetupOrigin = null; return' in main
assert 'useEndingVideo = useEndingVideo && ending.video.isNotBlank()' in main
assert 'useEndingLaugh = useEndingLaugh && ending.laugh != null' in main
assert 'selected = !custom, exclusive = true' in panel and 'selected = custom, exclusive = true' in panel
assert 'selected = detectSpeakers' in screen and 'detectSpeakers = !detectSpeakers' in screen
assert 'selected = autoTranslate' in screen and 'autoTranslate = !autoTranslate' in screen
assert 'enabled = autoTranslate' in screen
assert 'runTranslation(null)' in screen and 'runTranslation(destination)' in screen
assert 'expandedCueId == cue.id' in panel and 'expandedCueId = cue.id' in panel
assert 'enabled = canSplit' in panel and 'enabled = canMerge' in panel
assert 'cue.speakerId == next.speakerId && cue.endMs <= next.startMs' in panel
assert 'AutoSubtitleRoute.REVIEW -> Button(onClick = ::apply' in screen
assert 'previewCue?.id == cue.id' in panel and 'onSplit(cue, boundary)' in panel
assert 'Opções da legenda' not in panel
print('OK: seleções acessíveis, retorno do encerramento, catálogo de idiomas e ações diretas condicionadas')
