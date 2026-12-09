package alsistemas.alstudio

import java.text.Normalizer
import java.util.Locale

internal object VoiceCloneCatalogPolicy {
    private fun normalize(text: String) = Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).trim()

    fun matches(name: String, engine: String, query: String): Boolean {
        val haystack = normalize("$name $engine")
        return normalize(query).split(Regex("\\s+")).all { it in haystack }
    }

    fun validName(input: String): String = input.trim().also {
        require(it.length in 1..60 && it.none(Char::isISOControl)) { "Informe um nome válido de até 60 caracteres." }
    }
}
