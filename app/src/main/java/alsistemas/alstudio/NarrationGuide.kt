package alsistemas.alstudio

/** Navegação local, sem declarar que ferramentas abertas foram concluídas. */
internal enum class NarrationGuideStep(val label: String, val hint: String) {
    MEDIA("Preparar vídeos", "Importe, organize e corte as cenas antes de continuar."),
    CONTEXT("Preparar contexto", "Use imagens, legendas ou diário. Esta etapa é opcional."),
    SCRIPT("Preparar roteiro", "Escreva ou revise o texto; se preferir narrar diretamente pelas legendas, avance."),
    VOICE("Gerar e inserir voz", "Escolha a voz, gere e insira a narração no projeto. Capítulos precisam ser sincronizados e inseridos."),
    MIX("Conferir mixagem", "Ouça a narração e ajuste o som ambiente. Você pode manter os volumes atuais."),
    CAPTIONS("Legendas finais", "Prepare ou confira as legendas, se desejar. Esta etapa é opcional."),
    EXPORT("Conferir e exportar", "Confira o vídeo e escolha as configurações de exportação.");

    fun next(): NarrationGuideStep = entries.getOrElse(ordinal + 1) { this }
    fun previous(): NarrationGuideStep = entries.getOrElse(ordinal - 1) { this }
    fun blocker(hasMedia: Boolean, hasActiveNarration: Boolean): String? = when {
        !hasMedia -> "Adicione mídia ao projeto antes de avançar."
        this in listOf(VOICE, MIX, CAPTIONS, EXPORT) && !hasActiveNarration ->
            "Insira uma faixa de narração com volume acima de zero e dentro do vídeo antes de continuar."
        else -> null
    }
}

internal data class NarrationGuideSession(
    val projectId: String = "",
    val step: NarrationGuideStep = NarrationGuideStep.MEDIA,
    val guided: Boolean = true
) {
    fun forProject(id: String): NarrationGuideSession = if (id == projectId) this else NarrationGuideSession(id)
}
