package alsistemas.alstudio

/** Formato pequeno, versionado, sem roteiro, voz, mídia ou credenciais. */
internal object NarrationGuideCodec {
    fun encode(session: NarrationGuideSession): String = listOf("1", session.step.name,
        if (session.guided) "1" else "0",
        session.reviewed.sortedBy { it.ordinal }.joinToString(",") { it.name },
        session.skipped.sortedBy { it.ordinal }.joinToString(",") { it.name }).joinToString("|")

    fun decode(id: String, raw: String): NarrationGuideSession {
        require(id.isNotBlank() && raw.length <= 256)
        val fields = raw.split('|')
        require(fields.size == 5 && fields[0] == "1" && fields[2] in listOf("0", "1"))
        fun parse(value: String): Set<NarrationGuideStep> {
            if (value.isEmpty()) return emptySet()
            val entries = value.split(',').map { NarrationGuideStep.valueOf(it) }
            require(entries.size == entries.distinct().size)
            return entries.toSet()
        }
        val reviewed = parse(fields[3]); val skipped = parse(fields[4])
        require(reviewed.intersect(skipped).isEmpty() && skipped.all { it.optional })
        return NarrationGuideSession(id, NarrationGuideStep.valueOf(fields[1]), fields[2] == "1", reviewed, skipped)
    }
}
