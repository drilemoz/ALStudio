package alsistemas.alstudio

internal data class ExportChannelDestination(val accountId: String, val channelId: String, val profileName: String, val brandName: String)
internal data class FacebookExportDestination(val accountId: String, val profile: StatsProfile, val brandName: String)
internal object ExportChannelHandoffRules {
    fun facebookDestinations(brands: List<StatsBrand>): List<FacebookExportDestination> = brands.mapNotNull { account ->
        val profile = account.profiles[StatsPlatform.FACEBOOK] ?: return@mapNotNull null
        if (profile.name.isBlank() || !StatsProfileRules.validUrl(profile.platform, profile.url)) return@mapNotNull null
        val root = brands.firstOrNull { it.id == account.rootId && it.parentId == null } ?: return@mapNotNull null
        FacebookExportDestination(account.id, profile, root.name)
    }.sortedWith(compareBy({ it.brandName.lowercase() }, { it.profile.name.lowercase() }, { it.accountId }))

    fun destinations(brands: List<StatsBrand>): List<ExportChannelDestination> = brands.mapNotNull { account ->
        val profile = account.profiles[StatsPlatform.YOUTUBE] ?: return@mapNotNull null
        val channel = profile.youtubeChannelId ?: return@mapNotNull null
        if (!ChannelUploadAuthorizationRules.eligible(channel, true, true)) return@mapNotNull null
        val root = brands.firstOrNull { it.id == account.rootId && it.parentId == null } ?: return@mapNotNull null
        ExportChannelDestination(account.id, channel, profile.name, root.name)
    }.filter { it.profileName.isNotBlank() }.groupBy { it.channelId }.values.mapNotNull { it.singleOrNull() }
        .sortedWith(compareBy({ it.brandName.lowercase() }, { it.profileName.lowercase() }, { it.accountId }))

    // Preserve project text, even if invalid for YouTube: the existing review requires correction.
    fun title(projectTitle: String, exportName: String): String = projectTitle.takeIf { it.isNotBlank() && it != "Meu vídeo" }
        ?: exportName.trim().removeSuffix(".mp4")
}
