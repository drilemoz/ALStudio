from pathlib import Path
code = (Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio/music/MusicActivity.kt').read_text()
home = code.split('HomeOverview(',1)[1].split('"Estatísticas" ->',1)[0]
assert home.count('HomeAction(') == 6
assert '"Início"->8.dp' in code
cards = code.split('private fun HomeOverview(',1)[1].split('private fun HomeAction(',1)[0]
for row, count in [(home,2),(cards,3)]:
    assert 'height(IntrinsicSize.Min)' in row
    assert row.count('weight(1f).fillMaxHeight()') == count
assert 'maxLines=' not in cards
for size in (72,88,108):
    assert f'heightIn(min={size}.dp)' in code
assert 'maxLines=if (home) Int.MAX_VALUE else 2' in code
print('OK: altura mínima, alinhamento e quebra de texto nos cards de Músicas')
