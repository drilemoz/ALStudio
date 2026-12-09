package alsistemas.alstudio

/** Measured synthesis time, not estimated CPU/RAM usage. */
internal data class VoiceLabMetrics(val generationSeconds: Double, val audioSeconds: Double, val rate: Int, val channels: Int, val bytes: Long) {
    fun speedLabel(): String = if (generationSeconds > 0.0 && generationSeconds.isFinite() && audioSeconds > 0.0 && audioSeconds.isFinite())
        "%.2f×".format(audioSeconds / generationSeconds) else "—"
    companion object {
        fun clock(ms: Int): String {
            val seconds = ms.coerceAtLeast(0) / 1000
            return "%d:%02d".format(seconds / 60, seconds % 60)
        }
    }
}
