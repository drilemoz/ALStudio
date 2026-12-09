package alsistemas.alstudio

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.security.MessageDigest
import java.util.UUID

/** Optional third-party on-device engine. No automatic model or reference transfer by ALStudio. */
internal object PocketPortugueseBridge {
    private val synthesisMutex = Mutex()
    const val PACKAGE = "org.pockettts.android.engine"
    const val ENGINE = VoiceClonePolicy.POCKET_PT
    const val RELEASES = "https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases"
    const val CERT = "5b5cdfd15cb04c3d777add21e2915f55ae2b7e70493d8fed079f1ac696095b78"

    @Suppress("DEPRECATION")
    internal fun verifyPackage(context: Context) {
        val signatures = context.packageManager.getPackageInfo(PACKAGE, PackageManager.GET_SIGNATURES).signatures
        require(signatures?.any { signature ->
            MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
                .joinToString("") { "%02x".format(it.toInt() and 255) } == CERT
        } == true) { "Instale o APK oficial assinado do Pocket TTS Android Engine." }
    }

    @Suppress("DEPRECATION")
    private fun requireDisconnected(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        require(Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1 &&
            cm.allNetworks.isEmpty()) { "Ative o modo avião e desligue Wi-Fi e outras conexões para testar o motor externo." }
    }

    internal fun verifyOfflineAccess(context: Context) {
        verifyPackage(context)
        requireDisconnected(context)
    }

    fun openRegistration(context: Context) {
        verifyOfflineAccess(context)
        val intent = context.packageManager.getLaunchIntentForPackage(PACKAGE)
            ?: error("Não foi possível abrir o motor Pocket TTS.")
        context.startActivity(intent)
    }

    private fun isPortugueseLocal(voice: Voice): Boolean =
        voice.locale.language == "pt" && !voice.isNetworkConnectionRequired &&
            VoiceClonePolicy.validCompanionVoice(voice.name)

    private suspend fun <T> withEngine(context: Context, block: suspend (TextToSpeech) -> T): T = withContext(Dispatchers.Main) {
        requireDisconnected(context)
        verifyPackage(context)
        val init = CompletableDeferred<Int>()
        val tts = TextToSpeech(context.applicationContext, { init.complete(it) }, PACKAGE)
        try {
            check(withTimeout(20_000) { init.await() } == TextToSpeech.SUCCESS) { "Motor Pocket TTS não inicializou." }
            require(tts.defaultEngine == PACKAGE) { "Selecione Pocket TTS como motor preferencial nas configurações Android." }
            requireDisconnected(context)
            block(tts)
        } finally {
            tts.stop()
            tts.shutdown()
        }
    }

    suspend fun voices(context: Context): List<String> = withEngine(context) { tts ->
        tts.voices.orEmpty().filter(::isPortugueseLocal).map { it.name }.distinct().sorted()
    }

    suspend fun synthesize(context: Context, voiceName: String, text: String): File {
        var completed: File? = null
        try {
            return synthesisMutex.withLock {
                PocketVoiceLocal.requireMemory(context)
                withEngine(context) { tts ->
                    require(text.isNotBlank() && text.length <= 400) { "Use até 400 caracteres." }
                    val voice = tts.voices.orEmpty().firstOrNull { it.name == voiceName && isPortugueseLocal(it) }
                        ?: error("Voz portuguesa local indisponível. Importe o modelo e a referência no motor Pocket TTS.")
                    check(tts.setVoice(voice) == TextToSpeech.SUCCESS && tts.voice?.name == voiceName) { "Não foi possível selecionar a voz." }
                    val dir = File(context.filesDir, "voice_clone_outputs_v1")
                    check(dir.isDirectory || dir.mkdirs())
                    val output = File(dir, "pocket_pt_${UUID.randomUUID()}.wav")
                    val id = UUID.randomUUID().toString()
                    val done = CompletableDeferred<Boolean>()
                    var keep = false
                    try {
                        check(tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) = Unit
                            override fun onDone(utteranceId: String?) { if (utteranceId == id) done.complete(true) }
                            override fun onError(utteranceId: String?) { if (utteranceId == id) done.complete(false) }
                            override fun onStop(utteranceId: String?, interrupted: Boolean) { if (utteranceId == id) done.complete(false) }
                        }) == TextToSpeech.SUCCESS)
                        requireDisconnected(context)
                        check(tts.synthesizeToFile(text, Bundle(), output, id) == TextToSpeech.SUCCESS) { "Motor recusou a geração WAV." }
                        check(withTimeout(180_000) { done.await() }) { "Motor não conseguiu gerar a fala." }
                        requireDisconnected(context)
                        require(output.isFile && output.length() in 45..VoiceClonePolicy.MAX_OUTPUT) { "WAV inválido ou acima do limite." }
                        withContext(Dispatchers.IO) {
                            val jobContext = coroutineContext
                            PocketOutputWav.inspect(output, VoiceClonePolicy.MAX_OUTPUT) { jobContext.ensureActive() }
                        }
                        keep = true
                        completed = output
                        output
                    } finally {
                        if (!keep) { tts.stop(); output.delete() }
                    }
                }
            }
        } catch (e: Throwable) {
            // Cancellation at dispatcher return must also clean a completed temporary WAV.
            completed?.delete()
            throw e
        }
    }

}
