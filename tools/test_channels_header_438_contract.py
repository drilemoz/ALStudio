from pathlib import Path
root = Path(__file__).resolve().parents[1]
s = (root/'app/src/main/java/alsistemas/alstudio/StatisticsScreen.kt').read_text()
header = s.split('Text("Canais",', 1)[1].split('key(brandId, chartPlatform, channelTab)', 1)[0]
assert 'TabRow(selectedTabIndex = channelTabs.indexOf(channelTab).coerceAtLeast(0))' in header
assert 'Tab(selected = channelTab == tab, onClick = { channelTab = tab })' in header
assert 'listOf("Visão geral", "Vídeos", "Comentários", "Analytics")' in header
assert 'FilterChip' not in header and 'horizontalScroll' not in header
assert header.count('Row(Modifier.fillMaxWidth().padding(') == 1  # first row begins before split
assert 'Totais: ${statsDate(it)}' in header and 'Registro local:' in header
for action in ['manualSyncRequest++', 'platformMenu = true', 'channelsSettings = true', 'publicationOpen = true', 'facebookPublicationOpen = true', 'syncNotice?.let']:
    assert action in header, action
print('OK: cabeçalho compacto, abas, identificação dos totais e ações preservadas')
