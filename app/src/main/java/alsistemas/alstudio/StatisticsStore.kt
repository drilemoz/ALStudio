package alsistemas.alstudio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Entrada manual cumulativa, não representa dado coletado por API. */
internal data class StatsSnapshot(val platform: StatsPlatform, val recordedAt: Long,
    val audience: Long?, val views: Long?, val brandId: String = StatsBrand.LEGACY_ID, val source: String = "manual")

internal class StatisticsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("statistics_manual_v1", Context.MODE_PRIVATE)
    fun load(): List<StatsSnapshot> {
        val array = JSONArray(prefs.getString("snapshots", "[]") ?: "[]")
        return List(array.length()) { index ->
            val row = array.getJSONObject(index)
            StatsSnapshot(StatsPlatform.valueOf(row.getString("platform")), row.getLong("recordedAt"),
                if (row.isNull("audience")) null else row.getLong("audience"),
                if (row.isNull("views")) null else row.getLong("views"),
                row.optString("brandId", StatsBrand.LEGACY_ID), row.optString("source", "manual"))
        }.also { rows -> require(rows.all { it.source in setOf("manual", "capture") && it.recordedAt > 0 && (it.audience ?: 0) >= 0 &&
            (it.views ?: 0) >= 0 && (it.audience != null || it.views != null) }) }
    }
    fun append(snapshot: StatsSnapshot): List<StatsSnapshot> {
        require(snapshot.source in setOf("manual", "capture") && snapshot.recordedAt > 0 && (snapshot.audience ?: 0) >= 0 && (snapshot.views ?: 0) >= 0 &&
            (snapshot.audience != null || snapshot.views != null))
        require(loadBrands().any { it.id == snapshot.brandId && snapshot.platform in it.platforms })
        val rows = (load() + snapshot).groupBy { it.brandId to it.platform }.values.flatMap { list ->
            list.sortedBy { it.recordedAt }.takeLast(60)
        }.sortedBy { it.recordedAt }
        val array = JSONArray()
        rows.forEach { row -> array.put(JSONObject().put("platform", row.platform.name)
            .put("brandId", row.brandId).put("source", row.source).put("recordedAt", row.recordedAt).put("audience", row.audience ?: JSONObject.NULL)
            .put("views", row.views ?: JSONObject.NULL)) }
        check(prefs.edit().putString("snapshots", array.toString()).commit())
        return rows
    }
    fun loadBrands(): List<StatsBrand> {
        val raw = prefs.getString("brands", null) ?: return listOf(StatsBrand(StatsBrand.LEGACY_ID, "Meus canais"))
        val array = JSONArray(raw)
        return List(array.length()) { index ->
            val row = array.getJSONObject(index)
            val profiles = row.getJSONArray("profiles")
            StatsBrand(row.getString("id"), row.getString("name"), List(profiles.length()) { i ->
                val p = profiles.getJSONObject(i)
                StatsProfile(StatsPlatform.valueOf(p.getString("platform")), p.getString("name"), p.getString("url"), p.optString("youtubeChannelId").takeIf { it.isNotBlank() })
            }.associateBy { it.platform }, row.optString("parentId").takeIf { it.isNotBlank() })
        }.also { brands ->
            require(brands.any { it.id == StatsBrand.LEGACY_ID } && brands.map { it.id }.distinct().size == brands.size)
            require(brands.all { b -> b.parentId == null || (b.profiles.size == 1 && brands.any { it.id == b.parentId && it.parentId == null }) })
            require(brands.all { b -> b.name.isNotBlank() && b.profiles.values.all { it.name.isNotBlank() && StatsProfileRules.validUrl(it.platform, it.url) && (it.youtubeChannelId == null || (it.platform == StatsPlatform.YOUTUBE && YouTubeApiRules.channel(it.youtubeChannelId)?.parameter == "id")) } })
        }
    }

    @Synchronized
    fun saveBrand(id: String?, name: String): List<StatsBrand> {
        val brands = loadBrands()
        val clean = name.trim()
        require(clean.isNotEmpty() && clean.length <= 80)
        require(brands.none { it.parentId == null && it.id != id && it.name.equals(clean, ignoreCase = true) }) { "Já existe uma marca com esse nome." }
        val updated = if (id == null) {
            require(brands.count { it.parentId == null } < 50) { "Limite de 50 marcas atingido." }
            brands + StatsBrand(java.util.UUID.randomUUID().toString(), clean)
        } else {
            require(brands.any { it.id == id && it.parentId == null })
            brands.map { if (it.id == id) it.copy(name = clean) else it }
        }
        return writeBrands(updated)
    }

    /** A secondary account uses its own existing storage namespace; no existing records are moved. */
    @Synchronized
    fun addAccount(rootId: String, profile: StatsProfile, verified: YouTubeConnection? = null): Pair<List<StatsBrand>, String> {
        val brands = loadBrands()
        require(brands.any { it.id == rootId && it.parentId == null })
        require(brands.count { it.parentId == rootId } < 50) { "Limite de 50 contas adicionais por marca." }
        require(verified == null || (profile.platform == StatsPlatform.YOUTUBE && YouTubeApiRules.channel(verified.id)?.parameter == "id"))
        val clean = profile.copy(name = profile.name.trim(), url = profile.url.trim().trimEnd('/'), youtubeChannelId = verified?.id)
        require(clean.name.isNotBlank() && clean.name.length <= 100 && StatsProfileRules.validUrl(clean.platform, clean.url)) { "Confira nome e link." }
        require(brands.none { it.profiles[clean.platform]?.let { existing -> StatsProfileRules.sameProfileUrl(existing.url, clean.url) ||
            (clean.platform == StatsPlatform.YOUTUBE && YouTubeApiRules.channel(existing.url) != null && YouTubeApiRules.channel(existing.url) == YouTubeApiRules.channel(clean.url)) } == true }) { "Conta já cadastrada." }
        require(verified == null || brands.none { b -> b.profiles[StatsPlatform.YOUTUBE]?.let { it.youtubeChannelId == verified.id || YouTubeApiRules.channel(it.url)?.value == verified.id } == true }) { "Canal já cadastrado." }
        val id = java.util.UUID.randomUUID().toString()
        return writeBrands(brands + StatsBrand(id, clean.name, mapOf(clean.platform to clean), rootId)) to id
    }

    @Synchronized
    fun saveProfile(brandId: String, profile: StatsProfile): List<StatsBrand> {
        val brands = loadBrands()
        val brand = brands.first { it.id == brandId }
        require(profile.platform in brand.platforms) { "Selecione a plataforma da conta." }
        val trimmed = profile.url.trim().trimEnd('/')
        val prior = brand.profiles[profile.platform]
        val clean = profile.copy(name = profile.name.trim(), url = trimmed,
            youtubeChannelId = prior?.takeIf { it.url == trimmed }?.youtubeChannelId)
        require(clean.name.isNotBlank() && clean.name.length <= 100 && StatsProfileRules.validUrl(clean.platform, clean.url)) { "Confira o nome e o link público da plataforma." }
        val old = brand.profiles[clean.platform]
        require(old == null || old.url == clean.url || (old.youtubeChannelId == null && load().none { it.brandId == brandId && it.platform == clean.platform }) ) { "Este perfil tem histórico. Adicione outra conta para não misturar históricos." }
        require(brands.none { it.id != brandId && it.profiles[clean.platform]?.url == clean.url }) { "Este link já está cadastrado em outra marca." }
        return writeBrands(brands.map { if (it.id == brandId) it.copy(name = if (it.parentId == null) it.name else clean.name, profiles = it.profiles + (clean.platform to clean)) else it })
    }

    // Explicit confirmation of a channel returned by the official test; atomic brand update.
    @Synchronized
    fun registerVerifiedYouTube(brandId: String, expected: StatsProfile?, connection: YouTubeConnection, url: String): List<StatsBrand> {
        require(YouTubeApiRules.channel(connection.id)?.parameter == "id")
        val brands = loadBrands()
        val brand = brands.first { it.id == brandId }
        require(StatsPlatform.YOUTUBE in brand.platforms)
        require(brand.profiles[StatsPlatform.YOUTUBE] == expected) { "Perfil alterado. Teste novamente." }
        require(expected?.youtubeChannelId == null || expected.youtubeChannelId == connection.id) { "Canal diferente do vínculo anterior." }
        val canonical = expected?.url ?: YouTubeApiRules.profileUrl(url)
        require(YouTubeApiRules.channel(canonical) != null) { "Link inválido." }
        if (expected != null) require(YouTubeApiRules.channel(expected.url) == YouTubeApiRules.channel(url) || YouTubeApiRules.channel(expected.url)?.value == connection.id) { "Teste o perfil já cadastrado para preservar o histórico." }
        require(brands.none { it.id != brandId && it.profiles[StatsPlatform.YOUTUBE]?.let { it.youtubeChannelId == connection.id || it.url == canonical || YouTubeApiRules.channel(it.url)?.value == connection.id } == true }) { "Canal já cadastrado em outra marca." }
        require(expected != null || load().none { it.brandId == brandId && it.platform == StatsPlatform.YOUTUBE }) { "Confirme primeiro o perfil dos registros manuais existentes." }
        val profile = StatsProfile(StatsPlatform.YOUTUBE, expected?.name ?: connection.title.take(100), canonical, connection.id)
        return writeBrands(brands.map { if (it.id == brandId) it.copy(profiles = it.profiles + (StatsPlatform.YOUTUBE to profile)) else it })
    }

    // User explicitly confirms the resolved channel ID. Preserve the original public URL.
    @Synchronized
    fun bindYouTube(brandId: String, expected: StatsProfile, channelId: String): List<StatsBrand> {
        require(YouTubeApiRules.channel(channelId)?.parameter == "id")
        val brands = loadBrands()
        val current = brands.first { it.id == brandId }.profiles[StatsPlatform.YOUTUBE]
        require(current == expected && expected.platform == StatsPlatform.YOUTUBE) { "Perfil alterado. Faça uma nova consulta." }
        require(expected.youtubeChannelId == null || expected.youtubeChannelId == channelId) { "Canal diferente do vínculo anterior." }
        require(brands.none { it.id != brandId && it.profiles[StatsPlatform.YOUTUBE]?.let { p ->
            p.youtubeChannelId == channelId || YouTubeApiRules.channel(p.url)?.let { it.parameter == "id" && it.value == channelId } == true
        } == true }) { "Este canal já está cadastrado em outra marca." }
        return writeBrands(brands.map { b -> if (b.id == brandId) b.copy(profiles = b.profiles +
            (StatsPlatform.YOUTUBE to expected.copy(youtubeChannelId = channelId))) else b })
    }

    private fun writeBrands(brands: List<StatsBrand>): List<StatsBrand> {
        val array = JSONArray()
        brands.forEach { b ->
            val profiles = JSONArray()
            b.profiles.values.forEach { p -> profiles.put(JSONObject().put("platform", p.platform.name).put("name", p.name).put("url", p.url).put("youtubeChannelId", p.youtubeChannelId ?: "")) }
            array.put(JSONObject().put("id", b.id).put("name", b.name).put("profiles", profiles).put("parentId", b.parentId ?: ""))
        }
        check(prefs.edit().putString("brands", array.toString()).commit())
        return brands
    }
}
