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

internal class ChannelSyncCoordinator(context: Context) {
    private val app = context.applicationContext
    private val prefs = ChannelSyncStore(app)
    private val history = YouTubeMetricsStore(app)
    private fun linked(t: ChannelSyncTarget) = StatisticsStore(app).loadBrands().firstOrNull { it.id == t.brand }
        ?.profiles?.get(StatsPlatform.YOUTUBE)?.youtubeChannelId == t.channel
    private val videos = YouTubeVideosStore(app)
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
            val cached = videos.load(t.brand, t.channel).lastOrNull()?.time
            val due = if (manual) ChannelSyncRules.manualDue(now, cached, prefs.videoAttempt(t))
                else ChannelSyncRules.due(settings.minutes, now, cached, prefs.videoAttempt(t))
            if (!due) return false
            val key = YouTubeCredentialStore(app).read() ?: return false
            prefs.markVideoAttempt(t, now)
            val round = YouTubeVideosClient(YouTubeApiClient(app, network)).collect(key, t.channel) {}
            currentCoroutineContext().ensureActive()
            synchronized(ChannelSyncStore.lock) {
                if (!active() || !linked(t) || prefs.revision(t) != rev ||
                    background && prefs.background() != t || YouTubeCredentialStore(app).read() != key) return false
                videos.append(t.brand, t.channel, round)
                if (manual) prefs.resumeVideos(t)
            }
            return true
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
            }
            true
        } catch (e: Exception) {
            if (active() && prefs.revision(t) == rev) prefs.markFailure(t)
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
