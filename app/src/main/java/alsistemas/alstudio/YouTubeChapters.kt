package alsistemas.alstudio

/** Gera capítulos a partir dos cortes efetivos, em segundos inteiros. */
internal object YouTubeChapters {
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
