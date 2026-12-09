package alsistemas.alstudio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.*
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean

/** Foreground-only, bounded PCM16 capture. Caller owns the temporary destination. */
internal object VoiceReferenceCapture {
    @android.annotation.SuppressLint("MissingPermission")
    suspend fun record(context: Context, file: File, stop: AtomicBoolean, progress: (Int) -> Unit) = withContext(Dispatchers.IO) {
        check(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) { "Permita o microfone." }
        val rate = VoiceRecordingFormat.RATE
        val minimum = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        check(minimum > 0) { "Microfone incompatível com PCM16." }
        val recorder = AudioRecord(MediaRecorder.AudioSource.MIC, rate, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, maxOf(minimum, 3200))
        try {
            check(recorder.state == AudioRecord.STATE_INITIALIZED) { "Microfone indisponível." }
            val buffer = ShortArray(800)
            val encoded = ByteBuffer.allocate(buffer.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            var count = 0
            var audible = false
            RandomAccessFile(file, "rw").use { out ->
                out.setLength(0); out.write(VoiceRecordingFormat.header(0))
                recorder.startRecording()
                check(recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) { "Não foi possível gravar." }
                val deadline = android.os.SystemClock.elapsedRealtime() + 35000
                while (!stop.get() && count < VoiceRecordingFormat.MAX_SAMPLES) {
                    ensureActive()
                    check(android.os.SystemClock.elapsedRealtime() < deadline) { "Tempo de captura excedido." }
                    val n = recorder.read(buffer, 0, minOf(buffer.size, VoiceRecordingFormat.MAX_SAMPLES - count), AudioRecord.READ_NON_BLOCKING)
                    if (n == 0) { delay(10); continue }
                    check(n > 0) { "Falha na leitura do microfone." }
                    encoded.clear()
                    for (i in 0 until n) { encoded.putShort(buffer[i]); if (kotlin.math.abs(buffer[i].toInt()) > 32) audible = true }
                    out.write(encoded.array(), 0, n * 2); count += n
                    progress(count * 1000 / rate)
                }
                ensureActive()
                require(VoiceRecordingFormat.valid(count)) { "Grave pelo menos 3 segundos." }
                require(audible) { "Nenhum sinal de voz detectado; tente novamente." }
                out.seek(0); out.write(VoiceRecordingFormat.header(count)); out.fd.sync()
            }
            count * 1000 / rate
        } finally {
            runCatching { recorder.stop() }; recorder.release()
        }
    }
}

@Composable
internal fun VoiceReferenceRecorder(draft: VoiceWizardDraft, enabled: Boolean,
    onBusy: (Boolean) -> Unit, onRecorded: (File) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val scope = rememberCoroutineScope()
    val busyCallback by rememberUpdatedState(onBusy)
    val recordedCallback by rememberUpdatedState(onRecorded)
    val enabledNow by rememberUpdatedState(enabled)
    var job by remember { mutableStateOf<Job?>(null) }
    var capturing by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var duration by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val stop = remember { AtomicBoolean(false) }
    fun stopPlayback() { val old = player; player = null; old?.release() }
    fun begin() {
        if (!enabledNow || job != null || !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        stopPlayback(); stop.set(false); duration = 0; capturing = true; busyCallback(true)
        val task = scope.launch(start = CoroutineStart.LAZY) {
            var candidate: File? = null
            try {
                val folder = File(context.cacheDir, "voice_recordings")
                check(folder.isDirectory || folder.mkdirs()) { "Sem pasta temporária." }
                val file = File.createTempFile("reference-", ".wav", folder); candidate = file
                duration = VoiceReferenceCapture.record(context, file, stop) { ms -> duration = ms }
                recordedCallback(file); candidate = null
                message = "Referência gravada. Ouça antes de continuar."
            } catch (e: CancellationException) { message = "Gravação cancelada."; throw e }
            catch (e: Exception) { message = e.message ?: "Falha na gravação." }
            finally { candidate?.delete(); capturing = false; job = null; busyCallback(false) }
        }
        job = task; task.start()
    }
    fun importReference(uri: android.net.Uri?, fromVideo: Boolean) {
        if (uri != null && enabledNow && job == null) {
            stopPlayback(); importing = true; busyCallback(true); message = if (fromVideo) "Extraindo áudio do vídeo…" else "Convertendo áudio…"
            val task = scope.launch(start = CoroutineStart.LAZY) {
                var candidate: File? = null
                try {
                    val folder = File(context.cacheDir, "voice_recordings")
                    check(folder.isDirectory || folder.mkdirs()) { "Sem pasta temporária." }
                    val file = File.createTempFile("reference-", ".wav", folder); candidate = file
                    if (fromVideo) VoiceReferenceImport.convert(context, uri, file, fromVideo = true)
                    else VoiceReferenceImport.convert(context, uri, file)
                    recordedCallback(file); candidate = null
                    message = if (fromVideo) "Áudio do vídeo extraído para WAV mono, 16 kHz. Ouça antes de continuar."
                    else "Áudio convertido para WAV mono, 16 kHz. Ouça antes de continuar."
                } catch (e: CancellationException) { message = "Importação cancelada."; throw e }
                catch (e: Exception) { message = e.message ?: "Não foi possível converter este áudio." }
                finally { candidate?.delete(); importing = false; job = null; busyCallback(false) }
            }
            job = task; task.start()
        }
    }
    val importAudio = rememberDeviceAudioPicker(wavOnly = false) { uri -> importReference(uri, false) }
    val importVideo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> importReference(uri, true) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) begin() else message = "Microfone não autorizado. Você pode importar um áudio."
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
        val file = draft.recordedFile.value
        if (uri != null && uri.scheme == "content" && file != null && job == null && enabledNow) {
            stopPlayback(); busyCallback(true)
            val task = scope.launch(start = CoroutineStart.LAZY) {
                try {
                    withContext(Dispatchers.IO) {
                        val coroutine = kotlin.coroutines.coroutineContext
                        VoiceTestWavCopy.copy(file, VoiceClonePolicy.MAX_REFERENCE, { coroutine.ensureActive() }) {
                            context.contentResolver.openOutputStream(uri, "wt") ?: error("Não foi possível abrir o destino.")
                        }
                    }
                    message = "WAV salvo. Para português, importe-o no motor auxiliar."
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Falha ao salvar WAV. Confira eventual arquivo parcial. ${e.message.orEmpty()}" }
                finally { job = null; busyCallback(false) }
            }
            job = task; task.start()
        }
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) { if (capturing || importing) job?.cancel(); stopPlayback() }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); job?.cancel(); stopPlayback() }
    }
    Text("Referência de voz", style = MaterialTheme.typography.titleSmall)
    Text("Leia uma frase com naturalidade, sem música ou outras vozes. 3 a 30 segundos.", style = MaterialTheme.typography.bodySmall)
    if (capturing) {
        Text("%02d:%02d / 00:30".format(duration / 60000, duration / 1000 % 60))
        LinearProgressIndicator(progress = { (duration / 30000f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { stop.set(true) }, enabled = duration >= 3000 && !stop.get()) { Text("Concluir") }
            TextButton(onClick = { job?.cancel() }) { Text("Cancelar") }
        }
    } else if (importing) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        TextButton(onClick = { job?.cancel() }) { Text("Cancelar conversão") }
    } else {
        OutlinedButton(onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) begin()
            else permission.launch(Manifest.permission.RECORD_AUDIO)
        }, enabled = enabled && job == null) { Text(if (draft.recordedFile.value == null) "Gravar referência" else "Gravar novamente") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { stopPlayback(); importAudio() }, enabled = enabled && job == null, modifier = Modifier.weight(1f)) { Text("Importar áudio") }
            OutlinedButton(onClick = { stopPlayback(); importVideo.launch(arrayOf("video/*")) }, enabled = enabled && job == null, modifier = Modifier.weight(1f)) { Text("Extrair de vídeo") }
        }
        Text("WAV, MP3, M4A, AAC e outros formatos compatíveis · 3–30 s · até 32 MiB.", style = MaterialTheme.typography.bodySmall)
        Text("Vídeo: primeira faixa de áudio · 3–30 s · até 128 MiB. Use uma voz autorizada e sem música; não há separação de falantes.", style = MaterialTheme.typography.bodySmall)
        draft.recordedFile.value?.let { file ->
            Text("Referência WAV · %.1f s".format((file.length() - 44).coerceAtLeast(0) / 32000.0), style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = {
                    stopPlayback()
                    runCatching {
                        val next = MediaPlayer(); player = next
                        next.setDataSource(file.path)
                        next.setOnPreparedListener { if (player === it) runCatching { it.start() }.onFailure { stopPlayback(); message = "Falha ao ouvir." } }
                        next.setOnCompletionListener { if (player === it) stopPlayback() }
                        next.setOnErrorListener { mp, _, _ -> if (player === mp) stopPlayback(); message = "Falha ao ouvir."; true }
                        next.prepareAsync()
                    }.onFailure { stopPlayback(); message = "Falha ao ouvir." }
                }, enabled = enabled && job == null) { Text("Ouvir") }
                TextButton(onClick = { stopPlayback() }, enabled = player != null) { Text("Parar") }
                TextButton(onClick = { stopPlayback(); export.launch("referencia-voz.wav") }, enabled = enabled && job == null) { Text("Salvar WAV") }
            }
        }
    }
    if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
}
