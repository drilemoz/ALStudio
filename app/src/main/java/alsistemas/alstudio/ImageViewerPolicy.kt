package alsistemas.alstudio

internal object ImageViewerPolicy {
    const val MAX_EDGE = 2048
    fun sampleSize(width: Int, height: Int): Int {
        require(width > 0 && height > 0)
        var sample = 1
        while ((maxOf(width, height).toLong() + sample - 1L) / sample > MAX_EDGE) sample *= 2
        return sample
    }

    fun zoom(value: Float): Float = if (value.isFinite()) value.coerceIn(1f, 5f) else 1f

    /** Clamp motion to the visible area, for both the floating window and the zoomed image. */
    fun clampOffset(value: Float, available: Float, content: Float): Float {
        val bound = ((available - content) / 2f).coerceAtLeast(0f)
        return if (value.isFinite()) value.coerceIn(-bound, bound) else 0f
    }

    fun clampImagePan(value: Float, viewport: Float, scaledImage: Float): Float =
        clampOffset(value, scaledImage, viewport)
}
