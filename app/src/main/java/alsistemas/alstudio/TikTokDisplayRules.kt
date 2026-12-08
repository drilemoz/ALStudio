package alsistemas.alstudio

import java.net.URI
import java.util.Locale

internal object TikTokDisplayRules {
    private val handle = Regex("[A-Za-z0-9_.]{1,24}")
    fun username(raw: String): String? {
        val value = raw.trim()
        val name = if (value.startsWith("@")) value.drop(1) else {
            val uri = runCatching { URI(value) }.getOrNull() ?: return null
            if (!uri.scheme.equals("https", true) || uri.host?.lowercase(Locale.ROOT) !in setOf("www.tiktok.com", "tiktok.com", "m.tiktok.com") || uri.userInfo != null || uri.port != -1 || uri.rawQuery != null || uri.rawFragment != null) return null
            val path = uri.rawPath.trimEnd('/')
            if (!path.startsWith("/@")) return null
            path.drop(2)
        }
        return name.takeIf { handle.matches(it) && !it.endsWith('.') }?.lowercase(Locale.ROOT)
    }
    fun profileUrl(raw: String): String = username(raw)?.let { "https://www.tiktok.com/@$it" } ?: raw
    fun token(raw: String): String = raw.trim().also {
        require(it.length in 20..4096 && it.all { c -> c.isLetterOrDigit() && c.code < 128 || c in "-._~+/=" }) { "Informe um token de acesso de usuário válido." }
    }
    fun count(raw: String?): Long? = raw?.takeIf { it.matches(Regex("[0-9]{1,19}")) }?.toLongOrNull()
    fun nextCursor(current: Long?, next: Long?): Long? = next?.takeIf { it > 0 && (current == null || it < current) }
    const val MAX_PAGES = 10
    const val PAGE_SIZE = 20
}
