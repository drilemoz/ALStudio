package alsistemas.alstudio

import java.net.URI

internal data class ChannelVideoUploadDraft(val title: String, val description: String, val hashtags: String,
    val visibility: String, val kids: Boolean?, val synthetic: Boolean?, val publishAt: String? = null) {
    val fullDescription: String get() = listOf(description.trim(), hashtags.trim()).filter { it.isNotEmpty() }.joinToString("\n\n")
    fun valid(): Boolean = title.isNotBlank() && title.length <= 100 && title.none { it.isISOControl() || it == '<' || it == '>' } &&
        fullDescription.toByteArray(Charsets.UTF_8).size <= 5000 && fullDescription.none { it == '<' || it == '>' || (it.isISOControl() && it !in "\n\r\t") } &&
        (hashtags.isBlank() || hashtags.trim().split(Regex("\\s+")).all { it.startsWith('#') && it.length > 1 }) &&
        visibility in listOf("private", "unlisted", "public") && kids != null && synthetic != null && ChannelScheduleRules.valid(publishAt, visibility)
}
internal object ChannelVideoUploadRules {
    const val MAX_BYTES = 256L * 1024 * 1024 * 1024
    fun validMime(value: String) = value.matches(Regex("video/[A-Za-z0-9.+_-]{1,100}"))
    fun validSize(size: Long) = size in 1..MAX_BYTES
    fun validSession(value: String): Boolean = runCatching {
        val u = URI(value)
        u.scheme == "https" && u.host in setOf("www.googleapis.com", "youtube.googleapis.com") &&
            u.port in listOf(-1, 443) && u.userInfo == null && u.fragment == null && u.path == "/upload/youtube/v3/videos" &&
            !u.rawQuery.isNullOrBlank() && u.rawQuery.split('&').any { it.startsWith("upload_id=") && it.length > 10 }
    }.getOrDefault(false)
    fun validVideoId(value: String) = value.matches(Regex("[A-Za-z0-9_-]{11}"))
}
