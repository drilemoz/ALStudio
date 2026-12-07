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

    val optional: Boolean get() = this in listOf(CONTEXT, SCRIPT, MIX, CAPTIONS)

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
    val guided: Boolean = true,
    val reviewed: Set<NarrationGuideStep> = emptySet(),
    val skipped: Set<NarrationGuideStep> = emptySet()
) {
    /** Confirmar uma etapa anterior invalida as confirmações posteriores. */
    fun advance(skip: Boolean, hasMedia: Boolean, hasNarration: Boolean): NarrationGuideSession {
        if (step.blocker(hasMedia, hasNarration) != null || (skip && !step.optional)) return this
        val earlierReviewed = reviewed.filter { it.ordinal < step.ordinal }.toSet()
        val earlierSkipped = skipped.filter { it.ordinal < step.ordinal }.toSet()
        return copy(step = step.next(), reviewed = if (skip) earlierReviewed else earlierReviewed + step,
            skipped = if (skip) earlierSkipped + step else earlierSkipped)
    }

    fun reconcileEvidence(hasMedia: Boolean, hasNarration: Boolean): NarrationGuideSession = when {
        !hasMedia -> copy(step = NarrationGuideStep.MEDIA, reviewed = emptySet(), skipped = emptySet())
        !hasNarration -> copy(step = if (step.ordinal > NarrationGuideStep.VOICE.ordinal) NarrationGuideStep.VOICE else step,
            reviewed = reviewed.filter { it.ordinal < NarrationGuideStep.VOICE.ordinal }.toSet(),
            skipped = skipped.filter { it.ordinal < NarrationGuideStep.VOICE.ordinal }.toSet())
        else -> this
    }

    /** Reinicia somente o checklist, preservando o projeto e o modo de navegação. */
    fun resetReview(): NarrationGuideSession = NarrationGuideSession(projectId, guided = guided)

    fun forProject(id: String): NarrationGuideSession = if (id == projectId) this else NarrationGuideSession(id)
}
