package alsistemas.alstudio

import java.text.SimpleDateFormat
import java.util.Locale

internal object StatisticsCaptureRules {
    const val MAX_BYTES = 6 * 1024 * 1024
    val mimeTypes = setOf("image/png", "image/jpeg", "image/webp")
    fun exact(text: String): Long? = text.takeIf { it.length in 1..19 && it.all { c -> c in '0'..'9' } }?.toLongOrNull()
    fun validField(text: String): Boolean = text.isEmpty() || exact(text) != null
    fun date(text: String, now: Long): Long? {
        if (!Regex("[0-9]{2}/[0-9]{2}/[0-9]{4} [0-9]{2}:[0-9]{2}").matches(text)) return null
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).apply { isLenient = false }
        return runCatching { fmt.parse(text)?.time?.takeIf { it in 1..now && fmt.format(java.util.Date(it)) == text } }.getOrNull()
    }
}
