package alsistemas.alstudio

/** Proporção da saída local, independente de destino de publicação. */
internal enum class ExportDestination(val label: String) {
    ORIGINAL("Original"), VERTICAL("Vertical 9:16"), HORIZONTAL("Horizontal 16:9");

    val isVertical: Boolean get() = this == VERTICAL
    val hasFixedFrame: Boolean get() = this != ORIGINAL
    val aspectRatio: Float? get() = when (this) {
        ORIGINAL -> null
        VERTICAL -> 9f / 16f
        HORIZONTAL -> 16f / 9f
    }

    companion object {
        fun fromId(value: String?): ExportDestination =
            when (value) {
                // Estados salvos por versões anteriores usavam estes identificadores para 9:16.
                VERTICAL.name, "SHORTS", "REELS", "TIKTOK" -> VERTICAL
                HORIZONTAL.name -> HORIZONTAL
                else -> ORIGINAL
            }
    }
}

/** Evita corte automático sem uma escolha explícita do usuário. */
internal enum class VerticalFrameMode(val label: String) {
    FIT("Mostrar tudo"), CENTER_CROP("Preencher tela"), BLUR("Fundo desfocado"), NAVY("Laterais azul-marinho"), GRAPHITE("Laterais grafite"), WARM("Laterais creme");

    val backgroundStyle: Int get() = when (this) {
        NAVY -> 1
        GRAPHITE -> 2
        WARM -> 3
        else -> 0
    }

    companion object {
        fun fromId(value: String?): VerticalFrameMode =
            values().firstOrNull { it.name == value } ?: FIT
    }
}

/** Regras puras de resolução, compartilhadas por interface, exportador e testes. */
internal object VideoExportFormatPolicy {
    fun dimensions(destination: ExportDestination, shortSide: Int): Pair<Int, Int>? {
        require(shortSide in listOf(360, 480, 720, 1080)) { "Resolução não suportada: $shortSide" }
        // A dimensão vertical solicitada deve ser par para codificação H.264.
        val vertical = ((shortSide * 16.0 / 9.0 + 1.0) / 2.0).toInt() * 2
        return when (destination) {
            ExportDestination.VERTICAL -> shortSide to vertical
            ExportDestination.HORIZONTAL -> vertical to shortSide
            ExportDestination.ORIGINAL -> null
        }
    }

    fun requestedLabel(destination: ExportDestination, shortSide: Int): String =
        dimensions(destination, shortSide)?.let { "${it.first} × ${it.second} (${if (destination.isVertical) "9:16" else "16:9"})" }
            ?: "Lado menor: ${shortSide}px · proporção original"

    fun recommendedBitrate(destination: ExportDestination): ExportBitratePreset =
        when (destination) {
            ExportDestination.ORIGINAL, ExportDestination.VERTICAL, ExportDestination.HORIZONTAL -> ExportBitratePreset.HIGH
        }

    fun framingDescription(mode: VerticalFrameMode): String = when (mode) {
        VerticalFrameMode.FIT ->
            "Mostra toda a imagem. Se a origem tiver outra proporção, acrescenta barras para preservar o conteúdo."
        VerticalFrameMode.BLUR -> "Preserva a imagem inteira sobre um fundo desfocado da própria mídia."
        VerticalFrameMode.NAVY, VerticalFrameMode.GRAPHITE, VerticalFrameMode.WARM ->
            "Preserva a imagem inteira e preenche as margens com uma cor sólida."
        VerticalFrameMode.CENTER_CROP ->
            "Preenche o quadro sem distorcer, cortando o centro da imagem. Pessoas, textos e objetos nas bordas podem desaparecer."
    }
}
