package alsistemas.alstudio

/** Lotes locais para roteiro livre. Nunca corta uma fala nem altera a fonte. */
internal object SubtitleNarrationCenterPolicy {
    data class Batch(val lines: List<NarrationSubtitleLine>) {
        val text = SubtitleNarrationReuse.assembled(lines, lines.map { it.id }.toSet())
        val startMs = lines.first().startMs
        val endMs = lines.maxOf { it.endMs }
        val canImport = SubtitleNarrationReuse.canImport(text) &&
            text.length <= StandaloneVoiceTextPolicy.MAX_CHARS
    }

    fun batches(source: List<NarrationSubtitleLine>, durationMs: Long): List<Batch> {
        val valid = SubtitleNarrationReuse.eligible(source.filter { it.endMs <= durationMs })
        val result = mutableListOf<Batch>()
        val current = mutableListOf<NarrationSubtitleLine>()
        var length = 0L
        fun flush() {
            if (current.isNotEmpty()) result += Batch(current.toList())
            current.clear()
            length = 0L
        }
        for (line in valid) {
            val size = line.text.trim().replace(Regex("\\s+"), " ").length.toLong()
            if (current.isNotEmpty() && (current.size >= SubtitleNarrationTimeline.MAX_SEGMENTS ||
                    length + 1 + size > SubtitleNarrationReuse.MAX_CHARACTERS)) flush()
            // Uma fala maior que o limite aparece isolada e indisponível, nunca é truncada.
            length += size + if (current.isEmpty()) 0L else 1L
            current += line
        }
        flush()
        return result
    }
}
