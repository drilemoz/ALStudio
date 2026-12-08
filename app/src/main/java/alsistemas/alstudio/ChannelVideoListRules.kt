package alsistemas.alstudio

import java.text.Normalizer
import java.time.Instant
import java.util.Locale

internal enum class ChannelVideoSort(val label: String) {
    RECENT("Recentes"), OLDEST("Antigos"), VIEWS("Visualizações"), LIKES("Curtidas"), COMMENTS("Comentários"), DURATION("Duração")
}
internal enum class ChannelVideoFilter(val label: String) {
    ALL("Todos"), WITH_COMMENTS("Com comentários"), NO_COMMENTS("Sem comentários"), UNKNOWN_COMMENTS("Comentários indisponíveis"), LAST_7("Últimos 7 dias"), LAST_28("Últimos 28 dias")
}
internal object ChannelVideoListRules {
    const val PAGE_SIZE = 20
    private val combiningMarks = Regex("\\p{M}+")
    private fun normalized(text: String) = Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(combiningMarks, "").lowercase(Locale.ROOT)
    private fun time(v: YouTubeVideo): Long? = runCatching { Instant.parse(v.publishedAt).toEpochMilli() }.getOrNull()
    fun select(videos: List<YouTubeVideo>, query: String, sort: ChannelVideoSort, filter: ChannelVideoFilter, now: Long): List<YouTubeVideo> {
        val q = normalized(query.trim())
        val filtered = videos.filter { v ->
            (q.isEmpty() || normalized(v.title).contains(q) || normalized(v.description).contains(q) || normalized(v.id).contains(q)) && when (filter) {
                ChannelVideoFilter.ALL -> true
                ChannelVideoFilter.WITH_COMMENTS -> (v.comments ?: 0L) > 0
                ChannelVideoFilter.NO_COMMENTS -> v.comments == 0L
                ChannelVideoFilter.UNKNOWN_COMMENTS -> v.comments == null
                ChannelVideoFilter.LAST_7, ChannelVideoFilter.LAST_28 -> {
                    val days = if (filter == ChannelVideoFilter.LAST_7) 7 else 28
                    time(v)?.let { it in (now - days * 86_400_000L)..now } ?: false
                }
            }
        }
        val metric: (YouTubeVideo) -> Long? = when (sort) {
            ChannelVideoSort.RECENT, ChannelVideoSort.OLDEST -> ::time
            ChannelVideoSort.VIEWS -> { v -> v.views }
            ChannelVideoSort.LIKES -> { v -> v.likes }
            ChannelVideoSort.COMMENTS -> { v -> v.comments }
            ChannelVideoSort.DURATION -> { v -> v.durationSeconds }
        }
        return filtered.sortedWith(compareBy<YouTubeVideo> { metric(it) == null }
            .thenComparator { a, b ->
                if (sort == ChannelVideoSort.OLDEST) compareValues(metric(a), metric(b))
                else compareValues(metric(b), metric(a))
            }.thenBy { it.id })
    }
    fun pageCount(size: Int) = ((size.coerceAtLeast(0) + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)
    fun page(items: List<YouTubeVideo>, index: Int): List<YouTubeVideo> = items.drop(index.coerceIn(0, pageCount(items.size) - 1) * PAGE_SIZE).take(PAGE_SIZE)
    // Apenas apresentação: preserva o título original para pesquisa e detalhes.
    private val hashtag = Regex("(?<!\\S)#[\\p{L}\\p{N}_]+")
    fun compactTitle(video: YouTubeVideo): String = video.title.replace(hashtag, "").trim()
        .replace(Regex("\\s+"), " ").ifBlank { video.title.ifBlank { video.id } }
    fun compactCount(value: Long?): String {
        if (value == null) return "—"
        if (value < 1000) return value.toString()
        val (divisor, suffix) = when {
            value >= 1_000_000_000 -> 1_000_000_000.0 to "bi"
            value >= 1_000_000 -> 1_000_000.0 to "mi"
            else -> 1_000.0 to "mil"
        }
        // Trunca uma casa decimal para não exagerar contagens próximas do limite.
        val n = kotlin.math.floor(value / divisor * 10) / 10
        val number = java.text.DecimalFormat("0.#", java.text.DecimalFormatSymbols(Locale("pt", "BR"))).format(n)
        return "$number $suffix"
    }
    fun durationLabel(seconds: Long?): String = seconds?.takeIf { it >= 0 }?.let {
        val h = it / 3600; val m = it / 60 % 60; val s = it % 60
        if (h > 0) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s) else String.format(Locale.ROOT, "%d:%02d", m, s)
    } ?: "—"
}
