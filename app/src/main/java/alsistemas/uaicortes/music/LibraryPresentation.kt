package alsistemas.uaicortes.music

import java.text.Collator
import java.util.Locale

internal enum class LibraryOrder(val label: String) {
    ARTIST("Artista"), TITLE("Título"), ALBUM("Álbum"), FILE("Nome do arquivo"), MODIFIED("Última modificação")
}

/** A stable tie-breaker avoids reshuffling equal titles on each recomposition. */
internal fun <T> libraryComparator(
    order: LibraryOrder,
    title: (T) -> String,
    artist: (T) -> String,
    album: (T) -> String,
    file: (T) -> String,
    modified: (T) -> Long
): Comparator<T> {
    val collator = Collator.getInstance(Locale.forLanguageTag("pt-BR")).apply { strength = Collator.PRIMARY }
    fun compareText(a: String, b: String): Int = when {
        a.isBlank() && b.isNotBlank() -> 1
        b.isBlank() && a.isNotBlank() -> -1
        else -> collator.compare(a, b)
    }
    return Comparator { a, b ->
        val first = when (order) {
            LibraryOrder.ARTIST -> compareText(artist(a), artist(b))
            LibraryOrder.TITLE -> compareText(title(a), title(b))
            LibraryOrder.ALBUM -> compareText(album(a), album(b))
            LibraryOrder.FILE -> compareText(file(a), file(b))
            LibraryOrder.MODIFIED -> modified(b).compareTo(modified(a))
        }
        if (first != 0) first else compareText(title(a), title(b)).takeIf { it != 0 }
            ?: compareText(artist(a), artist(b)).takeIf { it != 0 }
            ?: compareText(file(a), file(b))
    }
}
