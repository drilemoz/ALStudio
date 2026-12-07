package alsistemas.alstudio

/** Gera capítulos a partir dos cortes efetivos, em segundos inteiros. */
internal object YouTubeChapters {
    /** Validates editable chapter text against the current project duration. */
    fun validationError(text: String, durationMs: Long): String? {
        val lines = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.size < 3) return "Informe pelo menos três capítulos."
        val pattern = Regex("^([0-9]{1,7}):([0-5][0-9])(?::([0-5][0-9]))?\\s+(.+)$")
        var previous = -1L
        for ((index, line) in lines.withIndex()) {
            val match = pattern.matchEntire(line) ?: return "Linha ${index + 1}: use MM:SS Título ou H:MM:SS Título."
            val first = match.groupValues[1].toLong()
            val second = match.groupValues[2].toLong()
            val third = match.groupValues[3]
            val time = if (third.isEmpty()) first * 60 + second else first * 3600 + second * 60 + third.toLong()
            if (index == 0 && time != 0L) return "O primeiro capítulo deve começar em 00:00."
            if (index > 0 && time - previous < 10L) return "Linha ${index + 1}: mantenha a ordem e o intervalo mínimo de 10 segundos."
            if (durationMs / 1000L - time < 10L) return "Linha ${index + 1}: deixe pelo menos 10 segundos até o fim do vídeo."
            previous = time
        }
        return null
    }

    fun generate(clips: List<Pair<String, Long>>): List<String> {
        var elapsed = 0L
        val totalSeconds = clips.sumOf { it.second.coerceAtLeast(1L) } / 1000L
        val chapters = mutableListOf<Pair<Long, String>>()
        clips.forEachIndexed { index, (title, duration) ->
            val second = elapsed / 1000L
            if (index == 0 || (second - chapters.last().first >= 10L && totalSeconds - second >= 10L)) {
                val name = title.replace(Regex("[\\s\\p{Cntrl}]+"), " ").trim()
                    .replace(Regex("(?i)\\.(mp4|mov|mkv|webm|avi|3gp|jpg|jpeg|png|webp)$"), "")
                    .ifBlank { "Clipe ${index + 1}" }
                chapters += second to name
            }
            elapsed += duration.coerceAtLeast(1L)
        }
        if (chapters.size < 3) return emptyList()
        return chapters.map { (seconds, title) ->
            val hours = seconds / 3600
            val minutes = (seconds / 60) % 60
            val secs = (seconds % 60).toString().padStart(2, '0')
            val time = if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$secs"
                else "${minutes.toString().padStart(2, '0')}:$secs"
            "$time $title"
        }
    }
}
