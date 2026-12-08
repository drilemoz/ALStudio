package alsistemas.alstudio

/** The upload permission is requested only in the dedicated publication flow. */
internal object ChannelUploadAuthorizationRules {
    const val UPLOAD_SCOPE = "https://www.googleapis.com/auth/youtube.upload"
    const val READ_SCOPE = "https://www.googleapis.com/auth/youtube.readonly"
    val scopes = listOf(UPLOAD_SCOPE, READ_SCOPE)
    fun granted(scopesGranted: Collection<String>, token: String?): Boolean =
        !token.isNullOrBlank() && token.none { it.isWhitespace() || it.isISOControl() } && scopesGranted.containsAll(scopes)
    fun eligible(channel: String?, isYouTube: Boolean, enabled: Boolean): Boolean =
        enabled && isYouTube && channel != null && YouTubeVideoRules.validChannel(channel)
}
