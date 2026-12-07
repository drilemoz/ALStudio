package alsistemas.alstudio

import kotlin.math.roundToInt

/** Limita apenas JPEGs de apoio, não a geometria do vídeo final. */
internal fun boundedTransitionFrameSize(size: Pair<Int, Int>, shortSide: Int): Pair<Int, Int> {
    val (w, h) = size
    require(w > 0 && h > 0 && shortSide > 0)
    val maxEdge = (shortSide.toLong() * 2).coerceIn(2L, 4096L).toInt()
    val scale = minOf(1.0, maxEdge.toDouble() / maxOf(w, h))
    if (scale == 1.0) return size
    return (w * scale).roundToInt().coerceIn(1, maxEdge) to
        (h * scale).roundToInt().coerceIn(1, maxEdge)
}
