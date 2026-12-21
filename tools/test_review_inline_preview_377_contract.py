from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/alsistemas/alstudio"
s = (src / "AutoSubtitlePanel.kt").read_text()
review = s.split("internal fun AutoSubtitleReviewList", 1)[1].split("internal fun AutoSubtitleCueReview", 1)[0]
player = (src / "SubtitleReviewPlayer.kt").read_text()
assert 'var previewCueId' in review
assert review.index('SubtitleReviewPlayer(project, previewCue') < review.index('LazyColumn(')
assert review.count('SubtitleReviewPlayer(') == 1
assert 'AutoSubtitlePlayback(' not in review
assert 'prepareSubtitleSpeechSource(context, project, track, range)' in player
assert 'engine.release()' in player
assert 'playAt in cue.startMs until cue.endMs' in player
assert 'engine.release()' in s
assert 'playAt >= cue.startMs && playAt < cue.endMs' in s
print('OK: prévia única fixa na revisão, fonte recortada, legenda no tempo e liberação do player')
