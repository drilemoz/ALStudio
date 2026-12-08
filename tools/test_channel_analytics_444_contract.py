from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
u = (p / 'YouTubeAnalyticsDialog.kt').read_text()
c = (p / 'YouTubeAnalyticsClient.kt').read_text()
r = (p / 'AnalyticsReportRules.kt').read_text()
assert 'DEFAULT_DAYS = 90' in r and 'AnalyticsReportRules.preset(AnalyticsReportRules.DEFAULT_DAYS' in u
assert 'Icons.Default.DateRange' in u and 'DatePickerDialog(' in u and 'AnalyticsCustomRangeDialog' in u
assert 'in 0..89' in r and 'end <= lastDay' in r
assert c.count('require(AnalyticsReportRules.validRange(start, end, lastCompletedDay()))') == 2
assert 'selected.start, selected.end' in u and 'LaunchedEffect(channelId, kind, period, enabled)' in u
assert 'collectedAt = System.currentTimeMillis()' in u and 'Último dia disponível (canal)' in u and 'Cobertura diária não confirmada' in u
assert 'coverage = report' in u and 'catch (_: Exception) { coverage = null }' in u
assert 'AnalyticsReportRules.balance(row.gained, row.lost)' in u and 'AnalyticsReportRules.hours(row.minutes)' in u
assert 'if (maxWidth >= 300.dp) 3 else 2' in u
assert '"Consultar novamente"' not in u and 'Icons.Default.Refresh' in u and 'StatsCompactDialog("Sobre Analytics"' in u
assert 'owner.verifyOwner(channelId, token)' in u and 'YouTubeAuthorizationCenter.request' in u
print('OK: calendário, 90 dias, cobertura separada, métricas compactas e autorização preservada')
