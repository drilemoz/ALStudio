package alsistemas.alstudio

/** IDs persistidos, independentes do texto e da ordem de apresentação. */
internal object HomeShortcutPolicy {
    val defaults = listOf("audio", "voices", "narration", "video", "compilation", "music", "extract")
    fun order(raw: List<String>): List<String> = (raw.filter { it in defaults } + defaults).distinct()
    fun hidden(raw: Set<String>): Set<String> = raw.intersect(defaults.toSet())
    fun rows(raw: Int): Int = raw.coerceIn(1, 2)
    fun visible(order: List<String>, hidden: Set<String>, rows: Int, columns: Int = 4): List<String> =
        this.order(order).filterNot { it in hidden }.take(this.rows(rows) * columns.coerceAtLeast(2) - 1) + "more"
    fun move(order: List<String>, id: String, delta: Int): List<String> {
        val result = this.order(order).toMutableList()
        val index = result.indexOf(id)
        if (index < 0 || delta !in listOf(-1, 1)) return result
        val target = index + delta
        if (target in result.indices) { result.removeAt(index); result.add(target, id) }
        return result
    }
}
