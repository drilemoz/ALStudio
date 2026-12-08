from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda name:(p/(name+'.kt')).read_text()
ui, store, guide, main, nav, home=map(read, ('StatisticsScreen','StatisticsStore','StatisticsApiGuide','MainActivity','EditorNavigation','HomeScreens'))
assert 'Triple("statistics",Icons.Default.Insights,"Canais")' in home
assert '"statistics" -> StatisticsScreen' in main and 'previous = "statistics"' in main
assert '"projects", "statistics" -> "home"' in nav and 'previous == "statistics"' in nav
assert 'enabled = false' in ui and 'expanded && points.size >= 2' in ui and 'statsNumber(value: Long?)' in ui
assert 'MODE_PRIVATE' in store and 'takeLast(60)' in store and '.commit()' in store
assert 'JSONObject.NULL' in store and 'getLong("recordedAt")' in store
assert 'aistudio.google.com/apikey' in guide and 'console.cloud.google.com/apis/library' in guide and 'developers.facebook.com' in guide and 'developers.tiktok.com' in guide
assert 'openGemini' in guide and 'Não envie senhas' in guide
print('OK: navegação, painel sem dados fictícios, registros privados e tutorial de APIs')
