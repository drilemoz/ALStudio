package alsistemas.alstudio

/** Allow encoder padding and imprecise source timestamps. Detect major truncations only. */
internal object ExportIntegrity {
    fun minimumDurationMs(expected: Long): Long {
        require(expected > 0L)
        val tolerance = (expected / 50L).coerceIn(250L, 1500L)
        return maxOf(expected / 2L, expected - tolerance, 1L)
    }

    fun checkLength(expected: Long, actual: Long, videoTrackMs: Long) {
        val minimum = minimumDurationMs(expected)
        val measured = if (videoTrackMs > 0) minOf(actual, videoTrackMs) else actual
        check(measured >= minimum) {
            "Vídeo incompleto. Foram detectados $measured ms de $expected ms. Confira os cortes e teste o trecho final."
        }
    }
}
