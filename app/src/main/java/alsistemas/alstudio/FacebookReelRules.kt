package alsistemas.alstudio

import java.net.URI
import java.net.URLEncoder

internal data class FacebookReelDraft(val title: String, val description: String, val hashtags: String, val ai: Boolean?) {
    val text get() = listOf(description.trim(), hashtags.trim()).filter { it.isNotEmpty() }.joinToString("\n\n")
    fun valid() = title.isNotBlank() && title.length <= 100 && text.toByteArray(Charsets.UTF_8).size <= 5000 &&
        title.none { it.isISOControl() } && text.none { it.isISOControl() && it !in "\n\r\t" } && ai != null &&
        (hashtags.isBlank() || hashtags.trim().split(Regex("\\s+")).all { it.startsWith('#') && it.length > 1 })
}
internal object FacebookReelRules {
    const val VERSION = "v27.0" // Version documented for Reels and is_ai_generated.
    fun id(raw: String) = raw.matches(Regex("[0-9]{1,30}"))
    fun pageFromProfile(profile: StatsProfile, blob: String?): String? {
        if (profile.platform != StatsPlatform.FACEBOOK || !StatsProfileRules.validUrl(profile.platform, profile.url)) return null
        val uri = URI(profile.url)
        val explicit = if (uri.path == "/profile.php") uri.rawQuery?.removePrefix("id=")?.takeIf(::id) else uri.path.trim('/').takeIf(::id)
        val fields = blob?.split('\n', limit = 3)
        val saved = fields?.takeIf { it.size == 3 && it[0] == profile.url }?.get(1)?.takeIf(::id)
        if (explicit != null && saved != null && explicit != saved) return null
        return explicit ?: saved
    }
    fun validSession(url: String, video: String): Boolean = id(video) && runCatching {
        val u = URI(url)
        u.scheme == "https" && u.host == "rupload.facebook.com" && u.port in listOf(-1, 443) && u.userInfo == null &&
            u.rawPath == "/video-upload/${VERSION}/$video" && u.rawQuery == null && u.rawFragment == null
    }.getOrDefault(false)
    fun form(fields: Map<String,String>) = fields.entries.joinToString("&") { (k,v) -> URLEncoder.encode(k,"UTF-8") + "=" + URLEncoder.encode(v,"UTF-8") }
    // Conservative local cap, not a claim about Meta's platform limit.
    fun validFile(size: Long, mime: String) = size in 1..(1024L * 1024 * 1024) && mime.equals("video/mp4", true)
}
