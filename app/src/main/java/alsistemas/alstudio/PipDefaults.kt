package alsistemas.alstudio

import kotlin.math.roundToInt

/** Preferência global somente para novas camadas; não modifica projetos existentes. */
internal data class PipDefaults(
    val sizePercent: Int = (OverlayEditorLogic.DEFAULT_PIP_SCALE * 100).roundToInt(),
    val row: Int = 0,
    val column: Int = 2,
    val marginPercent: Int = (OverlayEditorLogic.DEFAULT_PIP_MARGIN * 100).roundToInt(),
    val logoId: String? = null,
    val automatic: Boolean = false,
    val opacityPercent: Int = 100
) {
    fun normalized(): PipDefaults = copy(
        sizePercent = sizePercent.coerceIn(5, 100),
        row = row.coerceIn(0, 2),
        column = column.coerceIn(0, 2),
        marginPercent = marginPercent.coerceIn(0, 10),
        logoId = logoId?.takeIf { it.matches(Regex("[a-f0-9]{64}\\.[a-z0-9]{1,8}")) },
        automatic = automatic && logoId?.matches(Regex("[a-f0-9]{64}\\.[a-z0-9]{1,8}")) == true,
        opacityPercent = opacityPercent.coerceIn(0, 100)
    )

    val scale: Float get() = normalized().sizePercent / 100f
    val positionLabel: String get() = label(row.coerceIn(0, 2), column.coerceIn(0, 2))

    fun position(contentAspect: Float, canvasAspect: Float): Pair<Float, Float> {
        val preset = normalized()
        val (width, height) = OverlayEditorLogic.dimensions(preset.scale, contentAspect, canvasAspect)
        return OverlayEditorLogic.quickPreset(preset.row, preset.column, width, height, canvasAspect,
            preset.marginPercent / 100f)
    }

    companion object {
        fun label(row: Int, column: Int): String = listOf(
            listOf("Superior esquerdo", "Superior centro", "Superior direito"),
            listOf("Centro esquerdo", "Centro", "Centro direito"),
            listOf("Inferior esquerdo", "Inferior centro", "Inferior direito")
        )[row][column]
    }
}
