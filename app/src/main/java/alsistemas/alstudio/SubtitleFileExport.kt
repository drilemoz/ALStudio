package alsistemas.alstudio

/** Exporta uma cópia textual sem modificar o projeto nem os tempos originais. */
internal object SubtitleFileExport {
    enum class Format(val extension: String, val mimeType: String) {
        SRT("srt", "application/x-subrip"),
        TXT("txt", "text/plain");

        fun fileName(projectTitle: String): String {
            return baseName(projectTitle) + ".$extension"
        }
        fun hasExpectedExtension(name: String): Boolean = name.endsWith(".$extension", ignoreCase = true)
    }

    fun baseName(projectTitle: String): String {
            val clean = projectTitle.map { ch ->
                if (ch.isISOControl() || ch in "/\\:*?\"<>|") '_' else ch
            }.joinToString("").trim().trimEnd('.')
            val stem = clean.replace(Regex("(?i)(\\.(srt|txt))+$"), "")
            // Leave room for the extension on providers with a 255-byte filename limit.
            val base = StringBuilder()
            var bytes = 0
            for (codePoint in stem.codePoints().toArray()) {
                val part = String(Character.toChars(codePoint))
                bytes += part.toByteArray(Charsets.UTF_8).size
                if (bytes > 250) break
                base.append(part)
            }
            return base.toString().trim().trimEnd('.').ifBlank { "Meu vídeo" }
    }

    private fun time(ms: Long): String {
        val safe = ms.coerceAtLeast(0)
        val hours = safe / 3_600_000
        val minutes = (safe / 60_000) % 60
        val seconds = (safe / 1_000) % 60
        val millis = safe % 1_000
        return "%02d:%02d:%02d,%03d".format(java.util.Locale.ROOT, hours, minutes, seconds, millis)
    }

    /** O TXT inclui os mesmos blocos temporizados do SRT, para poder ser reimportado. */
    fun render(cues: List<SubtitleCue>): String {
        require(cues.size <= 20_000) { "Muitas legendas para exportar." }
        val sorted = cues.filter { it.text.isNotBlank() && it.endMs > it.startMs.coerceAtLeast(0L) }
            .sortedWith(compareBy<SubtitleCue> { it.startMs }.thenBy { it.id })
        var totalBytes = 0
        val content = buildString {
            sorted.forEachIndexed { index, cue ->
                val plain = cue.text.replace("\r\n", "\n").replace('\r', '\n')
                    .lineSequence().filter { it.isNotBlank() }.joinToString("\n").trim()
                val header = "${index + 1}\n${time(cue.startMs)} --> ${time(cue.endMs)}\n"
                require(plain.length <= 2_000_000) { "Arquivo de legendas muito grande." }
                val blockBytes = header.toByteArray(Charsets.UTF_8).size + plain.toByteArray(Charsets.UTF_8).size + 2
                require(blockBytes <= 2_000_000 - totalBytes) { "Arquivo de legendas muito grande." }
                totalBytes += blockBytes
                append(header).append(plain).append("\n\n")
            }
        }
        return content
    }
}
