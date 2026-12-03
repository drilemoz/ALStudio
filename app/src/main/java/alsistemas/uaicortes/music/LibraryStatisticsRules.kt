package alsistemas.uaicortes.music

import java.util.Locale

data class StatisticsTrack(val id: String, val filename: String, val artist: String, val album: String,
    val year: String, val duration: Long, val size: Long, val artistMissing: Boolean = false)
data class StatisticsBucket(val label: String, val count: Int)
data class LibraryStatistics(val total: Int, val bytes: Long, val durationMs: Long,
    val unknownSize: Int, val unknownDuration: Int, val artistCount: Int, val albumCount: Int,
    val formats: List<StatisticsBucket>, val decades: List<StatisticsBucket>,
    val artists: List<StatisticsBucket>, val albums: List<StatisticsBucket>, val unknownArtist: Int, val unknownAlbum: Int)
data class TechnicalStatistics(val total: Int, val readable: Int, val codecs: List<StatisticsBucket>,
    val bitrates: List<StatisticsBucket>, val sampleRates: List<StatisticsBucket>, val channels: List<StatisticsBucket>,
    val compression: List<StatisticsBucket>)

object LibraryStatisticsRules {
    const val UNKNOWN = "Desconhecido"
    private fun buckets(values: List<String>) = values.groupingBy { it }.eachCount().map { StatisticsBucket(it.key,it.value) }
        .sortedWith(compareByDescending<StatisticsBucket> { it.count }.thenBy { it.label })
    private fun sumPositive(values: List<Long>): Long = values.fold(0L) { total, n ->
        if(n <= 0) total else if(Long.MAX_VALUE - total < n) Long.MAX_VALUE else total+n
    }
    fun summarize(tracks: List<StatisticsTrack>, maxYear: Int): LibraryStatistics {
        val rows=tracks.distinctBy { it.id }
        val knownArtists=rows.filter { !it.artistMissing && it.artist.isNotBlank() }
        val knownAlbums=knownArtists.filter { it.album.isNotBlank() }
        val albumGroups=knownAlbums.groupingBy { Triple(it.artist.trim(),it.album.trim(),it.year.trim()) }.eachCount()
        val albumRows=albumGroups.map { (key,count) -> StatisticsBucket(listOf(key.first,key.second,key.third).filter { it.isNotBlank() }.joinToString(" · "),count) }
            .sortedWith(compareByDescending<StatisticsBucket> { it.count }.thenBy { it.label })
        val artists=buckets(knownArtists.map { it.artist.trim() })
        val decades=buckets(rows.map { row -> row.year.trim().toIntOrNull()?.takeIf { it in 1000..maxYear }?.let { "Década de ${it/10*10}" } ?: UNKNOWN })
            .sortedWith(compareBy<StatisticsBucket> { it.label == UNKNOWN }.thenBy { it.label })
        return LibraryStatistics(rows.size,sumPositive(rows.map { it.size }),sumPositive(rows.map { it.duration }),
            rows.count { it.size <= 0 },rows.count { it.duration <= 0 },artists.size,albumGroups.size,
            buckets(rows.map { it.filename.substringAfterLast('.', "").takeIf { ext -> ext.isNotBlank() }?.uppercase(Locale.ROOT) ?: UNKNOWN }),
            decades,artists,albumRows,rows.size-knownArtists.size,rows.size-knownAlbums.size)
    }
    fun technical(profiles: List<AudioProfile?>): TechnicalStatistics {
        val readable=profiles.count { it != null }
        return TechnicalStatistics(profiles.size,readable,
            buckets(profiles.map { it?.codec?.let(DuplicateQualityRules::codecLabel) ?: UNKNOWN }),
            buckets(profiles.map { p -> p?.bitrate?.takeIf { it > 0 }?.let { when { it < 128000 -> "Abaixo de 128 kbps"; it < 256000 -> "128–255 kbps"; it < 320000 -> "256–319 kbps"; it < 1000000 -> "320–999 kbps"; else -> "1.000 kbps ou mais" } } ?: UNKNOWN }),
            buckets(profiles.map { it?.sampleRate?.takeIf { n -> n > 0 }?.let { n -> "$n Hz" } ?: UNKNOWN }),
            buckets(profiles.map { it?.channels?.takeIf { n -> n > 0 }?.let { n -> "$n canais" } ?: UNKNOWN }),
            buckets(profiles.map { when { it?.lossless == true -> "Sem perdas / PCM"; it?.lossy == true -> "Com perdas"; else -> UNKNOWN } }))
    }
}
