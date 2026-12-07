package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class OverlayLibraryOrganizationTest {
    @Test fun searchAndFiltersComposeWithoutChangingIds() {
        val entries = listOf("hash1.png", "hash2.png", "hash3.mp4")
        val names = mapOf(entries[0] to "Árvore", entries[1] to "Marca", entries[2] to "Vídeo")
        val meta = mapOf(entries[0] to OverlayLibraryMetadata(true, "Logótipo", 10), entries[1] to OverlayLibraryMetadata(false, "Logotipo", 20))
        fun select(query: String = "", filter: OverlayLibraryFilter = OverlayLibraryFilter.ALL, category: String? = null,
            order: OverlayLibraryOrder = OverlayLibraryOrder.IMPORTED) = OverlayLibraryOrganization.select(entries, { it }, { names.getValue(it) }, { 1L }, meta, query, filter, category, order)
        assertEquals(listOf(entries[0]), select("arvore", OverlayLibraryFilter.FAVORITES, "logotipo"))
        assertEquals(listOf(entries[1], entries[0]), select(filter = OverlayLibraryFilter.RECENT))
        assertEquals(listOf(entries[2]), select(category = ""))
        assertEquals(1, OverlayLibraryOrganization.categories(meta.values).size)
        assertEquals(entries, select(order = OverlayLibraryOrder.NAME))
        assertTrue(select("ausente").isEmpty())
    }
}
