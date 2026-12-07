package alsistemas.alstudio

internal object YouTubeHistoryRules {
    fun count(raw: String?): Long? = raw?.takeIf { it.isNotEmpty() && it.all { c -> c in '0'..'9' } }?.toLongOrNull()
    const val MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000
    fun fresh(recordedAt: Long, now: Long): Boolean = recordedAt > 0 && recordedAt <= now && now - recordedAt < MAX_AGE_MS
}
