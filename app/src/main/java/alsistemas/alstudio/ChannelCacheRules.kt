package alsistemas.alstudio

/** Monotonic timestamps; no persisted credentials or private reports. */
internal object ChannelCacheRules {
    const val FAILURE_TTL_MS = 60_000L
    const val ANALYTICS_TTL_MS = 120_000L
    fun fresh(now: Long, loadedAt: Long, ttl: Long): Boolean =
        loadedAt >= 0 && now >= loadedAt && ttl > 0 && now - loadedAt < ttl
    fun imageKey(url: String, dimension: Int): String = "$dimension:$url"
}
