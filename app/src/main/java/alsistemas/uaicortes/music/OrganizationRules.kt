package alsistemas.uaicortes.music

import java.util.Locale

/** Templates are parsed once; tag values are never interpreted as template syntax or paths. */
object OrganizationRules {
    const val DEFAULT_FOLDER = "{artista}/[{ano} - ]{album}"
    const val DEFAULT_NAME = "[{faixa} - ]{titulo}"
    const val MAX_TEMPLATE = 300
    val fields = listOf("artista", "album", "ano", "faixa", "titulo", "genero", "original")
    val presets = listOf(
        Triple("Artista / Ano - Álbum", DEFAULT_FOLDER, DEFAULT_NAME),
        Triple("Artista / Ano - Álbum / Artista - Música", DEFAULT_FOLDER, "[{artista} - ]{titulo}"),
        Triple("Artista / Ano - Álbum / Música", DEFAULT_FOLDER, "{titulo}"),
        Triple("Artista / Álbum", "{artista}/{album}", DEFAULT_NAME),
        Triple("Álbum", "{album}", DEFAULT_NAME),
        Triple("Gênero / Artista / Álbum", "{genero}/{artista}/{album}", DEFAULT_NAME),
        Triple("Artista - Música (sem pastas)", "", "[{artista} - ]{titulo}"),
        Triple("Música (sem pastas)", "", "{titulo}"),
        Triple("Nome original (sem pastas)", "", "{original}")
    )
    data class Values(val title: String, val artist: String, val album: String, val year: String, val track: String, val genre: String, val original: String) {
        fun field(key: String, folder: Boolean, optional: Boolean): String {
            val raw = when (key) {
                "titulo" -> title
                "artista" -> artist
                "album" -> album
                "ano" -> year.takeIf { it.matches(Regex("[0-9]{4}")) && it != "0000" }.orEmpty()
                "faixa" -> Rules.track(track)
                "genero" -> genre
                "original" -> original.substringBeforeLast('.')
                else -> error("Campo desconhecido: $key")
            }
            val value = sanitize(raw)
            if (value.isNotEmpty() || optional || !folder) return value
            return when (key) {
                "artista" -> "Artistas desconhecidos"
                "album" -> "Sem álbum"
                "genero" -> "Sem gênero"
                else -> ""
            }
        }
    }
    internal sealed interface Part {
        data class Literal(val value: String): Part
        data class Field(val key: String): Part
        data class Optional(val parts: List<Part>): Part
    }
    class Compiled internal constructor(private val folders: List<List<Part>>, private val name: List<Part>) {
        fun folderPath(values: Values): List<String> = folders.mapNotNull { segment ->
            val rendered = sanitize(render(segment, values, true))
            rendered.takeIf { it.isNotBlank() }?.let { safeSegment(it) }
        }
        fun filename(values: Values, edited: String? = null): String = safeFilename(values.original, edited ?: render(name, values, false))
    }
    fun compile(folder: String, name: String): Compiled {
        require(folder.length <= MAX_TEMPLATE && name.length <= MAX_TEMPLATE) { "Padrão muito longo (máximo de $MAX_TEMPLATE caracteres)." }
        require(name.isNotBlank()) { "Informe um padrão de nome." }
        require('/' !in name && '\\' !in name) { "O nome não pode conter separadores de pasta." }
        require('\\' !in folder) { "Use / para separar pastas." }
        val segments = if (folder.isBlank()) emptyList() else folder.split('/')
        require(segments.size <= 8) { "Use no máximo oito níveis de pastas." }
        require(segments.none { it.isBlank() || it.trim() in listOf(".", "..") }) { "Há uma pasta vazia ou inválida no padrão." }
        return Compiled(segments.map(::parse), parse(name))
    }
    private fun parse(text: String): List<Part> {
        var i = 0
        fun read(optional: Boolean): List<Part> {
            val parts = mutableListOf<Part>()
            val literal = StringBuilder()
            fun flush() { if (literal.isNotEmpty()) { parts.add(Part.Literal(literal.toString())); literal.clear() } }
            while (i < text.length) {
                when (val c = text[i++]) {
                    '{' -> {
                        flush(); val end = text.indexOf('}', i)
                        require(end >= 0) { "Campo sem fechamento: use {campo}." }
                        val key = text.substring(i, end); require(key in fields) { "Campo desconhecido: {$key}." }
                        parts.add(Part.Field(key)); i = end + 1
                    }
                    '[' -> { require(!optional) { "Trechos opcionais não podem ser aninhados." }; flush(); val group = read(true); require(group.any { it is Part.Field }) { "Trecho opcional precisa de um campo." }; parts.add(Part.Optional(group)) }
                    ']' -> { require(optional) { "Colchete sem abertura." }; flush(); return parts }
                    '}' -> throw IllegalArgumentException("Chave sem abertura.")
                    else -> { require(c !in ":*?\"<>|" && !c.isISOControl()) { "Caractere inválido no padrão." }; literal.append(c) }
                }
            }
            require(!optional) { "Trecho opcional sem fechamento." }; flush(); return parts
        }
        return read(false)
    }
    private fun render(parts: List<Part>, values: Values, folder: Boolean, optional: Boolean = false): String = buildString {
        parts.forEach { part -> when (part) {
            is Part.Literal -> append(part.value)
            is Part.Field -> append(values.field(part.key, folder, optional))
            is Part.Optional -> if (part.parts.filterIsInstance<Part.Field>().all { values.field(it.key, folder, true).isNotBlank() }) append(render(part.parts, values, folder, true))
        } }
    }
    private fun sanitize(value: String): String = value.replace(Regex("[\\p{Cntrl}/\\\\:*?\"<>|]"), " ")
        .replace(Regex("\\s+"), " ").trim().trim('.').trim()
    private fun truncate(value: String, maxBytes: Int): String {
        val out = StringBuilder(); var bytes = 0; var i = 0
        while (i < value.length) {
            val code = value.codePointAt(i); val s = String(Character.toChars(code)); val size = s.toByteArray(Charsets.UTF_8).size
            if (bytes + size > maxBytes) break
            out.append(s); bytes += size; i += Character.charCount(code)
        }
        return out.toString().trimEnd(' ', '.')
    }
    private fun safeSegment(value: String, maxBytes: Int = 240): String {
        var result = truncate(sanitize(value), maxBytes).ifBlank { "Sem informação" }
        if (result.substringBefore('.').uppercase(Locale.ROOT).matches(Regex("CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]"))) result = truncate("_$result", maxBytes)
        return result
    }
    fun safeFilename(original: String, proposed: String): String {
        val extension = original.substringAfterLast('.', "").takeIf { original.contains('.') && it.matches(Regex("[A-Za-z0-9]{1,16}")) }.orEmpty()
        val suffix = if (extension.isEmpty()) "" else ".$extension"
        val stem = if (suffix.isNotEmpty() && proposed.endsWith(suffix, true)) proposed.dropLast(suffix.length) else proposed
        val fallback = if (suffix.isEmpty()) original else original.dropLast(suffix.length)
        return safeSegment(sanitize(stem).ifBlank { sanitize(fallback) }, 240 - suffix.length) + suffix
    }
    fun isSafeComponent(value: String): Boolean = value.isNotBlank() && value !in listOf(".", "..") &&
        value.none { it == '/' || it == '\\' || it.isISOControl() || it in ":*?\"<>|" } && value.toByteArray(Charsets.UTF_8).size <= 255
    fun conflictKey(path: List<String>): String = path.joinToString("/") { java.text.Normalizer.normalize(it, java.text.Normalizer.Form.NFC).lowercase(Locale.ROOT) }
    fun conflicts(paths: List<List<String>>): Set<String> {
        val counts = paths.groupingBy(::conflictKey).eachCount()
        val conflicts = counts.filterValues { it > 1 }.keys.toMutableSet()
        // A proposed file cannot also be a parent directory of another proposed file.
        paths.forEach { path ->
            for (i in 1 until path.size) {
                val parent = conflictKey(path.take(i))
                if (parent in counts) { conflicts.add(parent); conflicts.add(conflictKey(path)) }
            }
        }
        return conflicts
    }
}
