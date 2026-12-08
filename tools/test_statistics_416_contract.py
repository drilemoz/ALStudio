from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
ui=(p/'StatisticsHistoryDialog.kt').read_text()
screen=(p/'StatisticsScreen.kt').read_text()
assert 'it.brandId == brand.id && it.platform == platform && it.source == source' in ui
assert 'YouTubeHistoryRules.fresh' in ui and 'it.channelId == brand.profiles' in ui
assert 'if (source == "api")' in ui and 'sem cálculos derivados' in ui
assert 'StatisticsHistoryRules.compare(manual.map' in ui
assert 'StatisticsHistoryDialog(brand, brandRows, youtubeRows' in screen
assert screen.count('StatsActionRow("Histórico de estatísticas"') == 2
print('OK: histórico filtrado, fontes separadas, comparação independente e cache oficial')
