package alsistemas.alstudio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager

/**
 * Protege operações de mídia iniciadas pelo usuário enquanto ele usa outro app
 * ou bloqueia a tela. Os motores continuam responsáveis por cancelamento e saída.
 * Registro e callbacks confinados à thread principal; não reinicia após morte do processo.
 */
internal class MediaProcessingService : Service() {
    private val notifications by lazy { requireNotNull(getSystemService(NotificationManager::class.java)) }
    private val main = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    private val ticker = object : Runnable {
        override fun run() {
            if (current !== this@MediaProcessingService || tasks.isEmpty()) return
            refresh()
            main.postDelayed(this, 1000L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            notifications.createNotificationChannel(NotificationChannel(CHANNEL,
                "Processamento de mídia", NotificationManager.IMPORTANCE_LOW))
            val notification = ongoingNotification()
            if (Build.VERSION.SDK_INT >= 35) {
                startForeground(NOTIFICATION, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING)
            } else if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIFICATION, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else startForeground(NOTIFICATION, notification)
            current = this
            if (tasks.isEmpty()) {
                close()
                return START_NOT_STICKY
            }
            if (wakeLock == null) {
                wakeLock = requireNotNull(getSystemService(PowerManager::class.java))
                    .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:media_processing")
                    .apply { setReferenceCounted(false); acquire(6L * 60L * 60L * 1000L) }
            }
            main.removeCallbacks(ticker)
            main.post(ticker)
            tasks.keys.toList().forEach { runReady(it) }
        } catch (error: Exception) {
            DiagnosticRecorder.exception("media_processing_service", error)
            interruptAll("O Android não permitiu manter o processamento em segundo plano.")
            close()
        }
        return START_NOT_STICKY
    }

    private fun returnIntent(): PendingIntent? = packageManager.getLaunchIntentForPackage(packageName)?.let {
        PendingIntent.getActivity(this, 901, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun ongoingNotification(): Notification {
        val task = tasks.values.firstOrNull()
        val progress = task?.let { runCatching { it.progress() }.getOrNull() }?.coerceIn(0, 100)
        val title = if (tasks.size > 1) "ALStudio · ${tasks.size} tarefas em andamento"
            else "ALStudio · ${task?.title ?: "Processando mídia"}"
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_music_note)
            .setContentTitle(title)
            .setContentText(task?.phase ?: "Preparando")
            .setContentIntent(returnIntent())
            .setOnlyAlertOnce(true).setOngoing(true)
            .setProgress(100, progress ?: 0, progress == null)
            .build()
    }

    private fun refresh() {
        if (tasks.isEmpty()) close()
        else runCatching { notifications.notify(NOTIFICATION, ongoingNotification()) }
    }

    private fun postResult(title: String, success: Boolean) {
        // O resultado na tela é a fonte de verdade, inclusive sem permissão de notificações.
        runCatching {
            notifications.notify(RESULT_NOTIFICATION, Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_music_note).setContentTitle("ALStudio · $title")
                .setContentText(if (success) "Arquivo salvo. Toque para retornar ao aplicativo."
                    else "Processamento interrompido. Consulte o resultado no aplicativo.")
                .setContentIntent(returnIntent()).setAutoCancel(true).build())
        }
    }

    private fun releaseLock() {
        main.removeCallbacks(ticker)
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    private fun close() {
        if (current === this) current = null
        releaseLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        interruptAll("Limite de processamento em segundo plano atingido pelo Android.")
        close()
    }

    override fun onDestroy() {
        if (current === this) {
            current = null
            interruptAll("O Android interrompeu o serviço de processamento.")
        }
        releaseLock()
        super.onDestroy()
    }

    internal class Ticket internal constructor(private val id: Long) {
        fun phase(message: String) {
            tasks[id]?.phase = message
            current?.refresh()
        }

        /** Aguarda a promoção do serviço antes de iniciar trabalhos pesados. */
        fun whenReady(operation: () -> Unit) {
            tasks[id]?.ready = operation
            if (current != null) runReady(id)
        }

        /** null = cancelamento silencioso; true/false = resultado final. */
        fun finish(success: Boolean? = null) {
            val task = tasks.remove(id) ?: return
            val service = current
            if (success != null) service?.postResult(task.title, success)
            service?.refresh()
        }
    }

    private data class Task(val title: String, var phase: String,
                            val progress: () -> Int?, val interrupted: (String) -> Unit,
                            var ready: (() -> Unit)? = null)

    companion object {
        private const val CHANNEL = "alstudio_media_processing"
        private const val NOTIFICATION = 901
        private const val RESULT_NOTIFICATION = 902
        private var current: MediaProcessingService? = null
        private var nextId = 0L
        private val tasks = linkedMapOf<Long, Task>()

        fun begin(context: Context, title: String, progress: () -> Int? = { null },
                  interrupted: (String) -> Unit): Ticket {
            check(Looper.myLooper() == Looper.getMainLooper())
            val needsStart = tasks.isEmpty() && current == null
            val id = ++nextId
            tasks[id] = Task(title, "Preparando", progress, interrupted)
            try {
                if (needsStart) context.applicationContext.startForegroundService(
                    Intent(context.applicationContext, MediaProcessingService::class.java))
                else current?.refresh()
            } catch (error: Exception) {
                tasks.remove(id)
                throw IllegalStateException("Não foi possível iniciar o processamento em segundo plano.", error)
            }
            return Ticket(id)
        }

        private fun runReady(id: Long) {
            val task = tasks[id] ?: return
            val operation = task.ready ?: return
            task.ready = null
            try { operation() }
            catch (error: Exception) {
                DiagnosticRecorder.exception("media_processing_start", error)
                // A operação é responsável por descartar seus próprios recursos.
                Ticket(id).finish(false)
                task.interrupted(error.message ?: "Falha ao iniciar o processamento.")
            }
        }

        private fun interruptAll(reason: String) {
            val active = tasks.values.toList()
            tasks.clear()
            active.forEach { runCatching { it.interrupted(reason) } }
        }
    }
}
