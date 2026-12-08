from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
r,c,d,panel=map(read,('ChannelCommentActionRules','YouTubeCommentActionsClient','YouTubeCommentActionsDialog','YouTubeCommentsPanel'))
assert 'key(selected.id)' in panel and 'YouTubeCommentActionsDialog(channelId, selected, enabled && !busy' in panel
assert 'rememberUpdatedState(enabled)' in d and 'DisposableEffect(Unit)' in d and 'token = null' in d
assert 'YouTubeAuthorizationCenter.request(activity, YouTubeAuthorizationCenter.comments' in d and 'result.grantedScopes' in d
assert 'LaunchedEffect(channel, enabled)' in d and 'launcher.launch' not in d
assert 'client.verifyOwner(channel, access)' in d and c.count('verifyTarget(channel, token, id)') == 2
assert 'verifyOwner(channel, token)' in c and 'ChannelCommentActionRules.target' in c
assert '"mine" to "true"' in r and 'ids == listOf(channel)' in r and 'parent.isEmpty()' in r
assert '"parentId" to id' in r and 's.optString("parentId") != id' in c and 's.optString("channelId") != channel' in c
assert 'page.next !in seen' in d and 'pages >= 5' in d and 'distinctBy { it.id }' in d
assert d.count('execute(action)') == 1 and 'confirmButton = { TextButton(onClick = { execute(action) }' in d
assert 'attempted = true' in d and 'busy || attempted || !active || !allowed' in d
assert '"parentId", id' in c and '"textOriginal", text' in c
assert '"banAuthor" to "false"' in r and '"moderationStatus" to "rejected"' in r
assert 'instanceFollowRedirects = false' in c and 'setFixedLengthStreamingMode' in c
assert 'ensureActive()' in c and 'Authorization", "Bearer $token"' in c
assert 'replies = null' in panel and 'rows.filterNot' in panel
assert all(t not in r+c+d for t in ('SharedPreferences','AtomicFile','GeminiCredentialStore','ClientSecret','client_secret','"DELETE"','/upload/'))
print('OK: autorização centralizada, escopo proprietário, alvo, confirmação, resposta e rejeição individual, sem publicação de vídeo')
