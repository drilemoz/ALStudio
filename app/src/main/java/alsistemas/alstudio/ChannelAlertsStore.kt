package alsistemas.alstudio

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.time.Instant

internal enum class ChannelCollectionKind(val label: String) { TOTALS("Totais do canal"), VIDEOS("Lista de vídeos") }
internal data class ChannelAlertSnapshot(val failures: List<ChannelCollectionKind>,
    val queue: List<Pair<QueuedChannelDraft, ChannelQueueAlert>>, val optedIn: Boolean) {
    val count: Int get() = failures.size + queue.size
}

/** Local failure episodes and explicit per-account opt-in; never stores API data or credentials. */
internal class ChannelAlertsStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("channel_alerts_local_v1", Context.MODE_PRIVATE)
    private fun key(t: ChannelSyncTarget) = "${t.brand}:${t.channel}"
    private fun failureKey(t: ChannelSyncTarget, kind: ChannelCollectionKind) = "${key(t)}:${kind.name}:failed"
    private fun manager() = app.getSystemService(NotificationManager::class.java)
    fun optedIn(t: ChannelSyncTarget) = prefs.getBoolean("${key(t)}:enabled", false)
    fun systemAllowed(): Boolean = (Build.VERSION.SDK_INT < 33 || app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        manager()?.areNotificationsEnabled() == true && manager()?.getNotificationChannel(NOTIFICATION_CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    fun setEnabled(t: ChannelSyncTarget, enabled: Boolean) = synchronized(lock) {
        check(prefs.edit().putBoolean("${key(t)}:enabled", enabled).commit())
        if (!enabled) ChannelCollectionKind.values().forEach { manager()?.cancel(key(t), it.ordinal) }
    }
    fun snapshot(t: ChannelSyncTarget): ChannelAlertSnapshot {
        val now = Instant.now()
        val rows = ChannelPublicationQueue(app).load(t.brand, t.channel)
        return ChannelAlertSnapshot(ChannelCollectionKind.values().filter { prefs.getBoolean(failureKey(t, it), false) },
            rows.mapNotNull { row -> ChannelAlertRules.queue(row.state, row.draft.publishAt, now)?.let { row to it } }, optedIn(t))
    }
    fun failure(t: ChannelSyncTarget, kind: ChannelCollectionKind) = synchronized(lock) {
        val previous = prefs.getBoolean(failureKey(t, kind), false)
        if (!previous) {
            check(prefs.edit().putBoolean(failureKey(t, kind), true).commit())
            if (ChannelAlertRules.notifyFailure(previous, optedIn(t))) post(t, kind)
        }
    }
    fun success(t: ChannelSyncTarget, kind: ChannelCollectionKind) = synchronized(lock) {
        prefs.edit().remove(failureKey(t, kind)).apply()
        manager()?.cancel(key(t), kind.ordinal)
    }
    private fun post(t: ChannelSyncTarget, kind: ChannelCollectionKind) {
        if (!systemAllowed()) return
        val service = manager() ?: return
        service.createNotificationChannel(NotificationChannel(NOTIFICATION_CHANNEL, "Alertas de Canais", NotificationManager.IMPORTANCE_LOW))
        if (!systemAllowed()) return
        val intent = PendingIntent.getActivity(app, 0, Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(app, NOTIFICATION_CHANNEL)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle("ALStudio • Falha de sincronização")
            .setContentText("${kind.label}: confira Canais. Dados salvos preservados.")
            .setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(intent).setAutoCancel(true).setOnlyAlertOnce(true).build()
        if (Build.VERSION.SDK_INT >= 33 && app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        service.notify(key(t), kind.ordinal, notification)
    }
    private companion object { val lock = Any(); const val NOTIFICATION_CHANNEL = "alstudio_channel_alerts_v1" }
}
