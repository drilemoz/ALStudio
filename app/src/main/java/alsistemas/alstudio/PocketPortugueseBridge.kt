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
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.security.MessageDigest
import java.util.UUID

/** Optional third-party on-device engine. No model or reference is transferred by ALStudio. */
internal object PocketPortugueseBridge {
    const val PACKAGE = "org.pockettts.android.engine"
    const val ENGINE = "pocket_android_pt_local"
    const val RELEASES = "https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases"
    private const val CERT = "5b5cdfd15cb04c3d777add21e2915f55ae2b7e70493d8fed079f1ac696095b78"

    @Suppress("DEPRECATION")
    private fun verifyPackage(context: Context) {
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

    private fun isPortugueseLocal(voice: Voice): Boolean =
        voice.locale.language == "pt" && !voice.isNetworkConnectionRequired &&
            voice.name.count { it == ':' } == 2 && voice.name.split("::").let { it.size == 2 && it.all(String::isNotBlank) }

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

    suspend fun synthesize(context: Context, voiceName: String, text: String): File = withEngine(context) { tts ->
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
            val header = output.inputStream().use { it.readNBytesCompat(12) }
            require(header.size == 12 && String(header, 0, 4, Charsets.US_ASCII) == "RIFF" && String(header, 8, 4, Charsets.US_ASCII) == "WAVE") { "O motor não retornou WAV." }
            keep = true
            output
        } finally {
            if (!keep) { tts.stop(); output.delete() }
        }
    }

    private fun java.io.InputStream.readNBytesCompat(size: Int): ByteArray {
        val bytes = ByteArray(size)
        var offset = 0
        while (offset < size) {
            val n = read(bytes, offset, size - offset)
            if (n <= 0) break
            offset += n
        }
        return bytes.copyOf(offset)
    }
}
