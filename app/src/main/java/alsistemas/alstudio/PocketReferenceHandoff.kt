package alsistemas.alstudio

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/** A guided export, not an undocumented voice-registration API. */
internal object PocketReferenceHandoff {
    fun suggestedName() = "ALStudio-voz-${UUID.randomUUID().toString().take(12)}.wav"

    suspend fun export(context: Context, file: File, destination: Uri, suggested: String): String =
        withContext(Dispatchers.IO) {
            require(destination.scheme == "content") { "Escolha um destino local pelo Android." }
            PocketPortugueseBridge.verifyOfflineAccess(context)
            val info = PocketOutputWav.inspect(file, VoiceClonePolicy.MAX_REFERENCE) { ensureActive() }
            require(info.rate == 16000 && info.channels == 1 && info.seconds in 3.0..30.0) { "Referência WAV incompatível." }
            val resolver = context.contentResolver
            val out = resolver.openOutputStream(destination, "wt") ?: error("Destino indisponível.")
            out.use { target -> file.inputStream().use { input ->
                val buffer = ByteArray(8192)
                while (true) {
                    ensureActive()
                    val n = input.read(buffer)
                    if (n < 0) break
                    target.write(buffer, 0, n)
                }
            } }
            val actual = runCatching {
                resolver.query(destination, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                    if (it.moveToFirst()) it.getString(0) else null
                }
            }.getOrNull()
            actual?.takeIf { it.isNotBlank() } ?: suggested
        }
}
