package alsistemas.alstudio

/** A ordem prioriza o mesmo instante sem redimensionamento. Quadro-chave exige autorização. */
internal object FrameDecodePolicy {
    enum class Source { PRIMARY, DESCRIPTOR }
    data class Attempt(val source: Source, val preferArgb: Boolean) {
        val code: String get() = "${source.name.lowercase()}_${if (preferArgb) "argb" else "standard"}"
    }

    // Um caminho primário e um descritor; o codec independente é tentado entre eles.
    fun attempts(sdk: Int): List<Attempt> = listOf(
        Attempt(Source.PRIMARY, sdk >= 30), Attempt(Source.DESCRIPTOR, false))

    fun timeUs(requestedMs: Long, durationMs: Long?): Long {
        val maximum = if (durationMs != null && durationMs > 0L) durationMs - 1L
            else Long.MAX_VALUE / 1000L
        return requestedMs.coerceIn(0L, minOf(maximum, Long.MAX_VALUE / 1000L)) * 1000L
    }
}

internal enum class FrameFailureKind(val diagnostic: String, val detail: String) {
    SOURCE("FRAME_SOURCE_OPEN_FAILED", "Não foi possível acessar o vídeo. Confira a mídia do projeto."),
    DECODE("FRAME_DECODE_FAILED", "O aparelho não conseguiu decodificar o quadro solicitado."),
    FILTER("FRAME_FILTER_FAILED", "Não foi possível aplicar o filtro à imagem."),
    ENCODE("FRAME_PNG_ENCODE_FAILED", "Não foi possível codificar a imagem PNG."),
    STORAGE("FRAME_PNG_STORE_FAILED", "Não foi possível gravar a imagem. Confira o armazenamento."),
    MEMORY("FRAME_MEMORY_FAILED", "Memória insuficiente para capturar a imagem nesta resolução.")
}

internal class FrameCaptureFailure(val kind: FrameFailureKind, cause: Throwable? = null) :
    IllegalStateException("${kind.diagnostic}: ${kind.detail}", cause)
