package alsistemas.alstudio

/** IDs persistidos, independentes do texto e da ordem de apresentação. */
internal object HomeShortcutPolicy {
    val defaults = listOf("audio", "voices", "video", "music")
    fun order(raw: List<String>): List<String> = (raw.filter { it in defaults } + defaults).distinct()
    fun hidden(raw: Set<String>): Set<String> = raw.intersect(defaults.toSet())
    // Quatro categorias no máximo; o catálogo tem acesso independente da grade.
    fun visible(order: List<String>, hidden: Set<String>): List<String> =
        this.order(order).filterNot { it in this.hidden(hidden) }
    fun move(order: List<String>, id: String, delta: Int): List<String> {
        val result = this.order(order).toMutableList()
        val index = result.indexOf(id)
        if (index < 0 || delta !in listOf(-1, 1)) return result
        val target = index + delta
        if (target in result.indices) { result.removeAt(index); result.add(target, id) }
        return result
    }
}
