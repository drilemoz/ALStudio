package alsistemas.alstudio

import java.net.URI
import java.util.Locale

internal enum class StatsPlatform(val label: String, val symbol: String, val color: Long) {
    YOUTUBE("YouTube", "▶", 0xFFFF3030), FACEBOOK("Facebook", "f", 0xFF1877F2),
    KWAI("Kwai", "K", 0xFFFF781B), CLAPPER("Clapper", "C", 0xFFED792B),
    TIKTOK("TikTok", "♪", 0xFF242424);
    val audienceLabel get() = if (this == YOUTUBE) "inscritos" else "seguidores"
}

/** Entrada manual cumulativa, não representa dado coletado por API. */
internal data class StatsSnapshot(val platform: StatsPlatform, val recordedAt: Long,
    val audience: Long?, val views: Long?, val brandId: String = StatsBrand.LEGACY_ID, val source: String = "manual")

internal data class StatsProfile(val platform: StatsPlatform, val name: String, val url: String, val youtubeChannelId: String? = null)
internal data class StatsBrand(val id: String, val name: String, val profiles: Map<StatsPlatform, StatsProfile> = emptyMap(), val parentId: String? = null) {
    val platforms: List<StatsPlatform> get() = if (parentId == null) StatsPlatform.entries else profiles.keys.toList()
    val rootId: String get() = parentId ?: id
    companion object { const val LEGACY_ID = "legacy" }
}

internal object StatsProfileRules {
    // Comparação conservadora: não confundir perfis ou aceitar redirecionamentos para outra conta.
    fun sameProfileUrl(expected: String, retrieved: String): Boolean = runCatching {
        val a = URI(expected); val b = URI(retrieved)
        a.scheme.equals(b.scheme, true) && a.host.equals(b.host, true) &&
            a.rawPath.trimEnd('/') == b.rawPath.trimEnd('/') && a.rawQuery == b.rawQuery
    }.getOrDefault(false)

    /** Keep identity-bearing parameters, remove only known share tracking. */
    fun cleanSharedUrl(platform: StatsPlatform, value: String): String {
        val raw = value.trim()
        if (platform == StatsPlatform.YOUTUBE) return raw // YouTubeApiRules handles its own identifier forms.
        return runCatching {
            val uri = URI(raw)
            require(uri.rawFragment == null && uri.rawQuery != null)
            val tracking = setOf("utm_source", "utm_medium", "utm_campaign", "utm_content", "utm_term", "fbclid")
            val remaining = uri.rawQuery.split('&').filterNot { it.substringBefore('=') in tracking }
            val cleaned = raw.substringBefore('?') + if (remaining.isEmpty()) "" else "?" + remaining.joinToString("&")
            cleaned.takeIf { validUrl(platform, it) } ?: raw
        }.getOrDefault(raw)
    }
    fun validUrl(platform: StatsPlatform, value: String): Boolean {
        val clean = value.trim()
        if (clean.length > 500) return false
        val uri = runCatching { URI(clean) }.getOrNull() ?: return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        val domains = when (platform) {
            StatsPlatform.YOUTUBE -> listOf("youtube.com")
            StatsPlatform.FACEBOOK -> listOf("facebook.com", "fb.com")
            StatsPlatform.KWAI -> listOf("kwai.com", "kwai.net")
            StatsPlatform.CLAPPER -> listOf("clapperapp.com", "clapper.com")
            StatsPlatform.TIKTOK -> listOf("tiktok.com")
        }
        return uri.scheme.equals("https", ignoreCase = true) && uri.userInfo == null && uri.port == -1 &&
            (uri.rawQuery == null || (platform == StatsPlatform.FACEBOOK && uri.path == "/profile.php" && uri.rawQuery.matches(Regex("id=[0-9]+")))) && uri.rawFragment == null && !uri.path.isNullOrBlank() && uri.path != "/" &&
            domains.any { host == it || host.endsWith(".$it") }
    }
}
