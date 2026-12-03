package alsistemas.uaicortes.music

internal object PlaybackRules {
    fun isLocalId(id: String): Boolean = id.startsWith("content://") && id.removePrefix("content://").substringBefore('/').isNotBlank()
    fun queueIds(ids: List<String>, selected: String): List<String> {
        val unique = ids.filter(::isLocalId).distinct()
        return if (selected in unique) unique else if (isLocalId(selected)) listOf(selected) else emptyList()
    }
    fun appendIds(existing: List<String>, requested: List<String>): List<String> =
        requested.filter(::isLocalId).distinct().filterNot(existing.toHashSet()::contains)
    fun time(ms: Long): String {
        val seconds = ms.coerceAtLeast(0) / 1000
        val minutes = seconds / 60
        val remainder = (seconds % 60).toString().padStart(2, '0')
        return if (minutes >= 60) "${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}:$remainder" else "$minutes:$remainder"
    }
    fun seek(position: Long, duration: Long): Long = if (duration > 0) position.coerceIn(0, duration) else 0
    fun nextRepeat(mode: Int): Int = when (mode) { 0 -> 2; 2 -> 1; else -> 0 }
}
