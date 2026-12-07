package alsistemas.alstudio

fun main() {
    for (style in DocumentaryStyle.entries) for (person in DocumentaryPerson.entries) {
        val prompt = DocumentaryNarrationPolicy.instruction(DocumentaryOptions(style, person))
        check(style.guidance in prompt && person.guidance in prompt)
        check("Não invente fatos" in prompt && "incertezas" in prompt && "até 4000 caracteres" in prompt)
    }
    check(DocumentaryOptions() == DocumentaryOptions(DocumentaryStyle.CYCLING, DocumentaryPerson.FIRST))
    check(!DocumentaryNarrationPolicy.valid(" \n "))
    check(DocumentaryNarrationPolicy.valid("a".repeat(4000)))
    check(!DocumentaryNarrationPolicy.valid("a".repeat(4001)))
    val original = "Pedalei 35 km e talvez chova."
    val proposal = DocumentaryNarrationPolicy.Proposal(original, "Depois de 35 km de pedalada, talvez chova.")
    check(proposal.canApply(original))
    check(!proposal.canApply("Outro roteiro"))
    check(!DocumentaryNarrationPolicy.Proposal(original, "").canApply(original))
    println("OK: 6 combinações, limites, conteúdo do prompt e proteção de rascunho")
}
