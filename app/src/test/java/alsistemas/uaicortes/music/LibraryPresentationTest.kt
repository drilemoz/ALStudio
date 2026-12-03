package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class LibraryPresentationTest {
    private data class Track(val title: String, val artist: String, val album: String, val file: String, val modified: Long)
    private fun cmp(order: LibraryOrder) = libraryComparator<Track>(order,{it.title},{it.artist},{it.album},{it.file},{it.modified})
    private val a = Track("Água","Zeca","B","02.mp3",10)
    private val b = Track("Bola","Ana","A","01.mp3",20)
    private val c = Track("Amor","Ana","","03.mp3",30)
    private val tracks = listOf(a,b,c)
    @Test fun artistsAndTitleTie() { assertEquals(listOf(c,b,a),tracks.sortedWith(cmp(LibraryOrder.ARTIST))) }
    @Test fun accentedTitle() { assertEquals(listOf(a,c,b),tracks.sortedWith(cmp(LibraryOrder.TITLE))) }
    @Test fun missingAlbumLast() { assertEquals(listOf(b,a,c),tracks.sortedWith(cmp(LibraryOrder.ALBUM))) }
    @Test fun filename() { assertEquals(listOf(b,a,c),tracks.sortedWith(cmp(LibraryOrder.FILE))) }
    @Test fun newestFirst() { assertEquals(listOf(c,b,a),tracks.sortedWith(cmp(LibraryOrder.MODIFIED))) }
    @Test fun thousandTracks() { val many=(1..1000).map { a.copy(file="$it.mp3",modified=it.toLong()) }; assertEquals(many.reversed(),many.sortedWith(cmp(LibraryOrder.MODIFIED))) }
}
