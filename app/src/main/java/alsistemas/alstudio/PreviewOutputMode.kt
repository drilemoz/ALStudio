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
