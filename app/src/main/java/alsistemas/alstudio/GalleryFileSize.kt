package alsistemas.alstudio

import java.util.Locale

internal fun galleryFileSize(bytes: Long): String {
    val value = bytes.coerceAtLeast(0L)
    val locale = Locale.forLanguageTag("pt-BR")
    return when {
        value >= 1_000_000_000L -> String.format(locale, "%.1f GB", value / 1_000_000_000.0)
        value >= 1_000_000L -> String.format(locale, "%.1f MB", value / 1_000_000.0)
        value >= 1_000L -> String.format(locale, "%.1f kB", value / 1_000.0)
        else -> "$value B"
    }
}
