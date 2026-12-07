package alsistemas.alstudio

/** Only keep the current and nearby tracks prepared in the read-only preview. */
internal object NarrationPreviewPolicy {
    const val LOOKAHEAD_MS = 2_000L
    const val JUMP_MS = 10_000L

    fun active(position: Long, start: Long, duration: Long): Boolean =
        position >= 0L && start >= 0L && duration > 0L && position >= start && position - start < duration

    fun near(position: Long, start: Long, duration: Long): Boolean =
        active(position, start, duration) || (position >= 0L && start >= 0L && duration > 0L &&
            start > position && start - position <= LOOKAHEAD_MS)

    fun jump(position: Long, total: Long, forward: Boolean): Long {
        val end = total.coerceAtLeast(0L)
        val at = position.coerceIn(0L, end)
        return if (forward) at + minOf(JUMP_MS, end - at) else at - minOf(JUMP_MS, at)
    }
}
