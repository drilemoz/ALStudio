from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
r,c,d,q,u,s,h=map(read,('ChannelScheduleRules','YouTubeVideoUploadClient','YouTubeUploadAuthorizationDialog','ChannelPublicationQueue','ChannelPublicationQueueDialog','StatisticsScreen','ExportChannelPublicationDialog'))
assert 'visibility == "private"' in r and 'MIN_LEAD_SECONDS = 3600L' in r and 'offsets.size == 1' in r
assert 'if (it) visibility = "private"' in d and 'ChannelScheduleRules.parse(scheduleText, zone)' in d
assert 'status.put("publishAt", it)' in c and c.index('owner.verifyOwner(channel, token)') < c.index('require(ChannelScheduleRules.valid(draft.publishAt, draft.visibility))') < c.index('val start = connection(')
assert 'ChannelScheduleRules.confirmed(draft.publishAt' in c and 'Agendamento não confirmado' in d
assert d.index('queue.begin(account, channel, id, draft, fileName)') < d.index('client.upload(') < d.index('queue.accepted(account, channel, id)')
assert 'state == "pending"' in q and 'state = "uncertain"' in q and 'state = "accepted"' in q and '.commit()' in q and 'rows.size < 30' in q
assert '"$account:$channel"' in q and 'YouTubeVideoRules.validChannel(channel)' in q
assert not any(x in q for x in ('accessToken','sessionUrl','ContentResolver','Uri.parse','client.upload','AuthorizationRequest'))
assert 'if (row.state == "pending")' in u and 'Não cancela nem altera' in u
assert 'ChannelPublicationQueueDialog(brandId, publicationChannel' in s and 'queueAccount = selected.accountId' in h
assert 'Confirmar e enviar ao YouTube' in d and d.count('client.upload(')==1
print('OK: fila isolada, confirmação, estado conservador, agendamento privado e data futura')
