package alsistemas.alstudio

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex

/** One public video cache for both foreground tabs. Never schedules background uploads or reads private data. */
internal class ChannelVideoSyncCoordinator(context: Context) {
    private val app = context.applicationContext
    private val prefs = ChannelSyncStore(app)
    private val history = YouTubeVideosStore(app)
    private fun linked(t: ChannelSyncTarget) = StatisticsStore(app).loadBrands().firstOrNull { it.id == t.brand }
        ?.profiles?.get(StatsPlatform.YOUTUBE)?.youtubeChannelId == t.channel
    companion object { private val gate = Mutex() }

    /** Call from IO. A saved round is shared; the existing manual history dialog remains available. */
    suspend fun refresh(t: ChannelSyncTarget, manual: Boolean, onStarted: suspend () -> Unit): YouTubeVideoRound? {
        if (!gate.tryLock()) return null
        try {
            val settings = prefs.settings(t)
            val rev = prefs.revision(t)
            val now = System.currentTimeMillis()
            val cached = history.load(t.brand, t.channel).lastOrNull()?.time
            val due = if (manual) ChannelSyncRules.manualDue(now, cached, prefs.videoAttempt(t))
                else ChannelSyncRules.due(settings.minutes, now, cached, prefs.videoAttempt(t))
            if (!due || !linked(t)) return null
            val network = prefs.networkFor(if (manual) settings.copy(wifiOnly = false) else settings) ?: return null
            val key = YouTubeCredentialStore(app).read() ?: return null
            currentCoroutineContext().ensureActive()
            prefs.markVideoAttempt(t, now)
            onStarted()
            try {
                val round = YouTubeVideosClient(YouTubeApiClient(app, network)).collect(key, t.channel) { }
                val jobContext = currentCoroutineContext()
                synchronized(ChannelSyncStore.lock) {
                    jobContext.ensureActive()
                    if (!linked(t) || prefs.revision(t) != rev || YouTubeCredentialStore(app).read() != key) return null
                    val saved = history.append(t.brand, t.channel, round).lastOrNull()
                    runCatching { ChannelAlertsStore(app).success(t, ChannelCollectionKind.VIDEOS) }
                    return saved
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                synchronized(ChannelSyncStore.lock) {
                    runCatching { if (linked(t) && prefs.revision(t) == rev && YouTubeCredentialStore(app).read() == key) ChannelAlertsStore(app).failure(t, ChannelCollectionKind.VIDEOS) }
                }
                throw e
            }
        } finally { gate.unlock() }
    }
}
