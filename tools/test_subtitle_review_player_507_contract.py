from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (src / (n + '.kt')).read_text()
panel, player, screen, policy = map(read, ('AutoSubtitlePanel', 'SubtitleReviewPlayer', 'AutoSubtitleScreen', 'SubtitleReviewPlaybackPolicy'))
assert panel.count('SubtitleReviewPlayer(') == 1
assert 'LazyColumn(Modifier.fillMaxWidth().weight(1f)' in panel
assert 'listState.scrollToItem(index + 1)' in panel
assert 'ReviewPlayerAction("Editar"' in panel and 'enabled = canMerge' in panel and 'enabled = canSplit' in panel
assert 'originalResults = translationOriginal' in screen and 'narration = sources.firstOrNull' in screen
assert player.count('diagnosticPlayer(context)') == 1
assert 'engine.seekTo(0, 0L)' in player and 'seekProjectPosition(engine, media.project.clips, ms)' in player
assert 'Player.REPEAT_MODE_ALL' in player and 'PlaybackParameters(speed, 1f)' in player
assert 'onPrevious?.invoke()' in player and 'onNext?.invoke()' in player
assert 'DialogProperties(usePlatformDefaultWidth = false)' in player
assert 'onRelease = { it.player = null }' in player and 'engine.release()' in player
assert 'Lifecycle.Event.ON_PAUSE' in player and 'Lifecycle.Event.ON_STOP' in player
assert 'ReviewCaptionMode.HIDDEN' in player and 'ReviewCaptionMode.BOTH' in player
assert 'if (translated && original == null)' in player
assert 'it.id == cue.id && it.startMs == cue.startMs && it.endMs == cue.endMs' in policy
assert '1_000L else 0L' in policy and 'durationMs - cue.endMs' in policy
assert 'GeminiSubtitleClient(' not in player and 'translateTranscript(' not in player
assert (root / 'app/src/test/java/alsistemas/alstudio/SubtitleReviewPlaybackPolicyTest.kt').exists()
assert (root / 'app/src/androidTest/java/alsistemas/alstudio/SubtitleReviewPlayerAndroidTest.kt').exists()
print('OK: controles locais, loop, velocidade, contexto, prévia ampliada e emparelhamento exato')
