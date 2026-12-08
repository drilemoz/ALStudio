from pathlib import Path
r = Path(__file__).resolve().parents[1]
p = r/'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p/(n+'.kt')).read_text()
main, editor, header, timeline, sheet, rename, voice, colors, manager = map(read, ('MainActivity','EditorScreen','EditorTimelineHeader','UnifiedEditorTimeline','LongTimelineClipSheet','ClipTitlePolicy','VoiceIaScreen','SubtitleSpeakerPolicy','SubtitleSpeakersUi'))
assert '.safeDrawingPadding().then(tapMonitor)' in main
assert 'onOpenClips' in header and 'clipCount = project.clips.size' in timeline
assert 'Clipe anterior' in editor and 'Próximo clipe' in editor and 'clipNavigationRequest' in timeline
assert 'ClipTitleDialog' in sheet and 'ClipTitleDialog' in editor
assert 'it.copy(title = name)' in rename and 'it.uri' not in rename and 'File(' not in rename
assert '::commitWithUndo' in editor and 'onRename = onRenameClip' in timeline
assert 'COLORS.chunked(4)' in manager and 'nextColor(project)' in colors
assert 'val tint = speakers.firstOrNull { it.id == cue.speakerId }' in voice
print('OK: áreas seguras, navegação compacta, paleta e renomeação não destrutiva')
