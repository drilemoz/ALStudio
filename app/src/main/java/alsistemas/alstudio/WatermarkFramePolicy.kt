package alsistemas.alstudio

/** Conservative video-relative safe area; social-app controls vary by device/layout. */
internal object WatermarkFramePolicy {
    const val SIDE = .04f
    const val TOP = .06f
    const val BOTTOM = .15f
    const val MIN_SIZE = 8
    const val MAX_SIZE = 36

    data class Placement(val centerX: Float, val bottomY: Float, val scale: Float)
    fun fontPixels(size: Int, frameWidth: Int): Float =
        size.coerceIn(MIN_SIZE, MAX_SIZE) * frameWidth.coerceAtLeast(16) / 280f

    /** Center/bottom anchors shared by preview and the Media3 export. */
    fun place(x: Float, y: Float, bitmapWidth: Int, bitmapHeight: Int,
        frameWidth: Int, frameHeight: Int): Placement {
        val w = bitmapWidth.coerceAtLeast(1) / frameWidth.coerceAtLeast(1).toFloat()
        val h = bitmapHeight.coerceAtLeast(1) / frameHeight.coerceAtLeast(1).toFloat()
        val availableWidth = 1f - SIDE * 2f
        val availableHeight = 1f - TOP - BOTTOM
        val scale = minOf(1f, availableWidth / w, availableHeight / h)
        val half = (w * scale / 2f).coerceAtMost(availableWidth / 2f)
        val height = (h * scale).coerceAtMost(availableHeight)
        val left = SIDE + half
        val right = maxOf(left, 1f - SIDE - half)
        val bottomMin = TOP + height
        val bottomMax = maxOf(bottomMin, 1f - BOTTOM)
        val cx = (if (x.isFinite()) x else .1f).coerceIn(left, right)
        val by = (if (y.isFinite()) y else .85f).coerceIn(bottomMin, bottomMax)
        return Placement(cx, by, scale)
    }
}
