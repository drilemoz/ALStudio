package alsistemas.alstudio

/** Reserva conservadora para não ocupar todo o volume privado do aplicativo. */
internal object ProjectMediaSpace {
    const val RESERVE_BYTES = 32L * 1024 * 1024
    fun canCopy(expectedBytes: Long, availableBytes: Long): Boolean =
        availableBytes >= RESERVE_BYTES &&
            (expectedBytes < 0 || expectedBytes <= availableBytes - RESERVE_BYTES)
}
