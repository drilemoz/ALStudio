package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class LibraryStatisticsRulesTest {
    private fun row(id: String="1", filename: String="song.MP3", artist: String="Artist", album: String="Album", year: String="1999", duration: Long=180000, size: Long=1000, missing: Boolean=false) = StatisticsTrack(id,filename,artist,album,year,duration,size,missing)
    private fun stats(vararg rows: StatisticsTrack) = LibraryStatisticsRules.summarize(rows.toList(),2027)
    @Test fun empty() { val s=stats(); assertEquals(0,s.total); assertEquals(0L,s.bytes); assertTrue(s.formats.isEmpty()) }
    @Test fun sumAndDeduplicate() { val s=stats(row(),row(),row("2",duration=120000,size=3000)); assertEquals(2,s.total); assertEquals(4000L,s.bytes); assertEquals(300000L,s.durationMs) }
    @Test fun missingNumericValues() { val s=stats(row(size=-1,duration=0)); assertEquals(0L,s.bytes); assertEquals(1,s.unknownSize); assertEquals(1,s.unknownDuration) }
    @Test fun sumSaturates() { val s=stats(row(size=Long.MAX_VALUE,duration=Long.MAX_VALUE),row("2")); assertEquals(Long.MAX_VALUE,s.bytes); assertEquals(Long.MAX_VALUE,s.durationMs) }
    @Test fun formatsFromExtension() { val s=stats(row(),row("2",filename="file.mp3"),row("3",filename="no_extension")); assertEquals(listOf(StatisticsBucket("MP3",2),StatisticsBucket("Desconhecido",1)),s.formats) }
    @Test fun decadeUnknownAndFuture() { val s=stats(row(),row("2",year="2000"),row("3",year=""),row("4",year="2099")); assertEquals(listOf(StatisticsBucket("Década de 1990",1),StatisticsBucket("Década de 2000",1),StatisticsBucket("Desconhecido",2)),s.decades) }
    @Test fun artistsAndAlbums() { val s=stats(row(),row("2",artist="Other"),row("3",year="2001"),row("4",missing=true),row("5",album="")); assertEquals(2,s.artistCount); assertEquals(3,s.albumCount); assertEquals(1,s.unknownArtist); assertEquals(2,s.unknownAlbum); assertEquals(StatisticsBucket("Artist",3),s.artists.first()) }
    @Test fun noSilentMerge() { val s=stats(row(),row("2",artist="ARTIST")); assertEquals(2,s.artistCount); assertEquals(2,s.albumCount) }
    @Test fun technicalUnknowns() { val s=LibraryStatisticsRules.technical(listOf(null,AudioProfile("audio/flac",null,44100,2),AudioProfile("audio/mpeg",320000,44100,2))); assertEquals(3,s.total); assertEquals(2,s.readable); assertEquals(2,s.bitrates.first().count); assertEquals(StatisticsBucket("44100 Hz",2),s.sampleRates.first()); assertEquals(3,s.compression.sumOf{it.count}) }
    @Test fun bitrateBoundaries() { val s=LibraryStatisticsRules.technical(listOf(127999,128000,255999,256000,319999,320000,999999,1000000,0).map { AudioProfile("audio/mpeg",it,null,null) }); assertEquals(9,s.bitrates.sumOf{it.count}); assertEquals(2,s.bitrates.first{it.label=="128–255 kbps"}.count); assertEquals(2,s.bitrates.first{it.label=="320–999 kbps"}.count); assertEquals(1,s.bitrates.first{it.label=="Desconhecido"}.count) }
    @Test fun unknownCodecNotLossless() { val s=LibraryStatisticsRules.technical(listOf(AudioProfile("audio/unknown",1,0,-1))); assertEquals(StatisticsBucket("Desconhecido",1),s.compression.single()); assertEquals(StatisticsBucket("Desconhecido",1),s.sampleRates.single()); assertEquals(StatisticsBucket("Desconhecido",1),s.channels.single()) }
    @Test fun fiveThousandTracks() { val s=LibraryStatisticsRules.summarize((0 until 5000).map{row("$it",artist="Artist ${it%10}")},2027); assertEquals(5000,s.total); assertEquals(5000000L,s.bytes); assertEquals(10,s.artistCount); assertEquals(5000,s.formats.sumOf{it.count}); assertEquals(5000,s.artists.sumOf{it.count}); assertEquals(5000,s.albums.sumOf{it.count}) }
}
