from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (p / (n + '.kt')).read_text()
ui, rules, auth = map(read, ('YouTubeCommentsPanel','ChannelCommentRules','YouTubeAuthorizationCenter'))
assert 'autoPaging = false; job?.cancel()' in ui
assert 'error == null && enabled && !busy && autoPaging' in ui
assert 'autoPaging = true; fetch(true)' in ui
assert 'if (!more) autoPaging = true' in ui
assert 'titles, repliedHere)' in ui and 'c.id !in repliedHere' in rules
assert 'granted = granted - scopes.toSet()' in auth
assert auth.index('owner.verifyOwner(channel, access)') < auth.index('granted = granted + permissions')
assert 'granted = emptySet(); fail(' in auth
assert 'Verificado nesta sessão' in auth
print('OK: cancelamento, filtro de respostas confirmadas, estados OAuth verificados e isolamento')
