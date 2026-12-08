#!/usr/bin/env python3
"""No social SDK/routes/clients, without regressions in editing and local sharing."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
app = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda f: (app / (f + '.kt')).read_text(encoding='utf-8')
prod = '\n'.join(p.read_text(encoding='utf-8') for p in app.glob('*.kt') if p.name != 'AppReleaseNotes.kt')
manifest = (root / 'app/src/main/AndroidManifest.xml').read_text(encoding='utf-8')
gradle = (root / 'app/build.gradle.kts').read_text(encoding='utf-8')
ci = (root / '.github/workflows/android-apk.yml').read_text(encoding='utf-8')
for token in ('SocialDashboardScreen', 'SocialStore', 'onSocialPublish', '"social_publish"',
              '"social_accounts"', 'CloudUpload',
              'video/publish', 'video/init'):
    assert token not in prod, token
# Version 408+ explicitly reintroduced read-only statistics, not publication.
allowed = {'YouTubeChapters.kt', 'YouTubeApiClient.kt', 'YouTubeApiRules.kt',
    'YouTubeCredentialStore.kt', 'YouTubeHistoryRules.kt', 'YouTubeMetrics.kt',
    'YouTubeMetricsDialog.kt', 'YouTubeMetricsStore.kt', 'YouTubeVideoRules.kt',
    'YouTubeVideos.kt', 'YouTubeVideosDialog.kt', 'YouTubeVideosStore.kt',
    'YouTubeAnalyticsClient.kt', 'YouTubeAnalyticsDialog.kt', 'YouTubeVideoDetail.kt',
    'YouTubeCommentsClient.kt', 'YouTubeCommentsPanel.kt', 'YouTubeCommentActionsClient.kt', 'YouTubeCommentActionsDialog.kt', 'YouTubeUploadAuthorizationDialog.kt', 'YouTubeVideoUploadClient.kt', 'YouTubeAuthorizationCenter.kt'}
assert all(p.name in allowed for p in app.glob('YouTube*.kt'))
assert not any(app.glob('Social*.kt'))
for p in app.glob('*.kt'):
    if p.name != 'TikTokDisplayClient.kt':
        assert 'open.tiktokapis.com' not in p.read_text(), p.name
    if p.name not in {'FacebookGraphClient.kt', 'FacebookReelUploadClient.kt'}:
        assert 'graph.facebook.com' not in p.read_text(), p.name
tiktok = read('TikTokDisplayClient')
assert tiktok.count('https://open.tiktokapis.com/') == 2
assert '/v2/user/info/?fields=' in tiktok and '/v2/video/list/?fields=' in tiktok
assert 'URL(if (list) VIDEOS else USER)' in tiktok and 'requestMethod = if (list) "POST" else "GET"' in tiktok
assert 'instanceFollowRedirects = false' in tiktok
assert 'requestMethod = "GET"' in read('FacebookGraphClient')
for p in app.glob('*.kt'):
    if p.name not in {'FacebookReelUploadClient.kt', 'FacebookReelRules.kt'}:
        assert 'rupload.facebook.com' not in p.read_text(), p.name
    if p.name != 'FacebookReelUploadClient.kt':
        assert '/video_reels' not in p.read_text(), p.name
assert 'FacebookGraphClient.page(token, page)' in read('FacebookReelUploadClient')
assert 'Confirmar e publicar' in read('FacebookReelPublicationDialog')
assert all(x not in read('FacebookGraphClient') for x in ('requestMethod = "POST"', 'requestMethod = "DELETE"', 'doOutput = true'))
for p in app.glob('*.kt'):
    if p.name not in {'StatisticsApiSettings.kt', 'YouTubeAnalyticsDialog.kt', 'YouTubeAnalyticsClient.kt', 'StatisticsApiGuide.kt', 'ChannelVideoUploadRules.kt'}:
        assert 'youtube.googleapis.com' not in p.read_text(), p.name
        assert 'youtubeanalytics.googleapis.com' not in p.read_text(), p.name
assert 'requestMethod = "GET"' in read('YouTubeApiClient')
assert 'api::get' in read('YouTubeCommentsClient')
assert 'requestMethod' not in read('YouTubeCommentsClient')
assert 'commentThreads?' in read('ChannelCommentRules')
assert all(t not in read('YouTubeCommentsClient') + read('YouTubeCommentsPanel') + read('ChannelCommentRules') for t in ('comments.insert', 'comments.delete', 'setModerationStatus', 'doOutput = true', 'youtube.force-ssl'))
assert 'requestMethod = "GET"' in read('YouTubeAnalyticsClient')
assert 'auth/youtube.readonly' in read('YouTubeAnalyticsClient')
assert 'auth/yt-analytics.readonly' in read('YouTubeAnalyticsClient')
# 431 permits a dedicated, explicitly confirmed upload client only.
for p in app.glob("*.kt"):
    if p.name not in {"ChannelUploadAuthorizationRules.kt", "YouTubeUploadAuthorizationDialog.kt", "AppReleaseNotes.kt"}:
        assert "youtube.upload" not in p.read_text(), p.name
    if p.name not in {"AppReleaseNotes.kt", "ChannelVideoUploadRules.kt", "YouTubeVideoUploadClient.kt"}:
        assert "/upload/youtube" not in p.read_text(), p.name
assert "ownerClient.verifyOwner(channel, access)" in read("YouTubeUploadAuthorizationDialog")
for p in app.glob('*.kt'):
    if p.name not in {'ChannelCommentActionRules.kt', 'YouTubeCommentActionsClient.kt', 'YouTubeCommentActionsDialog.kt'}:
        assert 'comments/setModerationStatus' not in p.read_text(), p.name
        assert 'youtube.force-ssl' not in p.read_text(), p.name
rules = read('ChannelCommentActionRules')
actions = read('YouTubeCommentActionsClient')
dialog = read('YouTubeCommentActionsDialog')
assert '"banAuthor" to "false"' in rules and '"moderationStatus" to "rejected"' in rules
assert actions.count('verifyTarget(channel, token, id)') == 2 and 'verifyOwner(channel, token)' in actions
assert 'confirmButton' in dialog and 'execute(action)' in dialog and 'attempted = true' in dialog
assert '"DELETE"' not in actions and 'commentThreads.insert' not in actions
chapters = read('YouTubeChapters')
assert not any(token in chapters for token in ('android.', 'java.net.', 'okhttp', 'retrofit', 'HttpURLConnection', 'https://'))
for token in ('facebook_app_id', 'fb_login_protocol_scheme', 'facebook-login', 'com.facebook.',
              'META_APP_ID', 'META_CLIENT_TOKEN', 'TIKTOK_CLIENT_KEY'):
    assert token not in gradle + ci + manifest, token
assert 'android.permission.INTERNET' in manifest and 'FileProvider' in manifest
main = read('MainActivity')
for route in ('"api_center" -> VoiceServicesScreen(', 'GeminiSettingsScreen(::back)',
              'PollySettingsScreen(::back)', 'ElevenLabsSettingsScreen(::back)',
              'StandaloneTextToVoiceScreen(', 'VoiceIaScreen(', 'AutoSubtitleScreen('):
    assert route in main, route
assert 'IA e voz' in read('VoiceServicesScreen') and 'IA e voz' in read('HomeScreens')
assert 'SubtitleLipSyncDialog' in read('SubtitleScreen')
assert 'Intent(Intent.ACTION_SEND)' in read('VideoSavedDialog')
assert 'Intent(Intent.ACTION_VIEW)' in read('VideoSavedDialog')
assert 'publicationDraft' in read('ProjectStore') and 'VideoPublicationDraft.read' in read('ProjectStore')
assert 'ExportDestination.VERTICAL' in read('ExportScreen') and 'outputMode.destination' in read('SubtitleExportPreview')
assert 'ExportDestination.VERTICAL' in read('PreviewOutputMode')
assert 'VideoExportFormatPolicy.dimensions(' in read('ExportEngine')
assert 'owner.verifyOwner(channel, token)' in read('YouTubeVideoUploadClient')
assert 'Confirmar e enviar ao YouTube' in read('YouTubeUploadAuthorizationDialog')
print('OK: publicação restrita a envios YouTube e Reels Facebook confirmados; estatísticas e ações individuais autorizadas de comentários permitidas; voz, legendas, dados antigos e exportação local preservados')
