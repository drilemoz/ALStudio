package alsistemas.uaicortes.music

/** Checkpoint only advances after an operation result is durably recorded. */
data class OperationCursor(val total: Int, val next: Int = 0, val inFlight: Boolean = false,
    val ok: Int = 0, val failed: Int = 0, val review: Int = 0) {
    init {
        require(total >= 0 && next in 0..total && ok >= 0 && failed >= 0 && review >= 0)
        require(ok.toLong() + failed + review == next.toLong())
        require(!inFlight || next < total)
    }
    fun begin(): OperationCursor { require(!inFlight && next < total); return copy(inFlight = true) }
    fun finish(result: OperationResult): OperationCursor {
        require(inFlight)
        return copy(next = next + 1, inFlight = false,
            ok = ok + if (result == OperationResult.OK) 1 else 0,
            failed = failed + if (result == OperationResult.FAILED) 1 else 0,
            review = review + if (result == OperationResult.REVIEW) 1 else 0)
    }
    // Never replay a potentially destructive operation after a crash.
    fun recover() = if (inFlight) finish(OperationResult.REVIEW) else this
}
enum class OperationResult { OK, FAILED, REVIEW }
enum class OperationPhase { IDLE, RUNNING, PAUSED, COMPLETE, CANCELLED, BLOCKED }

/** Terminal operations stay in history. A paused queue does not obstruct the player. */
internal fun OperationPhase.showBanner(resumable: Boolean, inPlayer: Boolean): Boolean = when(this) {
    OperationPhase.RUNNING -> true
    OperationPhase.PAUSED -> resumable && !inPlayer
    OperationPhase.BLOCKED -> true
    else -> false
}

fun estimatedSeconds(remainingBytes: Long, bytesPerSecond: Long): Long? =
    if (remainingBytes < 0 || bytesPerSecond <= 0) null else
        remainingBytes / bytesPerSecond + if (remainingBytes % bytesPerSecond != 0L) 1 else 0

/** Separate persistence, with exclusive execution to avoid reads during a file replacement. */
internal object QueueRules {
    fun accepts(online: Boolean, mode: String) = online == (mode == "Identificar")
    fun canEnqueue(localBusy: Boolean, ownLocked: Boolean, otherActive: Boolean) = !localBusy && !ownLocked && !otherActive
    fun canResume(localBusy: Boolean, otherActive: Boolean) = !localBusy && !otherActive
    fun recover(cursor: OperationCursor, online: Boolean) = if (online) cursor.copy(inFlight = false) else cursor.recover()
}
