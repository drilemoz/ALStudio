package alsistemas.alstudio

/** Pure policy shared by foreground and the Android scheduler. */
internal object ChannelSyncRules {
    val intervals = listOf(0, 15, 30, 60, 360)
    const val MINUTE = 60_000L
    fun due(interval: Int, now: Long, cached: Long?, attempted: Long?): Boolean {
        if (interval !in intervals || interval == 0) return false
        fun elapsed(time: Long?, wait: Long) = time == null || (time <= now && now - time >= wait)
        return elapsed(cached, interval * MINUTE) && elapsed(attempted, interval * MINUTE)
    }
    fun manualDue(now: Long, cached: Long?, attempted: Long?): Boolean = listOfNotNull(cached, attempted).all {
        it <= now && now - it >= MINUTE
    }
    fun label(interval: Int) = when (interval) {
        15 -> "15 minutos"; 30 -> "30 minutos"; 60 -> "1 hora"; 360 -> "6 horas"; else -> "Somente manual"
    }
}
