package alsistemas.alstudio

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Network
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import java.util.concurrent.locks.ReentrantLock

internal data class ChannelSyncSettings(val minutes: Int = 60, val wifiOnly: Boolean = false)
internal data class ChannelSyncTarget(val brand: String, val channel: String)

/** Only one explicitly chosen background account; all preferences are scoped by stable channel identity. */
internal class ChannelSyncStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("channel_sync_local_v1", Context.MODE_PRIVATE)
    private fun key(t: ChannelSyncTarget) = "${t.brand}:${t.channel}"
    fun settings(t: ChannelSyncTarget) = ChannelSyncSettings(
        prefs.getInt("${key(t)}:minutes", 60).takeIf { it in ChannelSyncRules.intervals } ?: 60,
        prefs.getBoolean("${key(t)}:wifi", false))
    fun background(): ChannelSyncTarget? {
        val brand = prefs.getString("backgroundBrand", null) ?: return null
        val channel = prefs.getString("backgroundChannel", null) ?: return null
        return ChannelSyncTarget(brand, channel)
    }
    fun attempt(t: ChannelSyncTarget): Long? = prefs.getLong("${key(t)}:attempt", 0).takeIf { it > 0 }
    fun mark(t: ChannelSyncTarget, now: Long) { check(prefs.edit().putLong("${key(t)}:attempt", now).remove("${key(t)}:failure").commit()) }
    fun failed(t: ChannelSyncTarget): Boolean = prefs.getBoolean("${key(t)}:failure", false)
    fun markFailure(t: ChannelSyncTarget) { prefs.edit().putBoolean("${key(t)}:failure", true).apply() }
    fun videoAttempt(t: ChannelSyncTarget): Long? = prefs.getLong("${key(t)}:videoAttempt", 0).takeIf { it > 0 }
    fun markVideoAttempt(t: ChannelSyncTarget, now: Long) {
        check(prefs.edit().putLong("${key(t)}:videoAttempt", now).commit())
    }
    fun videosPaused(t: ChannelSyncTarget): Boolean = prefs.getBoolean("${key(t)}:videosPaused", false)
    fun clearVideos(t: ChannelSyncTarget) = synchronized(lock) {
        check(prefs.edit().putBoolean("${key(t)}:videosPaused", true)
            .putLong("${key(t)}:revision", revision(t) + 1).commit())
        YouTubeVideosStore(app).clear(t.brand)
        runCatching { ChannelAlertsStore(app).success(t, ChannelCollectionKind.VIDEOS) }
    }
    fun resumeVideos(t: ChannelSyncTarget) = synchronized(lock) {
        check(prefs.edit().remove("${key(t)}:videosPaused").commit())
    }
    fun revision(t: ChannelSyncTarget): Long = prefs.getLong("${key(t)}:revision", 0)
    fun save(t: ChannelSyncTarget, s: ChannelSyncSettings, background: Boolean): Boolean = synchronized(lock) {
        require(s.minutes in ChannelSyncRules.intervals)
        val editor = prefs.edit().putInt("${key(t)}:minutes", s.minutes).putBoolean("${key(t)}:wifi", s.wifiOnly)
            .putLong("${key(t)}:revision", revision(t) + 1).remove("${key(t)}:videosPaused")
        val was = background()
        if (background && s.minutes > 0) editor.putString("backgroundBrand", t.brand).putString("backgroundChannel", t.channel)
        else if (was == t) editor.remove("backgroundBrand").remove("backgroundChannel")
        check(editor.commit())
        if (background && s.minutes > 0 || was == t) schedule()
        else true
    }
    // Clearing history explicitly disables sync for that account so it is not silently recreated.
    fun clearAndPause(t: ChannelSyncTarget) = synchronized(lock) {
        save(t, settings(t).copy(minutes = 0), false)
        YouTubeMetricsStore(app).clear(t.brand)
        runCatching { ChannelAlertsStore(app).success(t, ChannelCollectionKind.TOTALS) }
    }
    private fun schedule(): Boolean {
        val ok = runCatching {
            val scheduler = app.getSystemService(JobScheduler::class.java) ?: error("JobScheduler indisponível")
            scheduler.cancel(JOB_ID)
            val t = background()
            if (t == null) true else {
                val s = settings(t)
                val job = JobInfo.Builder(JOB_ID, ComponentName(app, ChannelSyncJobService::class.java))
                    .setRequiredNetworkType(if (s.wifiOnly) JobInfo.NETWORK_TYPE_UNMETERED else JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(s.minutes * ChannelSyncRules.MINUTE)
                    .setPersisted(true)
                    .build()
                scheduler.schedule(job) == JobScheduler.RESULT_SUCCESS
            }
        }.getOrDefault(false)
        if (!ok) check(prefs.edit().remove("backgroundBrand").remove("backgroundChannel").commit())
        return ok
    }
    fun networkFor(s: ChannelSyncSettings): Network? {
        val manager = app.getSystemService(ConnectivityManager::class.java) ?: return null
        val network = manager.activeNetwork ?: return null
        val caps = manager.getNetworkCapabilities(network) ?: return null
        return network.takeIf { caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) &&
            (!s.wifiOnly || caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) }
    }
    fun networkAllowed(s: ChannelSyncSettings): Boolean = networkFor(s) != null
    companion object { const val JOB_ID = 42201; val lock = Any() }
}

/** Serializes public metric collection across manual, foreground and background requests. */
internal object ChannelMetricGate {
    private val lock = ReentrantLock()
    private val recent = mutableMapOf<String, Long>()
    fun <T> exclusive(block: () -> T): T? {
        if (!lock.tryLock()) return null
        try { return block() } finally { lock.unlock() }
    }
    fun <T> collect(channel: String, block: () -> T): T = exclusive {
        val now = android.os.SystemClock.elapsedRealtime()
        recent.entries.removeAll { now - it.value >= ChannelSyncRules.MINUTE }
        check(channel !in recent) { "Consulta recente. Aguarde um minuto para tentar novamente." }
        recent[channel] = now
        block()
    } ?: error("Já existe uma coleta em andamento. Tente novamente depois.")
}

/** Preview metadata stays in memory only, including the revision and key fingerprint. */
internal data class ChannelVideoPreview(val round: YouTubeVideoRound, val revision: Long, val keyHash: String)

internal class ChannelSyncCoordinator(context: Context) {
    private val app = context.applicationContext
    private val prefs = ChannelSyncStore(app)
    private val history = YouTubeMetricsStore(app)
    private fun linked(t: ChannelSyncTarget) = StatisticsStore(app).loadBrands().firstOrNull { it.id == t.brand }
        ?.profiles?.get(StatsPlatform.YOUTUBE)?.youtubeChannelId == t.channel
    private val videos = YouTubeVideosStore(app)
    private fun fingerprint(key: String): String = java.security.MessageDigest.getInstance("SHA-256")
        .digest(key.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }

    /** Explicit historical preview shares the same mutex; nothing is saved until confirmation. */
    suspend fun preview(t: ChannelSyncTarget, progress: suspend (Int) -> Unit): ChannelVideoPreview {
        check(videoGate.tryLock()) { "Já existe uma coleta de vídeos em andamento." }
        try {
            check(linked(t)) { "O vínculo do canal mudou." }
            val rev = prefs.revision(t)
            val now = System.currentTimeMillis()
            val attempted = prefs.videoAttempt(t)
            check(ChannelSyncRules.manualDue(now, null, attempted)) { "Coleta recente. Aguarde um minuto." }
            val cached = videos.load(t.brand, t.channel).lastOrNull()?.time
            check(ChannelSyncRules.manualDue(now, cached, attempted)) { "Coleta recente. Aguarde um minuto." }
            val network = prefs.networkFor(prefs.settings(t).copy(wifiOnly = false)) ?: error("Sem conexão validada com internet.")
            val key = YouTubeCredentialStore(app).read() ?: error("Configure a chave YouTube em Conexões de APIs.")
            currentCoroutineContext().ensureActive()
            prefs.markVideoAttempt(t, now)
            val round = YouTubeVideosClient(YouTubeApiClient(app, network)).collect(key, t.channel, progress)
            currentCoroutineContext().ensureActive()
            check(linked(t) && prefs.revision(t) == rev && YouTubeCredentialStore(app).read() == key) { "Configuração alterada durante a coleta." }
            return ChannelVideoPreview(round, rev, fingerprint(key))
        } finally { videoGate.unlock() }
    }
    suspend fun savePreview(t: ChannelSyncTarget, preview: ChannelVideoPreview): List<YouTubeVideoRound> {
        check(videoGate.tryLock()) { "Já existe uma coleta de vídeos em andamento." }
        try {
            val jobContext = currentCoroutineContext()
            synchronized(ChannelSyncStore.lock) {
                jobContext.ensureActive()
                check(linked(t) && prefs.revision(t) == preview.revision &&
                    YouTubeCredentialStore(app).read()?.let(::fingerprint) == preview.keyHash) { "Configuração alterada. Descarte esta prévia." }
                val saved = videos.append(t.brand, t.channel, preview.round)
                runCatching { ChannelAlertsStore(app).success(t, ChannelCollectionKind.VIDEOS) }
                return saved
            }
        } finally { videoGate.unlock() }
    }

    /** Public video metadata only; separate cadence and attempt record from channel totals. */
    suspend fun refreshVideos(t: ChannelSyncTarget, background: Boolean, manual: Boolean = false,
        active: () -> Boolean): Boolean {
        if (!videoGate.tryLock()) return false
        try {
            val settings = prefs.settings(t)
            val rev = prefs.revision(t)
            if (!active() || !linked(t) || background && prefs.background() != t ||
                !manual && prefs.videosPaused(t)) return false
            val network = prefs.networkFor(if (manual) settings.copy(wifiOnly = false) else settings) ?: return false
            val now = System.currentTimeMillis()
            val attempted = prefs.videoAttempt(t)
            if (!(if (manual) ChannelSyncRules.manualDue(now, null, attempted)
                else ChannelSyncRules.due(settings.minutes, now, null, attempted))) return false
            val cached = videos.load(t.brand, t.channel).lastOrNull()?.time
            val due = if (manual) ChannelSyncRules.manualDue(now, cached, prefs.videoAttempt(t))
                else ChannelSyncRules.due(settings.minutes, now, cached, prefs.videoAttempt(t))
            if (!due) return false
            val key = YouTubeCredentialStore(app).read() ?: return false
            prefs.markVideoAttempt(t, now)
            try {
                val round = YouTubeVideosClient(YouTubeApiClient(app, network)).collect(key, t.channel) {}
                val jobContext = currentCoroutineContext()
                synchronized(ChannelSyncStore.lock) {
                    jobContext.ensureActive()
                    if (!active() || !linked(t) || prefs.revision(t) != rev ||
                        background && prefs.background() != t || YouTubeCredentialStore(app).read() != key) return false
                    videos.append(t.brand, t.channel, round)
                    if (manual) prefs.resumeVideos(t)
                    runCatching { ChannelAlertsStore(app).success(t, ChannelCollectionKind.VIDEOS) }
                }
                return true
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                synchronized(ChannelSyncStore.lock) {
                    runCatching { if (active() && linked(t) && prefs.revision(t) == rev &&
                        (!background || prefs.background() == t) && YouTubeCredentialStore(app).read() == key)
                        ChannelAlertsStore(app).failure(t, ChannelCollectionKind.VIDEOS) }
                }
                throw e
            }
        } finally { videoGate.unlock() }
    }
    companion object { private val videoGate = Mutex() }
    /** Call on IO. One channels.list only. Never bind a new identity or call Gemini. */
    fun refresh(t: ChannelSyncTarget, background: Boolean, manual: Boolean = false, active: () -> Boolean): Boolean = ChannelMetricGate.exclusive {
        val s = prefs.settings(t)
        val rev = prefs.revision(t)
        val now = System.currentTimeMillis()
        if (!active() || !linked(t) || background && prefs.background() != t) return@exclusive false
        val network = prefs.networkFor(if (manual) s.copy(wifiOnly = false) else s) ?: return@exclusive false
        val attempted = prefs.attempt(t)
        if (!(if (manual) ChannelSyncRules.manualDue(now, null, attempted)
            else ChannelSyncRules.due(s.minutes, now, null, attempted))) return@exclusive false
        val cached = history.load(t.brand, t.channel).lastOrNull()?.recordedAt
        val due = if (manual) ChannelSyncRules.manualDue(now, cached, prefs.attempt(t)) else ChannelSyncRules.due(s.minutes, now, cached, prefs.attempt(t))
        if (!due) return@exclusive false
        val key = YouTubeCredentialStore(app).read() ?: return@exclusive false
        val filter = YouTubeApiRules.channel(t.channel)?.takeIf { it.parameter == "id" } ?: return@exclusive false
        // Record attempts even on API failures; no automatic retry storm or quota loop.
        prefs.mark(t, now)
        try {
            val metric = YouTubeApiClient(app, network).collect(key, filter)
            synchronized(ChannelSyncStore.lock) {
                if (!active() || !linked(t) || prefs.revision(t) != rev || background && prefs.background() != t ||
                    YouTubeCredentialStore(app).read() != key) return@exclusive false
                history.append(t.brand, t.channel, metric)
                history.saveIdentity(t.brand, YouTubeConnection(metric.channelId, metric.title, metric.avatarUrl))
                runCatching { ChannelAlertsStore(app).success(t, ChannelCollectionKind.TOTALS) }
            }
            true
        } catch (e: Exception) {
            synchronized(ChannelSyncStore.lock) {
                if (active() && linked(t) && YouTubeCredentialStore(app).read() == key && prefs.revision(t) == rev && (!background || prefs.background() == t)) {
                    prefs.markFailure(t)
                    runCatching { if (linked(t) && YouTubeCredentialStore(app).read() == key) ChannelAlertsStore(app).failure(t, ChannelCollectionKind.TOTALS) }
                }
            }
            throw e
        }
    } ?: false
}

/** Periodic work is best-effort; Android may defer it. No foreground service or wake lock. */
class ChannelSyncJobService : JobService() {
    private var work: Job? = null
    override fun onStartJob(params: JobParameters): Boolean {
        val target = ChannelSyncStore(this).background() ?: return false
        work = CoroutineScope(Dispatchers.Main).launch {
            try {
                withContext(Dispatchers.IO) {
                    val job = coroutineContext[Job]!!
                    val coordinator = ChannelSyncCoordinator(this@ChannelSyncJobService)
                    try { coordinator.refresh(target, true) { job.isActive } }
                    catch (e: CancellationException) { throw e }
                    catch (_: Exception) { /* totals failure must not suppress videos */ }
                    coordinator.refreshVideos(target, true) { job.isActive }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { /* attempt is throttled; retain cache */ }
            finally { if (isActive) jobFinished(params, false) }
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean { work?.cancel(); work = null; return false }
    override fun onDestroy() { work?.cancel(); super.onDestroy() }
}
