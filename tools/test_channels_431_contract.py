from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
r=(p/'ChannelVideoUploadRules.kt').read_text(); c=(p/'YouTubeVideoUploadClient.kt').read_text(); d=(p/'YouTubeUploadAuthorizationDialog.kt').read_text()
assert c.index('owner.verifyOwner(channel, token)') < c.index('val start = connection(')
assert 'instanceFollowRedirects = false' in c and 'takeIf(ChannelVideoUploadRules::validSession)' in c
assert 'setFixedLengthStreamingMode(size)' in c and 'ByteArray(256 * 1024)' in c and 'ctx.ensureActive()' in c
assert all(x in c for x in ('selfDeclaredMadeForKids','containsSyntheticMedia','privacyStatus','optString("channelId") == channel'))
assert 'attempted = true' in d and '!reviewing || !draft.valid()' in d and 'Button(onClick = { executeUpload() }' in d
assert d.count('client.upload(')==1 and d.count('executeUpload()')==2
assert 'token = null; verified = false' in d and 'uploadJob?.cancel()' in d
assert 'visibility by remember { mutableStateOf(queuedDraft?.draft?.visibility ?: "private") }' in d
assert 'kids != null && synthetic != null' in r and 'size <= 5000' in r
assert all(x not in c+d+r for x in ('SharedPreferences','rememberSaveable','client_secret','LaunchedEffect','GeminiCredentialStore'))
print('OK: upload confirmado, proprietário, metadados, sessão HTTPS restrita, streaming e cancelamento')
