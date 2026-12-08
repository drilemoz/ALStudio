package alsistemas.alstudio

import java.security.MessageDigest
import java.util.Locale

internal object AppFingerprint {
    fun hex(certificate: ByteArray, algorithm: String, separator: String = ":"): String =
        MessageDigest.getInstance(algorithm).digest(certificate).joinToString(separator) {
            String.format(Locale.ROOT, "%02X", it.toInt() and 255)
        }
}
