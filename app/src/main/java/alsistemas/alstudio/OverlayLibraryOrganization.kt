package alsistemas.alstudio

import java.text.Normalizer
import java.util.Locale

internal data class OverlayLibraryMetadata(
    val favorite: Boolean = false,
    val category: String = "",
    val lastUsed: Long = 0L
)

internal enum class OverlayLibraryFilter(val label: String) {
    ALL("Todas"), FAVORITES("Favoritas"), RECENT("Recentes")
}

internal enum class OverlayLibraryOrder(val label: String) {
    IMPORTED("Importação"), NAME("Nome A–Z"), RECENT("Último uso"), SIZE("Tamanho ↓")
}

internal object OverlayLibraryOrganization {
    private val marks = Regex("\\p{M}+")
    fun normalized(value: String): String = marks.replace(
        Normalizer.normalize(value.trim(), Normalizer.Form.NFD), ""
    ).lowercase(Locale.ROOT)

    fun cleanCategory(value: String): String = value.trim().also {
        require(it.length <= 60 && it.none { char -> char.isISOControl() }) { "Categoria inválida (até 60 caracteres)" }
    }

    fun categories(metadata: Collection<OverlayLibraryMetadata>): List<String> = metadata
        .map { it.category }.filter { it.isNotBlank() }.sorted().distinctBy(::normalized).sortedBy(::normalized)

    fun <T> select(items: List<T>, id: (T) -> String, name: (T) -> String,
        size: (T) -> Long, metadata: Map<String, OverlayLibraryMetadata>, query: String,
        filter: OverlayLibraryFilter, category: String?, order: OverlayLibraryOrder): List<T> {
        fun meta(item: T) = metadata[id(item)] ?: OverlayLibraryMetadata()
        val term = normalized(query)
        val selected = items.filter { item ->
            val info = meta(item)
            (category == null || normalized(info.category) == normalized(category)) &&
                (term.isEmpty() || normalized(name(item)).contains(term) || normalized(info.category).contains(term) || id(item).contains(term, true)) &&
                when (filter) {
                    OverlayLibraryFilter.ALL -> true
                    OverlayLibraryFilter.FAVORITES -> info.favorite
                    OverlayLibraryFilter.RECENT -> info.lastUsed > 0L
                }
        }
        return when (if (filter == OverlayLibraryFilter.RECENT) OverlayLibraryOrder.RECENT else order) {
            OverlayLibraryOrder.IMPORTED -> selected
            OverlayLibraryOrder.NAME -> selected.sortedWith(compareBy<T> { normalized(name(it)) }.thenBy(id))
            OverlayLibraryOrder.RECENT -> selected.sortedWith(compareByDescending<T> { meta(it).lastUsed }.thenBy(id))
            OverlayLibraryOrder.SIZE -> selected.sortedWith(compareByDescending<T> { size(it) }.thenBy(id))
        }
    }
}
