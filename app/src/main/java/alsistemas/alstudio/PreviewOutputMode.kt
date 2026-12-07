package alsistemas.alstudio

/** Preview output choices use the same framing parameters as ExportScreen. */
internal enum class PreviewOutputMode(val label: String, val destination: ExportDestination,
    val frameMode: VerticalFrameMode) {
    ORIGINAL("Original", ExportDestination.ORIGINAL, VerticalFrameMode.FIT),
    VERTICAL_FIT("9:16 Ajustar", ExportDestination.VERTICAL, VerticalFrameMode.FIT),
    VERTICAL_FILL("9:16 Preencher", ExportDestination.VERTICAL, VerticalFrameMode.CENTER_CROP),
    HORIZONTAL_FIT("16:9 Ajustar", ExportDestination.HORIZONTAL, VerticalFrameMode.FIT),
    HORIZONTAL_FILL("16:9 Preencher", ExportDestination.HORIZONTAL, VerticalFrameMode.CENTER_CROP)
}

/** Optional project fields keep existing projects and compilation defaults compatible. */
internal val VideoProject.outputDestination: ExportDestination
    get() = ExportDestination.fromId(outputDestinationId ?: if (compilation) ExportDestination.HORIZONTAL.name else ExportDestination.ORIGINAL.name)
internal val VideoProject.outputFrameMode: VerticalFrameMode
    get() = VerticalFrameMode.fromId(outputFrameModeId ?: if (compilation) VerticalFrameMode.BLUR.name else VerticalFrameMode.FIT.name)
