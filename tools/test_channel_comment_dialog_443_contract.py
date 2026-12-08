from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
d=(p/'YouTubeCommentActionsDialog.kt').read_text()
panel=(p/'YouTubeCommentsPanel.kt').read_text()
assert 'CommentAuthorAvatar(comment)' in d and 'ChannelThumbnail(video,' in d
assert 'video = videosById[selected.videoId]' in panel
assert 'var reading by remember' in d and 'var readError by remember' in d
assert 'if (pages == 0 && !reading) load(false)' in d
read=d.split('fun load(more: Boolean)')[1].split('LaunchedEffect(channel, enabled)')[0]
assert 'client.replies(key, channel, comment.id, cursor)' in read and 'token' not in read
assert 'if (!active || !allowed) return@launch' in read and 'page.next !in seen' in read
assert 'if (action == "reply") load(false) else onDismiss()' in d
assert 'YouTubePermissionsDialog(' not in d and 'Canais → Configurações → Permissões do YouTube' in d
row=d.split('Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp))')[1].split('if (token == null')[0]
assert 'confirm = "reject"' in row and 'confirm = "reply"' in row and row.count('Modifier.weight(1f)')==2
assert d.count('execute(action)')==1 and 'attempted = true' in d and 'token != null && !attempted' in d
print('OK: leitura automática independente, contexto do vídeo, ações lado a lado, confirmação, atualização após envio')
