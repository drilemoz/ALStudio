package alsistemas.uaicortes.music

object Rules {
    val extensions = setOf("mp3", "flac", "m4a", "aac", "ogg", "opus", "wav", "wma", "aiff", "alac", "amr", "mka")
    fun clean(value: String, fallback: String): String = value.replace(Regex("[\\p{Cntrl}/\\\\:*?\"<>|]"), " ")
        .replace(Regex("\\s+"), " ").trim().trim('.').trim().take(100).trimEnd().ifBlank { fallback }
    fun year(value: String): String = Regex("(?<!\\d)(?:19|20)\\d{2}(?!\\d)").find(value)?.value.orEmpty()
    fun fileName(original: String, proposed: String): String {
        val ext = original.substringAfterLast('.', "")
        val stem = if (ext.isNotBlank() && proposed.endsWith(".$ext", true)) proposed.dropLast(ext.length + 1) else proposed
        return clean(stem, original.substringBeforeLast('.')) + if (ext.isNotBlank()) ".$ext" else ""
    }
    fun artist(value: String) = clean(value, "Artistas desconhecidos")
    fun album(value: String, year: String): String = listOf(year(year), clean(value, "Sem álbum")).filter { it.isNotBlank() }.joinToString(" - ")
    fun track(value: String) = value.substringBefore('/').trim().toIntOrNull()?.takeIf { it > 0 }?.toString()?.padStart(2, '0').orEmpty()
    fun name(title: String, artist: String, track: String, pattern: String): String = when (pattern) {
        "Artista - Música" -> listOf(artist, title).filter { it.isNotBlank() }.joinToString(" - ")
        "Faixa - Música" -> listOf(track(track), title).filter { it.isNotBlank() }.joinToString(" - ")
        else -> title
    }
    fun abi(abis: List<String>): String = abis.firstOrNull { it == "arm64-v8a" || it == "armeabi-v7a" } ?: "universal"
}
