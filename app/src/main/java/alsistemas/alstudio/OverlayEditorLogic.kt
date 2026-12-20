package alsistemas.alstudio

import kotlin.math.min
import kotlin.math.max

/** Geometria normalizada da sobreposição: independente de resolução e densidade. */
object OverlayEditorLogic {
    const val DEFAULT_PIP_SCALE = 0.20f
    const val DEFAULT_PIP_MARGIN = 0.01f
    const val MIN_SCALE = 0.05f
    const val MAX_SCALE = 1.50f
    const val FIT = "fit"
    const val FILL = "fill"
    fun fitMode(value: String?): String = if (value == FILL) FILL else FIT

    /** Largura e altura ocupadas em frações da área real do vídeo. */
    fun dimensions(scale: Float, contentAspect: Float, canvasAspect: Float,
                   fitMode: String = FIT): Pair<Float, Float> {
        val ratio = contentAspect.coerceAtLeast(0.05f)
        val canvas = canvasAspect.coerceAtLeast(0.05f)
        val target = scale.coerceIn(MIN_SCALE, MAX_SCALE)
        val candidate = target * ratio / canvas
        val width = if (fitMode == FILL) max(target,candidate) else min(target,candidate)
        return width to (width * canvas / ratio)
    }

    /** Sem margem obrigatória: um logo pode tocar a borda do quadro.
     * Em zoom >100%, prende o centro do conteúdo que ultrapassa o canvas. */
    fun clampCenter(center: Float, occupied: Float): Float {
        val inset = occupied / 2f
        if (inset >= .5f) return .5f
        return center.coerceIn(inset,1f-inset)
    }

    // Com o centro no quadro, pelo menos metade da camada permanece acessível em cada eixo.
    fun position(center: Float, occupied: Float, free: Boolean): Float =
        if (free) center.coerceIn(0f, 1f) else clampCenter(center, occupied)

    fun editedScale(request: Float, mode: String): Float =
        request.coerceIn(MIN_SCALE, if (mode == FILL) MAX_SCALE else 1f)

    fun preset(row: Int, col: Int, widthFraction: Float, heightFraction: Float): Pair<Float, Float> {
        require(row in 0..2 && col in 0..2)
        val x = when(col) { 0 -> 0f; 1 -> 0.5f; else -> 1f }
        val y = when(row) { 0 -> 0f; 1 -> 0.5f; else -> 1f }
        return clampCenter(x, widthFraction) to clampCenter(y, heightFraction)
    }

    /** Só o atalho visual ganha margem. Arraste e posições salvas não são reinterpretados. */
    fun quickPreset(row: Int, col: Int, width: Float, height: Float, canvasAspect: Float,
                    margin: Float = DEFAULT_PIP_MARGIN): Pair<Float, Float> {
        require(row in 0..2 && col in 0..2)
        val aspect = canvasAspect.coerceAtLeast(.05f)
        val (xMargin, yMargin) = shortSideFractions(margin.coerceIn(0f, .10f), aspect)
        fun axis(slot: Int, occupied: Float, margin: Float): Float {
            val inset = min(.5f, occupied / 2f + margin)
            return when (slot) { 0 -> inset; 1 -> .5f; else -> 1f - inset }
        }
        return axis(col, width, xMargin) to axis(row, height, yMargin)
    }

    /** Distância física igual nos dois eixos, em fração do lado curto. */
    fun shortSideFractions(fraction: Float, canvasAspect: Float): Pair<Float, Float> {
        val aspect = canvasAspect.coerceAtLeast(.05f)
        return fraction * min(1f, 1f / aspect) to fraction * min(1f, aspect)
    }

    fun nudge(x: Float, y: Float, width: Float, height: Float, canvasAspect: Float,
              dx: Int, dy: Int, step: Float, free: Boolean): Pair<Float, Float> {
        val (sx, sy) = shortSideFractions(step, canvasAspect)
        return position(position(x, width, free) + dx * sx, width, free) to
            position(position(y, height, free) + dy * sy, height, free)
    }

    /** Alinha ao mais próximo dos nove pontos, sem mudar escala nem proporção. */
    fun nearestPreset(x: Float, y: Float, width: Float, height: Float,
                      canvasAspect: Float, margin: Float): Pair<Float, Float> =
        (0..2).flatMap { row -> (0..2).map { col ->
            quickPreset(row, col, width, height, canvasAspect, margin)
        } }.minByOrNull { (px, py) ->
            val dx = (px - x) * canvasAspect
            val dy = py - y
            dx * dx + dy * dy
        } ?: (.5f to .5f)

    /** Percentual pode preencher o quadro ou usar zoom com recorte até 150%. */
    fun parsePercentage(input: String): Float? = input.trim().removeSuffix("%").trim()
        .toIntOrNull()?.takeIf { it in 5..150 }?.div(100f)

    fun startChanged(start: Long, oldStart: Long, duration: Long, total: Long): Pair<Long, Long> {
        val end = (oldStart + duration).coerceIn(0L, total)
        val minLength = min(500L, end.coerceAtLeast(1L))
        val newStart = start.coerceIn(0L, (end - minLength).coerceAtLeast(0L))
        return newStart to (end - newStart).coerceAtLeast(1L)
    }

    fun endChanged(end: Long, start: Long, total: Long): Long {
        val minLength = min(500L, (total - start).coerceAtLeast(1L))
        return (end.coerceIn((start + minLength).coerceAtMost(total), total) - start).coerceAtLeast(1L)
    }
}
