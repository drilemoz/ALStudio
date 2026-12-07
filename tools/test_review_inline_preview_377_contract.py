from pathlib import Path
s = (Path(__file__).resolve().parents[1] / "app/src/main/java/alsistemas/alstudio/AutoSubtitlePanel.kt").read_text()
review = s.split("internal fun AutoSubtitleReviewList", 1)[1].split("internal fun AutoSubtitleCueReview", 1)[0]
assert 'var previewCueId' in review
assert 'if (previewCue?.id == cue.id)' in review
assert 'AutoSubtitlePlayback(project, cue, cue.text,' in review
assert 'SubtitleSpeechRange(cue.startMs, cue.endMs), null, true)' in review
assert 'engine.release()' in s
assert 'playAt >= cue.startMs && playAt < cue.endMs' in s
print('OK: prévia individual na revisão e liberação do player')
