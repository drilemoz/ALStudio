package alsistemas.alstudio

/** Amostragem por potência de dois para manter a prévia econômica em celulares simples. */
internal object FramePreviewPolicy {
    const val MAX_PREVIEW_EDGE = 960
    fun sampleSize(width: Int, height: Int): Int {
        val edge = maxOf(width, height).coerceAtLeast(1)
        var sample = 1
        while ((edge.toLong() + sample - 1) / sample > MAX_PREVIEW_EDGE) sample *= 2
        return sample
    }
}
