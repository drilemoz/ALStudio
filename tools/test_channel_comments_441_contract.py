from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(p/(n+'.kt')).read_text()
u,r,c,cache=map(read,('YouTubeCommentsPanel','ChannelCommentRules','YouTubeCommentsClient','ChannelThumbnail'))
for token in ['BasicTextField(query','Icons.Default.Sort','Icons.Default.FilterList','if (help) AlertDialog','CommentAuthorAvatar(c)','ChannelThumbnail(videosById[c.videoId]','ChannelVideoListRules::compactTitle','Text("Responder", maxLines = 1)','Text("Ver comentários", maxLines = 1)','repliedHere = repliedHere + selected.id','Respondido nesta sessão','LaunchedEffect(next, videoId)','query.isBlank() && !noReplies','error == null && enabled && !busy','job?.cancel()']:
    assert token in u, token
assert 'authorProfileImageUrl' in r and 'YouTubeApiRules.avatar(string("authorProfileImageUrl"))' in c
assert 'ChannelThumbnailCache.avatar(comment.avatar)' in u and 'YouTubeApiRules.avatar(raw.orEmpty())' in cache
assert 'Semaphore(3)' in cache and 'LruCache<String, Entry>' in cache
assert 'ChannelCommentRules.MAX_PAGES' in u and 'replies = null' in u
print('OK: comentários compactos, avatares validados, ações, paginação limitada e estado de resposta')
