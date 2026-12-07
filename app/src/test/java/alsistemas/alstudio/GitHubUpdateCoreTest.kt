package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class GitHubUpdateCoreTest {
    @Test fun comparesNumericVersionsInsteadOfLexicographic() {
        assertTrue(GitHubUpdateCore.newer("v0.1.100", "0.1.99"))
        assertFalse(GitHubUpdateCore.newer("v0.1.99", "0.1.100"))
        assertFalse(GitHubUpdateCore.newer("v0.1.100", "0.1.100"))
        assertFalse(GitHubUpdateCore.newer("invalid", "0.1.99"))
        assertTrue(GitHubUpdateCore.newer("v1.0.0", "0.99.999"))
    }

    @Test fun onlyAcceptsRepositoryPaths() {
        assertEquals("owner/repo", GitHubUpdateCore.normalizedRepository("https://github.com/owner/repo/"))
        assertNull(GitHubUpdateCore.normalizedRepository("https://example.com/owner/repo"))
        assertNull(GitHubUpdateCore.normalizedRepository("owner/repo/extra"))
        assertNull(GitHubUpdateCore.normalizedRepository("owner/../repo"))
    }

    @Test fun prereleasesAreIncludedAndHighestVersionWins() {
        val json = """[
            ${release("v0.1.100", true)},
            ${release("v0.1.101", true)}
        ]"""
        val selected = GitHubUpdateCore.parseReleases(json, "owner/repo", "0.1.99")
        assertEquals("0.1.101", selected?.version)
        assertTrue(selected?.apkName?.endsWith("universal.apk") == true)
    }

    @Test fun ignoresDraftsAndOldVersions() {
        val json = "[${release("v0.1.101", true, draft = true)},${release("v0.1.99", false)}]"
        assertNull(GitHubUpdateCore.parseReleases(json, "owner/repo", "0.1.100"))
    }

    @Test fun ignoresWrongAssetAndForeignHost() {
        val json = "[${release("v0.1.101", true).replace("https://github.com/owner/repo/releases/download", "https://evil.example/releases/download")}]"
        assertNull(GitHubUpdateCore.parseReleases(json, "owner/repo", "0.1.100"))
    }

    @Test fun parsesLargeReleaseBodyBeyondPreviousReaderLimit() {
        val raw = release("v0.1.186", true)
            .replace("\"body\":\"Nova versão\"", "\"body\":\"${"x".repeat(1_300_000)}\"")
        val found = GitHubUpdateCore.parseReleases("[$raw]", "owner/repo", "0.1.185")
        assertEquals("0.1.186", found?.version)
        assertEquals(1800, found?.notes?.length)
    }

    @Test fun keepsMissingDigestNullToForbidInternalDownload() {
        val withoutDigest = release("v0.1.102", false)
            .replace("\"digest\":\"sha256:${"a".repeat(64)}\",", "")
        val json = "[$withoutDigest]"
        val release = GitHubUpdateCore.parseReleases(json, "owner/repo", "0.1.100")
        assertNotNull(release)
        assertNull(release?.sha256)
    }

    @Test fun listsNotesFromSkippedVersionsNewestFirstAndCleansMarkdown() {
        val rows = listOf(release("v0.1.293", false), release("v0.1.295", false),
            release("v0.1.291", false), release("v0.1.294", false))
        val update = requireNotNull(GitHubUpdateCore.parseReleases(rows.joinToString(",", "[", "]"),
            "owner/repo", "0.1.291"))
        assertEquals(listOf("0.1.294", "0.1.293"), update.previousNotes.map { it.version })
        assertEquals("Novidades\n- Em vídeo", GitHubUpdateCore.displayNotes("# **Novidades**\n- Em vídeo"))
    }

    @Test fun respectsInstalledAndRuntimeAbi() {
        assertEquals("arm32", GitHubUpdateCore.preferredVariant(setOf("armeabi-v7a"), listOf("armeabi-v7a")))
        assertEquals("arm64", GitHubUpdateCore.preferredVariant(setOf("arm64-v8a"), listOf("arm64-v8a")))
        assertEquals("arm32", GitHubUpdateCore.preferredVariant(setOf("arm64-v8a", "armeabi-v7a"), listOf("armeabi-v7a")))
        assertEquals("x86_64", GitHubUpdateCore.preferredVariant(emptySet(), listOf("x86_64")))
        assertEquals("universal", GitHubUpdateCore.preferredVariant(emptySet(), emptyList()))
    }

    @Test fun selectsSpecificAssetRegardlessOfOrderAndFallsBack() {
        val universal = release("v0.1.400", false)
        val arm64 = universal.replace("universal.apk", "arm64.apk")
        val arm32 = universal.replace("universal.apk", "arm32.apk")
        val assets = org.json.JSONArray()
        for (raw in listOf(universal, arm32, arm64)) {
            assets.put(org.json.JSONObject(raw).getJSONArray("assets").getJSONObject(0))
        }
        val row = org.json.JSONObject(universal).put("assets", assets)
        val payload = org.json.JSONArray().put(row).toString()
        assertEquals("arm64", GitHubUpdateCore.parseReleases(payload, "owner/repo", "0.1.399", "arm64")?.variant)
        assertEquals("arm32", GitHubUpdateCore.parseReleases(payload, "owner/repo", "0.1.399", "arm32")?.variant)
        assertEquals("universal", GitHubUpdateCore.parseReleases(payload, "owner/repo", "0.1.399", "x86")?.variant)
        assets.getJSONObject(2).remove("digest")
        assertEquals("universal", GitHubUpdateCore.parseReleases(org.json.JSONArray().put(row).toString(), "owner/repo", "0.1.399", "arm64")?.variant)
    }

    private fun release(tag: String, prerelease: Boolean, draft: Boolean = false): String {
        val version = tag.removePrefix("v")
        val name = "ALStudio-v$version-universal.apk"
        return """{"tag_name":"$tag","prerelease":$prerelease,"draft":$draft,
            "body":"Nova versão", "assets":[{"name":"$name","state":"uploaded", "size":25000000,
            "digest":"sha256:${"a".repeat(64)}",
            "browser_download_url":"https://github.com/owner/repo/releases/download/$tag/$name"}]}"""
    }
}
