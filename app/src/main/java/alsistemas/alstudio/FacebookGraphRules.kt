package alsistemas.alstudio

internal object FacebookGraphRules {
    const val VERSION = "v26.0" // Explicit supported version, not an unversioned endpoint.
    fun pageId(raw: String): String = raw.trim().also { require(it.matches(Regex("[0-9]{1,30}"))) { "Informe o ID numérico da Página." } }
    fun token(raw: String): String = raw.trim().also { require(it.length in 20..4096 && it.all { c -> c in 'A'..'Z' || c in 'a'..'z' || c in '0'..'9' || c in "-_." }) { "Token de Página inválido." } }
    fun count(raw: String?): Long? = raw?.takeIf { it.matches(Regex("[0-9]{1,19}")) }?.toLongOrNull()
    fun period(days: Int): String = when (days) { 7 -> "week"; 28 -> "days_28"; else -> error("Período inválido.") }
}
