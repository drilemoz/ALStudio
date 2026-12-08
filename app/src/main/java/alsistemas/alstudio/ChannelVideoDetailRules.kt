package alsistemas.alstudio

internal data class ChannelVideoObservation(val time: Long, val video: YouTubeVideo)

/** Display only original cumulative observations; never infer period totals or missing counts. */
internal object ChannelVideoDetailRules {
    fun observation(round: YouTubeVideoRound, channelId: String, videoId: String, now: Long): ChannelVideoObservation? {
        if (!YouTubeVideoRules.validChannel(channelId) || !YouTubeVideoRules.validId(videoId) ||
            round.channelId != channelId || !YouTubeHistoryRules.fresh(round.time, now)) return null
        val video = round.videos.singleOrNull { it.id == videoId } ?: return null
        return ChannelVideoObservation(round.time, video)
    }

    fun history(rounds: List<YouTubeVideoRound>, channelId: String, videoId: String, now: Long): List<ChannelVideoObservation> =
        rounds.mapNotNull { observation(it, channelId, videoId, now) }
            .groupBy { it.time }.values.mapNotNull { sameTime -> sameTime.distinct().singleOrNull() }
            .sortedByDescending { it.time }.take(YouTubeVideoRules.MAX_ROUNDS)

    fun watchUrl(videoId: String): String? = if (YouTubeVideoRules.validId(videoId)) "https://www.youtube.com/watch?v=$videoId" else null
}
