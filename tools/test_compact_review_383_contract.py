from pathlib import Path
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main/java/alsistemas/alstudio'
read=lambda name:(src/name).read_text()
pip=read('PipScreen.kt')
main, sheet=pip.split('    if (panelVisible && pip != null)',1)
assert 'var activePanel' in main and 'val panelVisible = activePanel != null' in main
assert 'activePanel = section' in main and 'activePanel = null' in main
assert 'when (section)' in sheet and 'LayerOptionRow(' not in sheet and 'tools.forEach' not in sheet
for section in ('position','size','duration','opacity','sound'):
    assert f'"{section}" ->' in sheet
assert sheet.index('Text("$title • PiP') < sheet.index('.verticalScroll(rememberScrollState())') < sheet.index('                Button(onClick = ::closePanel')
assert 'Column(Modifier.weight(1f, fill = false).fillMaxWidth()' in sheet
assert 'onDismissRequest = ::closePanel' in sheet and 'key(section, pip.id)' in sheet
assert 'modifier.heightIn(min = 58.dp)' in read('LayersTabs.kt')
review=read('AutoSubtitlePanel.kt').split('itemsIndexed(results, key = { _, cue -> cue.id })',1)[1].split('internal fun AutoSubtitleCueReview',1)[0]
assert 'Modifier.weight(1f).clickable' in review and 'Icons.Default.PlayArrow' in review
assert 'DropdownMenu(expanded = menuOpen' in review and 'onEdit(cue)' in review
assert 'if (canSplit) DropdownMenuItem' in review and 'onSplit(cue' in read('AutoSubtitlePanel.kt')
assert 'if (canMerge) DropdownMenuItem' in review and 'cue.speakerId == next.speakerId' in review
assert 'onMerge(cue)' in review and 'previewCue?.id == cue.id' in review
assert 'TextButton(' not in review
screen=read('AutoSubtitleScreen.kt')
assert 'Box(Modifier.weight(1f, fill = page == AutoSubtitleRoute.REVIEW).fillMaxWidth())' in screen
assert screen.index('AutoSubtitleRoute.REVIEW -> AutoSubtitleReviewList') < screen.index('AutoSubtitleRoute.REVIEW -> Button(onClick = ::apply')
print('OK: janelas independentes, rodapé fora da rolagem, ações de legenda compactas e condições preservadas')
