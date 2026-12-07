package alsistemas.alstudio

import org.json.JSONArray

/** Pure release policy: GitHub Releases, including prereleases created by this project's CI. */
internal object GitHubUpdateCore {
    private val repositoryPattern = Regex("^[A-Za-z0-9_.-]{1,100}/[A-Za-z0-9_.-]{1,100}$")
    private val versionPattern = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)$")
    private val shaPattern = Regex("^sha256:([a-fA-F0-9]{64})$")
    const val MAX_APK_BYTES = 200L * 1024L * 1024L

    /** A resposta 206 precisa corresponder ao byte solicitado e ao tamanho da Release. */
    fun matchingContentRange(header: String?, start: Long, total: Long): Boolean {
        if (start <= 0L || total <= 0L) return false
        val match = Regex("^bytes (\\d+)-(\\d+)/(\\d+)$").matchEntire(header.orEmpty()) ?: return false
        val first = match.groupValues[1].toLongOrNull() ?: return false
        val last = match.groupValues[2].toLongOrNull() ?: return false
        val reportedTotal = match.groupValues[3].toLongOrNull() ?: return false
        return first == start && last >= first && last < total && reportedTotal == total
    }

    fun normalizedRepository(value: String): String? = value.trim().removePrefix("https://github.com/")
        .removeSuffix("/").takeIf { repositoryPattern.matches(it) &&
            !it.split('/').any { part -> part == "." || part == ".." } }

    fun versionParts(tag: String): List<Int>? {
        val match = versionPattern.matchEntire(tag.trim()) ?: return null
        return (1..3).map { match.groupValues[it].toIntOrNull() ?: return null }
    }

    fun newer(candidate: String, installed: String): Boolean {
        val a = versionParts(candidate) ?: return false
        val b = versionParts(installed) ?: return false
        for (i in 0..2) {
            if (a[i] != b[i]) return a[i] > b[i]
        }
        return false
    }

    private val abiVariants = mapOf("armeabi-v7a" to "arm32", "arm64-v8a" to "arm64",
        "x86" to "x86", "x86_64" to "x86_64")

    fun preferredVariant(installedAbis: Set<String>, runtimeAbis: List<String>): String {
        val knownInstalled = installedAbis.filter { it in abiVariants }
        val abi = if (knownInstalled.size == 1 && knownInstalled.first() in runtimeAbis)
            knownInstalled.first() else runtimeAbis.firstOrNull { it in abiVariants }
        return abiVariants[abi] ?: "universal"
    }

    fun parseReleases(payload: String, repository: String, installed: String,
                      preferredVariant: String = "universal"): GitHubUpdateRelease? {
        val repo = normalizedRepository(repository) ?: return null
        val entries = JSONArray(payload)
        var chosen: GitHubUpdateRelease? = null
        val availableNotes = mutableMapOf<String, GitHubReleaseNote>()
        for (i in 0 until entries.length().coerceAtMost(100)) {
            val entry = entries.optJSONObject(i) ?: continue
            if (entry.optBoolean("draft", false)) continue
            val tag = entry.optString("tag_name")
            if (!newer(tag, installed)) continue
            val version = tag.removePrefix("v")
            val variants = listOf(preferredVariant, "universal").filter {
                it == "universal" || it in abiVariants.values
            }.distinct()
            val assets = entry.optJSONArray("assets") ?: continue
            var bestAsset: GitHubUpdateRelease? = null
            for (variant in variants) {
              val name = "ALStudio-v$version-$variant.apk"
              val expectedUrl = "https://github.com/$repo/releases/download/$tag/$name"
              for (j in 0 until assets.length()) {
                val asset = assets.optJSONObject(j) ?: continue
                val url = asset.optString("browser_download_url")
                if (asset.optString("name") != name || !url.equals(expectedUrl, ignoreCase = true)) continue
                val size = asset.optLong("size", -1L)
                if (size <= 0L || size > MAX_APK_BYTES || asset.optString("state") != "uploaded") continue
                val hash = shaPattern.matchEntire(asset.optString("digest"))?.groupValues?.get(1)?.lowercase()
                val releaseUrl = "https://github.com/$repo/releases/tag/$tag"
                val release = GitHubUpdateRelease(version, name, url, releaseUrl,
                    entry.optString("body").take(1800), size, hash)
                if (bestAsset == null || (bestAsset.sha256 == null && release.sha256 != null))
                    bestAsset = release
              }
            }
            val release = bestAsset ?: continue
            if (release.notes.isNotBlank()) availableNotes.putIfAbsent(version,
                GitHubReleaseNote(version, release.notes))
            if (chosen == null || newer(release.version, chosen.version)) chosen = release
        }
        val latest = chosen ?: return null
        val previous = availableNotes.values.filter { newer(latest.version, it.version) }
            .sortedWith(Comparator { a, b -> when {
                newer(a.version, b.version) -> -1
                newer(b.version, a.version) -> 1
                else -> 0
            } }).take(8)
        return latest.copy(previousNotes = previous)
    }

    fun displayNotes(raw: String): String = raw.lineSequence().map { line ->
        line.trim().removePrefix("#").trimStart('#', ' ').replace("**", "").replace("`", "")
    }.filter { it.isNotBlank() }.take(14).joinToString("\n")
}

internal data class GitHubReleaseNote(val version: String, val notes: String)

internal data class GitHubUpdateRelease(
    val version: String,
    val apkName: String,
    val apkUrl: String,
    val releaseUrl: String,
    val notes: String,
    val size: Long,
    val sha256: String?,
    val previousNotes: List<GitHubReleaseNote> = emptyList()
) {
    val variant: String get() = apkName.removeSuffix(".apk").substringAfterLast('-')
}
