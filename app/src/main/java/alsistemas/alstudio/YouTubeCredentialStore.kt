package alsistemas.alstudio

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec

/** Segredo criptografado com chave exclusiva, gerenciada pelo Android Keystore. */
internal class YouTubeCredentialStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "youtube_secret_local", Context.MODE_PRIVATE)
    private val alias = "alstudio_youtube_aes_v1"

    private fun key(): java.security.Key {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        ks.getKey(alias, null)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build())
        }.generateKey()
    }

    @Synchronized fun hasKey(): Boolean = prefs.contains("sealed")

    @Synchronized fun read(): String? {
        val blob = prefs.getString("sealed", null) ?: return null
        return try {
            val bytes = Base64.decode(blob, Base64.NO_WRAP)
            require(bytes.size > 28)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
            YouTubeApiRules.key(String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8))
        } catch (_: Exception) {
            throw IllegalStateException("Chave YouTube protegida indisponível neste aparelho.")
        }
    }

    @Synchronized fun save(value: String) {
        val plain = YouTubeApiRules.key(value).toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val sealed = Base64.encodeToString(cipher.iv + cipher.doFinal(plain), Base64.NO_WRAP)
        check(prefs.edit().putString("sealed", sealed).commit()) { "Não foi possível salvar a chave." }
    }

    @Synchronized fun remove() {
        check(prefs.edit().remove("sealed").commit()) { "Não foi possível remover a chave." }
    }
}
