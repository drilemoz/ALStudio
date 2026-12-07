package alsistemas.alstudio

fun main() {
    data class Media(val id: String, val name: String, val bytes: Long)
    val a = Media("a.png", "Árvore", 1)
    val b = Media("b.png", "Logo", 3)
    val c = Media("c.mp4", "Vídeo", 2)
    val all = listOf(c, b, a)
    val metadata = mapOf(a.id to OverlayLibraryMetadata(true, "Marca d'água", 100), b.id to OverlayLibraryMetadata(false, "Marca d'agua", 200))
    fun select(query: String = "", filter: OverlayLibraryFilter = OverlayLibraryFilter.ALL, category: String? = null,
        order: OverlayLibraryOrder = OverlayLibraryOrder.IMPORTED) = OverlayLibraryOrganization.select(all, { it.id }, { it.name }, { it.bytes }, metadata, query, filter, category, order)
    check(select() == all)
    check(select("arvore") == listOf(a))
    check(select("MARCA D'AGUA") == listOf(b, a))
    check(select("c.mp4") == listOf(c))
    check(select(filter = OverlayLibraryFilter.FAVORITES, category = "marca d'agua") == listOf(a))
    check(select(category = "") == listOf(c))
    check(select(filter = OverlayLibraryFilter.RECENT) == listOf(b, a))
    check(select(order = OverlayLibraryOrder.NAME) == listOf(a, b, c))
    check(select(order = OverlayLibraryOrder.SIZE) == listOf(b, c, a))
    check(select(order = OverlayLibraryOrder.RECENT) == listOf(b, a, c))
    check(select("inexistente").isEmpty())
    check(OverlayLibraryOrganization.categories(metadata.values).size == 1)
    check(OverlayLibraryOrganization.cleanCategory("  Logos  ") == "Logos")
    check(runCatching { OverlayLibraryOrganization.cleanCategory("x".repeat(61)) }.isFailure)
    println("OK: 14 verificações de organização, busca, filtros e ordenação")
}
