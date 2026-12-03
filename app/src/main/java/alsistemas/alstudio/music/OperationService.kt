package alsistemas.alstudio.music

import alsistemas.alstudio.R

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import java.io.InterruptedIOException
import kotlin.concurrent.thread

/** User-started local file processing. Never auto-restarts after process death. */
open class OperationService : Service() {
    protected open val online: Boolean = false
    private val store by lazy { OperationStore.get(this, online) }
    private val channel get() = if (online) "alstudio_online_operations" else CHANNEL
    private val notificationId get() = if (online) 708 else NOTIFICATION
    private val requestBase get() = if (online) 710 else 700
    private val notifications by lazy { requireNotNull(getSystemService(NotificationManager::class.java)) }
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var request = ""
    @Volatile private var abort = false
    @Volatile private var abortReason = "Serviço interrompido pelo Android. Retome os itens pendentes."
    private var working = false
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            PAUSE, CANCEL -> {
                if (working) {
                    request = intent?.action.orEmpty()
                    store.stopping(if (request == CANCEL) "Cancelando após o arquivo atual…" else "Pausando após o arquivo atual…")
                    publish()
                } else stopSelf()
                return START_NOT_STICKY
            }
            START -> {
                if (working) return START_NOT_STICKY
                if (!store.state.value.active) { stopSelf(); return START_NOT_STICKY }
                notifications.createNotificationChannel(NotificationChannel(channel, if (online) "Identificação online" else "Operações de arquivos", NotificationManager.IMPORTANCE_LOW))
                try { startForeground(notificationId, notification()) }
                catch (e: Exception) { finish(false, "Não foi possível iniciar em segundo plano: ${e.message}"); return START_NOT_STICKY }
                try { if (!online && PlaybackService.modifiesFiles(store.state.value.mode)) PlaybackService.suspendForFiles() }
                catch (e: Exception) { finish(false, "Não foi possível preservar a fila do player: ${e.message}"); return START_NOT_STICKY }
                working = true
                thread(name = if (online) "alstudio-music-online" else "alstudio-music-files") { execute() }
            }
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }
    private fun execute() {
        val library = Library(applicationContext)
        val journal = HistoryJournal(applicationContext)
        var message = "Operação concluída."
        var lock: PowerManager.WakeLock? = null
        try {
            lock = requireNotNull(getSystemService(PowerManager::class.java)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:${if (online) "online" else "files"}")
            lock.acquire(6L * 60 * 60 * 1000)
            val batch = store.load()
            val initial = store.state.value
            // Preserve the last known list, but mark it stale before file writes.
            val writes = initial.mode !in listOf("Identificar", "Backup de tags")
            val index = LibraryIndex(applicationContext)
            val indexed = if (writes) index.beginChanges() else emptyList()
            val changes = linkedMapOf<String, Pair<android.net.Uri, Boolean>>()
            var uncertain = false
            fun changed(uri: android.net.Uri, exists: Boolean) {
                val key = if (uri.authority == UndoRules.LOCAL) runCatching { android.provider.DocumentsContract.getDocumentId(uri) }.getOrDefault(uri.toString()) else uri.toString()
                changes[key] = uri to exists
            }
            val started = SystemClock.elapsedRealtime()
            val remainingSizes = LongArray(batch.plans.size + 1)
            for (i in batch.plans.indices.reversed()) remainingSizes[i] = remainingSizes[i + 1] + batch.plans[i].song.size.coerceAtLeast(0)
            var processedBytes = 0L
            var lastPublish = 0L
            var lastStep = ""
            val allSizesKnown = batch.plans.drop(initial.cursor.next).all { it.song.size > 0L }
            fun check() { if (abort) throw InterruptedIOException("Serviço interrompido; revisar arquivo atual") }
            var onlinePause: String? = null
            for (i in initial.cursor.next until batch.plans.size) {
                if (abort || request.isNotEmpty()) break
                val p = batch.plans[i]
                store.begin(p)
                publish()
                var receipt: FileReceipt? = null
                val result: Pair<OperationResult, String> = try {
                    check()
                    fun report(step: String, bytes: Long) {
                        val now = SystemClock.elapsedRealtime()
                        if (now - lastPublish >= 400L || bytes == 0L || step != lastStep) {
                            val elapsed = (now - started).coerceAtLeast(1L)
                            val rate = ((processedBytes.toDouble() + bytes) * 1000.0 / elapsed).toLong()
                            val remaining = (remainingSizes[i] - bytes).coerceAtLeast(0L)
                            store.progress(step, bytes, if (online) 0L else rate, if (!online && allSizesKnown && rate > 0L && remaining > 0L) estimatedSeconds(remaining, rate) else null)
                            publish(); lastPublish = now; lastStep = step
                        }
                    }
                    val text = when (initial.mode) {
                        "Renomear" -> library.rename(p.song, p.filename, ::check, receipt = { receipt = it })
                        "Desfazer" -> {
                            UndoStorage(applicationContext, library, journal).undo(p.undoId, ::check, ::report) { receipt = it }
                        }
                        "Identificar" -> {
                            report("Consultando MusicBrainz", 0)
                            val matches = if(p.identificationMode == AcousticRules.AUDIO) {
                                val current = library.readIndexedDocument(p.song.uri).first
                                require(current.original == p.song.original && current.size == p.song.size && current.modified == p.song.modified) { "Arquivo alterado; atualize a biblioteca e pesquise novamente" }
                                AcousticMusic.search(applicationContext,p.song,::check) { report(it,0) }
                            } else OnlineMusic.search(applicationContext, p.song, ::check)
                            OnlineMusic.save(applicationContext, initial.id, i, matches)
                            if (matches.isEmpty()) "Ignorada: ${p.song.original} — sem correspondências" else "${p.song.original}: ${matches.size} sugestões para revisar"
                        }
                        "Backup de tags" -> {
                            val backup = TagBackupStorage(applicationContext).capture(p.song, ::check, ::report)
                            if (backup.created) "Backup criado: ${p.song.original}" else "Backup inicial já preservado: ${p.song.original}"
                        }
                        "Restaurar tags" -> MetadataStorage(applicationContext, library).restore(p.song, ::check, ::report)
                        "Metadados" -> {
                            var patch = requireNotNull(p.tags)
                            var note = ""
                            var temporaryAsset = ""
                            try {
                                if (p.onlineRelease.isNotEmpty()) {
                                    report("Buscando capa autorizada", 0)
                                    try {
                                        val image = OnlineMusic.cover(applicationContext, p.onlineRelease, ::check)
                                        if (image != null) {
                                            temporaryAsset = CoverAssets.importBytes(applicationContext, image).first
                                            patch = patch.copy(coverAction = CoverAction.REPLACE, coverAsset = temporaryAsset)
                                        } else note = " · Edição sem capa disponível"
                                    } catch (e: Exception) { check(); note = " · Capa indisponível: ${e.message}" }
                                }
                                if (patch.values().isEmpty() && patch.coverAction == CoverAction.KEEP) "Ignorada: ${p.song.original}$note"
                                else MetadataStorage(applicationContext, library).save(p.song, patch, ::check, ::report) + note
                            } finally { if (temporaryAsset.isNotEmpty()) CoverAssets.remove(applicationContext, temporaryAsset) }
                        }
                        else -> library.copy(p, requireNotNull(batch.destination), initial.mode == "Mover", ::check, ::report, receipt = { receipt = it })
                    }
                    (if (text.startsWith("Ignorada")) OperationResult.FAILED else OperationResult.OK) to text
                } catch (e: Exception) {
                    if (initial.mode == "Identificar" && (e is java.io.IOException)) {
                        onlinePause = e.message ?: "Falha de rede"
                        store.retryOnline(onlinePause)
                        break
                    }
                    (if (e is OperationReviewException || e is InterruptedIOException || initial.mode in listOf("Renomear", "Desfazer")) OperationResult.REVIEW else OperationResult.FAILED) to "${p.song.original}: ${e.message ?: "Falha na operação"}"
                }
                if (writes) {
                    if (result.first != OperationResult.OK) uncertain = true
                    else when (initial.mode) {
                        "Renomear", "Mover", "Copiar" -> {
                            val r = receipt
                            if (r != null) {
                                changed(android.net.Uri.parse(r.source), initial.mode == "Copiar")
                                changed(android.net.Uri.parse(r.target), true)
                            } else if (result.second != "Nome inalterado") uncertain = true
                        }
                        "Metadados", "Restaurar tags" -> changed(p.song.uri, true)
                        "Desfazer" -> {
                            val r = receipt
                            if (r == null) uncertain = true else {
                                changed(android.net.Uri.parse(r.source), false)
                                changed(android.net.Uri.parse(r.target), true)
                            }
                        }
                        else -> uncertain = true
                    }
                }
                val referenceErrors = if (result.first == OperationResult.OK && initial.mode in listOf("Mover", "Renomear", "Desfazer")) {
                    receipt?.let { ReferenceStorage.relocate(applicationContext, it, ::check) }.orEmpty()
                } else emptyList()
                val finalMessage = if (referenceErrors.isEmpty()) result.second else {
                    val warning = "Referências precisam de revisão: ${referenceErrors.joinToString("; ")}"
                    library.log(warning)
                    "${result.second} · $warning"
                }
                // Persist result and any reference warnings before advancing the queue.
                library.log("${initial.mode}: $finalMessage")
                try {
                    journal.record(initial.id, i, initial.mode, p.song.original, result.first, finalMessage, receipt)
                } catch (e: Exception) {
                    library.log("Não foi possível gravar histórico detalhado: ${e.message}")
                    store.result(OperationResult.REVIEW, "Resultado sem registro detalhado; confira os arquivos antes de repetir.")
                    publish(); continue
                }
                store.result(result.first, finalMessage)
                if (result.first == OperationResult.OK && initial.mode !in listOf("Renomear", "Identificar")) processedBytes += p.song.size.coerceAtLeast(0)
                publish()
            }
            if (writes && !uncertain && !abort) {
                // Batch-level persistence avoids rewriting a thousand-song index for every item.
                index.reconcile(indexed, changes.values.associate { it.first to it.second }, library)
            }
            message = when {
                store.state.value.cursor.next == store.state.value.cursor.total -> "Operação concluída."
                abort -> abortReason
                onlinePause != null -> "Pesquisa pausada: $onlinePause"
                request == CANCEL -> if (online) "Pesquisa cancelada. Sugestões salvas permanecem disponíveis." else "Fila cancelada. Arquivos concluídos não foram desfeitos."
                else -> if (request == PAUSE) "Pausada a pedido do usuário. Retome quando desejar." else "Fila interrompida. Retome quando desejar."
            }
        } catch (e: Exception) {
            message = if (abort) abortReason else "Operação interrompida: ${e.message}. Consulte o histórico antes de retomar."
            runCatching { library.log(message) }
        } finally {
            lock?.let { if (it.isHeld) it.release() }
            val cancel = request == CANCEL && !abort
            main.post { finish(cancel, message) }
        }
    }
    private fun finish(cancel: Boolean, message: String) {
        working = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        try { store.end(cancel, message) } catch (e: Exception) { store.block("Falha ao salvar fila: ${e.message}. Consulte o histórico.") }
        runCatching { Library(applicationContext).log(message) }
        publish()
    }
    // Android 15+: dataSync is time-limited. Stop promptly and let the worker exit cooperatively.
    override fun onTimeout(startId: Int, fgsType: Int) {
        abortReason = "Limite de execução em segundo plano do Android atingido. Retome com o aplicativo aberto."
        abort = true
        store.stopping("Limite de execução do Android atingido. Interrompendo…")
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    override fun onDestroy() { if (working) abort = true; super.onDestroy() }
    private fun notification(): Notification {
        val v = store.state.value
        val c = v.cursor
        val open = PendingIntent.getActivity(this, requestBase + 1, Intent(this, MusicActivity::class.java).putExtra("operations", true).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val description = if (v.stopping || !v.active) v.message else "${c.next}/${c.total} · ${v.step.ifBlank { v.message }}"
        val builder = Notification.Builder(this, channel).setSmallIcon(R.drawable.ic_music_note).setContentTitle("ALStudio · Música · ${v.mode}")
            .setContentText(description).setStyle(Notification.BigTextStyle().bigText("$description\n${v.current}".trim()))
            .setOnlyAlertOnce(true).setContentIntent(open).setOngoing(v.active).setAutoCancel(!v.active)
        if (v.active) {
            builder.setProgress(c.total, c.next, false)
            if (!v.stopping) {
                fun action(name: String, code: Int) = PendingIntent.getService(this, code, Intent(this, serviceClass(online)).setAction(name), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                builder.addAction(Notification.Action.Builder(null, "Pausar", action(PAUSE, requestBase + 2)).build())
                builder.addAction(Notification.Action.Builder(null, "Cancelar", action(CANCEL, requestBase + 3)).build())
            }
        }
        return builder.build()
    }
    private fun publish() {
        if (Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            runCatching { notifications.notify(notificationId, notification()) }
        }
    }
    companion object {
        private const val CHANNEL = "alstudio_file_operations"
        private const val NOTIFICATION = 707
        private const val START = "alsistemas.alstudio.music.operations.START"
        private const val PAUSE = "alsistemas.alstudio.music.operations.PAUSE"
        private const val CANCEL = "alsistemas.alstudio.music.operations.CANCEL"
        private fun serviceClass(online: Boolean): Class<out OperationService> = if (online) OnlineOperationService::class.java else OperationService::class.java
        @Synchronized fun start(context: Context, online: Boolean = false) {
            val store = OperationStore.get(context, online)
            require(QueueRules.canResume(false, OperationStore.get(context, !online).state.value.active)) { "Pause a outra fila antes de retomar." }
            store.start()
            try { context.startForegroundService(Intent(context, serviceClass(online)).setAction(START)) }
            catch (e: Exception) { store.end(false, "Não foi possível iniciar: ${e.message}. Retome com o aplicativo aberto.") }
        }
        fun pause(context: Context, online: Boolean = false) { if (OperationStore.get(context, online).state.value.active) context.startService(Intent(context, serviceClass(online)).setAction(PAUSE)) }
        fun cancel(context: Context, online: Boolean = false) {
            val store = OperationStore.get(context, online)
            if (store.state.value.active) context.startService(Intent(context, serviceClass(online)).setAction(CANCEL))
            else if (store.state.value.resumable) { store.end(true, if (online) "Pesquisa cancelada; sugestões salvas permanecem disponíveis." else "Fila cancelada; arquivos concluídos foram preservados."); Library(context).log(if (online) "Pesquisa cancelada pelo usuário" else "Fila cancelada pelo usuário") }
        }
    }
}

/** Independent service and notification for the read-only identification queue. */
class OnlineOperationService : OperationService() {
    override val online: Boolean = true
}
