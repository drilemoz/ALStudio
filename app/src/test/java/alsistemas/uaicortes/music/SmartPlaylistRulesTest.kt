package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class SmartPlaylistRulesTest {
    private val now=SmartPlaylistRules.RECENT_MS*3
    private fun row(n:Int, artist:String="Artista", genre:String="Rock", year:String="1995", extension:String="FLAC", firstSeen:Long=now, missing:Boolean=false) = SmartTrack(SavedTrack("content://local/document/$n","Música $n",artist),"Faixa.$extension",year,genre,missing,firstSeen)
    private fun rule(kind:SmartKind,value:String="")=SmartPlaylist("1","Lista",kind,value)
    private fun selected(kind:SmartKind, value:String, rows:List<SmartTrack>, favorites:Set<String> = emptySet(), profiles:Map<String,AudioProfile?> = emptyMap())=SmartPlaylistRules.select(SmartPlaylistRules.validate(rule(kind,value)),rows,favorites,profiles,now)
    @Test fun artistExactIgnoringCaseAndSpace() { val a=row(1," Artista "); assertEquals(listOf(a.track),selected(SmartKind.ARTIST,"artista",listOf(a,row(2,"Artista 2"),row(3,missing=true)))) }
    @Test fun genreExact() { val a=row(1); assertEquals(listOf(a.track),selected(SmartKind.GENRE,"rock",listOf(a,row(2,genre="Hard Rock"),row(3,genre="")))) }
    @Test fun decadeBoundaries() { val a=row(1,year="1990"); val b=row(2,year="1999"); assertEquals(listOf(a.track,b.track),selected(SmartKind.DECADE,"1990",listOf(a,b,row(3,year="2000"),row(4,year=""),row(5,year="1995-01")))) }
    @Test fun extensionNotCodec() { val a=row(1); assertEquals(listOf(a.track),selected(SmartKind.FORMAT,".flac",listOf(a,row(2,extension="mp3")))) }
    @Test fun favoritesUpdate() { val a=row(1); val b=row(2); val rows=listOf(a,b); assertEquals(listOf(a.track),selected(SmartKind.FAVORITES,"",rows,setOf(a.track.id))); assertEquals(listOf(b.track),selected(SmartKind.FAVORITES,"",rows,setOf(b.track.id))) }
    @Test fun recentBounds() { val a=row(1,firstSeen=now-SmartPlaylistRules.RECENT_MS); val b=row(2,firstSeen=now); assertEquals(listOf(a.track,b.track),selected(SmartKind.RECENT,"",listOf(a,b,row(3,firstSeen=0),row(4,firstSeen=now+1),row(5,firstSeen=now-SmartPlaylistRules.RECENT_MS-1)))) }
    @Test fun baselineAndRescan() { assertEquals(0L,SmartPlaylistRules.firstSeen(null,false,now)); assertEquals(0L,SmartPlaylistRules.firstSeen(0L,true,now)); assertEquals(now,SmartPlaylistRules.firstSeen(null,true,now)); assertEquals(now-1,SmartPlaylistRules.firstSeen(now-1,true,now)) }
    @Test fun technicalDoesNotInferFromExtension() { val a=row(1); val b=row(2,extension="m4a"); val c=row(3); val profiles=mapOf(a.track.id to null,b.track.id to AudioProfile("audio/alac",null,null,null),c.track.id to AudioProfile("audio/mpeg",320000,44100,2)); assertEquals(listOf(b.track),selected(SmartKind.LOSSLESS,"",listOf(a,b,c),profiles=profiles)) }
    @Test fun bitrateUnknownAndBoundary() { val a=row(1); val b=row(2); val c=row(3); val d=row(4); val profiles=mapOf(a.track.id to AudioProfile("audio/mpeg",320000,44100,2),b.track.id to AudioProfile("audio/mpeg",319999,44100,2),c.track.id to AudioProfile("audio/flac",null,44100,2)); assertEquals(listOf(a.track),selected(SmartKind.BITRATE,"320",listOf(a,b,c,d),profiles=profiles)) }
    @Test fun rejectsRemoteAndDuplicates() { val a=row(1); val b=row(2).copy(track=SavedTrack("https://example.org/audio","Remote")); assertEquals(listOf(a.track),selected(SmartKind.GENRE,"rock",listOf(a,a,b))) }
    @Test fun validation() { listOf(rule(SmartKind.DECADE,"1995"),rule(SmartKind.BITRATE,"0"),rule(SmartKind.ARTIST," "),rule(SmartKind.FORMAT,"../mp3"),rule(SmartKind.FAVORITES,"a")).forEach { assertTrue(runCatching { SmartPlaylistRules.validate(it) }.isFailure) } }
    @Test fun uniqueAndBoundedRules() { val a=rule(SmartKind.FAVORITES); assertTrue(runCatching { SmartPlaylistRules.validateAll(listOf(a,a.copy(id="2",name=" lista "))) }.isFailure); assertTrue(runCatching { SmartPlaylistRules.validateAll((1..51).map { a.copy(id="$it",name="Lista $it") }) }.isFailure) }
    @Test fun dynamicLibraryFiveThousand() { val rows=(1..5000).map { row(it,genre=if(it%2==0) "Rock" else "Jazz") }; assertEquals(2500,selected(SmartKind.GENRE,"Rock",rows).size); assertEquals(2499,selected(SmartKind.GENRE,"Rock",rows.dropLast(1)).size) }
    @Test fun queueLimitIsSeparateFromMatching() { val rows=(1..10001).map { row(it) }; assertEquals(10001,selected(SmartKind.GENRE,"Rock",rows).size); assertEquals(10000,selected(SmartKind.GENRE,"Rock",rows).take(PlaylistRules.MAX_TRACKS).size) }
}
