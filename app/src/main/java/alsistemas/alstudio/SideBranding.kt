package alsistemas.alstudio

/** Atalhos para margens de um clipe ajustado sem recorte. */
internal object SideBranding {
    fun anchors(destination: ExportDestination, mode: VerticalFrameMode, sourceAspect: Float): Pair<Float, Float>? {
        if (destination != ExportDestination.HORIZONTAL || mode == VerticalFrameMode.CENTER_CROP || !sourceAspect.isFinite() || sourceAspect <= 0f) return null
        val margin = (1f - sourceAspect / (16f / 9f)) / 2f
        if (margin < .12f) return null
        return (margin / 2f) to (1f - margin / 2f)
    }
    fun logoScale(current: Float, sourceAspect: Float, canvasAspect: Float, margin: Float): Float {
        val widthPerScale = minOf(1f, sourceAspect.coerceAtLeast(.05f) / canvasAspect.coerceAtLeast(.05f))
        return minOf(current, margin * .8f / widthPerScale, .8f).coerceIn(OverlayEditorLogic.MIN_SCALE, 1f)
    }
}
