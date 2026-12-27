package alsistemas.alstudio

import java.util.Locale

internal fun trimClock(ms: Long): String {
    val t = ms.coerceAtLeast(0L)
    return String.format(Locale.ROOT, "%02d:%02d.%03d", t / 60000, t / 1000 % 60, t % 1000)
}

/** Seconds with optional milliseconds, or minutes:seconds.milliseconds. */
internal fun parseTrimClock(text: String): Long? {
    val match = Regex("""(?:(\d{1,6}):)?(\d{1,8})(?:[.,](\d{1,3}))?""").matchEntire(text.trim()) ?: return null
    val (minutes,seconds,ms) = match.destructured
    if (minutes.isNotEmpty() && seconds.toLong() >= 60L) return null
    return ((minutes.toLongOrNull() ?: 0L)*60 + seconds.toLong())*1000 + ms.padEnd(3,'0').toLong()
}

/** Tempo curto para leitura na tela de corte: "6,15 s" ou "1:05,20". */
internal fun trimSeconds(ms: Long): String {
    val hundredths = (ms.coerceAtLeast(0L) + 5L) / 10L
    return if (hundredths < 6000L) String.format(Locale.ROOT, "%d,%02d s", hundredths / 100, hundredths % 100)
    else String.format(Locale.ROOT, "%d:%02d,%02d", hundredths / 6000, hundredths / 100 % 60, hundredths % 100)
}
