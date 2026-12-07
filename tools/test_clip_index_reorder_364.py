from pathlib import Path
root = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
edit = (root/'TimelineDirectEdit.kt').read_text()
sheet = (root/'LongTimelineClipSheet.kt').read_text()
editor = (root/'EditorScreen.kt').read_text()
assert 'return reorderToIndex(project, id, destination)' in edit
assert 'add(destination, removeAt(origin))' in edit
assert 'destination !in project.clips.indices' in edit
assert 'onMove(id, it - 1)' in sheet and 'target in 1..clips.size' in sheet
assert 'timelineCommit(TimelineDirectEdit.reorderToIndex(p,id,destination))' in editor
print('OK: movimento por índice, limites e histórico integrado')
